package com.Application.DocumentReader.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.Application.DocumentReader.Dto.DocumentMetadataDto;
import com.Application.DocumentReader.Dto.DocumentResponseDto;
import com.Application.DocumentReader.Exception.DocumentProcessingException;
import com.Application.DocumentReader.Exception.ResourceNotFoundException;
import com.Application.DocumentReader.Model.DocumentMetadata;
import com.Application.DocumentReader.Model.DocumentStatus;
import com.Application.DocumentReader.Model.User;
import com.Application.DocumentReader.Repo.DocumentMetadataRepo;

@Service
public class DocumentMetaDataService {

	private static final Logger log = LoggerFactory.getLogger(DocumentMetaDataService.class);
	private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".pdf", ".docx", ".txt", ".md", ".csv");

	private final DocumentMetadataRepo documentMetadataRepo;
	private final DocumentParserService documentParserService;
	private final DocumentIngestionService ingestionService;
	private final ModelMapper modelMapper;
	private final JdbcTemplate jdbcTemplate;

	public DocumentMetaDataService(DocumentMetadataRepo documentMetadataRepo,
			DocumentParserService documentParserService, DocumentIngestionService ingestionService,
			JdbcTemplate jdbcTemplate, ModelMapper modelMapper) {
		this.documentMetadataRepo = documentMetadataRepo;
		this.documentParserService = documentParserService;
		this.ingestionService = ingestionService;
		this.jdbcTemplate = jdbcTemplate;
		this.modelMapper = modelMapper;
	}

	public DocumentResponseDto uploadAndProcess(MultipartFile file, User user) {
		if (file == null || file.isEmpty()) {
			throw new DocumentProcessingException("Uploaded file is empty or missing.");
		}

		String fileName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "document";
		validateFileExtension(fileName);
		String contentType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";

		DocumentMetadata documentMetadata = DocumentMetadata.builder().filename(fileName).contentType(contentType)
				.status(DocumentStatus.UPLOADING).fileSize(file.getSize()).createdAt(LocalDateTime.now()).user(user)
				.build();

		documentMetadata = documentMetadataRepo.save(documentMetadata);
		int chunksCreated;

		try {
			List<Document> parsedDocs = documentParserService.parse(file);
			chunksCreated = ingestionService.ingest(documentMetadata, parsedDocs);
		} catch (DocumentProcessingException e) {
			log.warn("Document processing failed for [id={}]: {}", documentMetadata.getId(), e.getMessage());
			jdbcTemplate.update("DELETE FROM vector_store WHERE metadata->>'documentId' = ?",
					documentMetadata.getId().toString());
			documentMetadata.setStatus(DocumentStatus.FAILED);
			documentMetadata.setErrorMessage(e.getMessage());
			documentMetadataRepo.save(documentMetadata);
			throw e;
		}

		return DocumentResponseDto.builder().id(documentMetadata.getId()).fileName(documentMetadata.getFilename())
				.fileSize(documentMetadata.getFileSize()).chunksCreated(chunksCreated)
				.status(documentMetadata.getStatus()).message("Document successfully processed and indexed.")
				.userId(user.getId()).build();
	}

	public List<DocumentResponseDto> uploadMultipleDocuments(List<MultipartFile> files, User user) {
		List<DocumentResponseDto> responseDtos = new ArrayList<>(files.size());
		for (MultipartFile file : files) {
			try {
				responseDtos.add(uploadAndProcess(file, user));
			} catch (DocumentProcessingException e) {
				responseDtos.add(
						DocumentResponseDto.builder().fileName(file != null ? file.getOriginalFilename() : "unknown")
								.fileSize(file != null ? file.getSize() : 0L).status(DocumentStatus.FAILED)
								.chunksCreated(0).message(e.getMessage()).userId(user.getId()).build());
			}
		}
		return responseDtos;
	}

	public List<DocumentMetadataDto> getAllDocuments() {
		return documentMetadataRepo.findAllByOrderByCreatedAtDesc().stream()
				.map(doc -> modelMapper.map(doc, DocumentMetadataDto.class)).toList();
	}

	public List<DocumentMetadataDto> getAllDocumentsByUser(User user) {
		return documentMetadataRepo.findByUserOrderByCreatedAtDesc(user).stream()
				.map(doc -> modelMapper.map(doc, DocumentMetadataDto.class)).toList();
	}

	public DocumentMetadataDto getDocumentById(UUID id, User user) {
		DocumentMetadata documentMetadata = documentMetadataRepo.findByIdAndUser(id, user)
				.orElseThrow(() -> new ResourceNotFoundException("Document not found."));
		return modelMapper.map(documentMetadata, DocumentMetadataDto.class);
	}

	@Transactional
	public void deleteDocument(UUID id, User user) {
		DocumentMetadata documentMetadata = documentMetadataRepo.findByIdAndUser(id, user)
				.orElseThrow(() -> new ResourceNotFoundException("Document not found."));

		String deleteVectorsSql = "DELETE FROM vector_store WHERE metadata->>'documentId' = ? AND metadata->>'userId' = ?";
		int deletedCount = jdbcTemplate.update(deleteVectorsSql, id.toString(), user.getId().toString());
		log.info("Deleted {} vector chunks for document id {}", deletedCount, id);

		documentMetadataRepo.delete(documentMetadata);
	}

	private void validateFileExtension(String fileName) {
		String lower = fileName.toLowerCase();
		boolean allowed = ALLOWED_EXTENSIONS.stream().anyMatch(lower::endsWith);
		if (!allowed) {
			throw new DocumentProcessingException("Unsupported file type. Allowed formats: PDF, DOCX, TXT, MD, CSV.");
		}
	}
}
