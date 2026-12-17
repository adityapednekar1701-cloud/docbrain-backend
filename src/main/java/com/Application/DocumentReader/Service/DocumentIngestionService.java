package com.Application.DocumentReader.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import com.Application.DocumentReader.Config.AppProperties;
import com.Application.DocumentReader.Exception.DocumentProcessingException;
import com.Application.DocumentReader.Model.DocumentMetadata;
import com.Application.DocumentReader.Model.DocumentStatus;
import com.Application.DocumentReader.Repo.DocumentMetadataRepo;

@Service
public class DocumentIngestionService {

	private static final Logger log = LoggerFactory.getLogger(DocumentIngestionService.class);

	private final VectorStore vectorStore;
	private final DocumentMetadataRepo documentMetadataRepo;
	private final AppProperties appProperties;

	public DocumentIngestionService(DocumentMetadataRepo documentMetadataRepo, VectorStore vectorStore,
			AppProperties appProperties) {
		this.documentMetadataRepo = documentMetadataRepo;
		this.vectorStore = vectorStore;
		this.appProperties = appProperties;
	}

	public int ingest(DocumentMetadata metadata, List<Document> parsedDocs) {
		log.info("Ingesting document [id={}, name={}, pages={}, size={} bytes]", metadata.getId(),
				metadata.getFilename(), parsedDocs.size(), metadata.getFileSize());

		try {
			metadata.setStatus(DocumentStatus.PROCESSING);
			metadata.setTotalPages(parsedDocs.size());
			documentMetadataRepo.save(metadata);

			AppProperties.RagProperties rag = appProperties.getRag();
			TokenTextSplitter tokenTextSplitter = TokenTextSplitter.builder().withChunkSize(rag.getChunkSize())
					.withMinChunkSizeChars(rag.getMinChunkSizeChars())
					.withMinChunkLengthToEmbed(rag.getMinChunkLengthToEmbed()).withMaxNumChunks(rag.getMaxNumChunks())
					.withKeepSeparator(true).build();

			List<Document> chunks = tokenTextSplitter.apply(parsedDocs);
			if (chunks.isEmpty()) {
				throw new DocumentProcessingException("Document appears to be empty or unscannable.");
			}

			List<Document> enrichedChunks = new ArrayList<>(chunks.size());
			for (int i = 0; i < chunks.size(); i++) {
				Document chunk = chunks.get(i);
				Map<String, Object> enrichedMetadata = new HashMap<>(chunk.getMetadata());
				enrichedMetadata.put("documentId", metadata.getId().toString());
				enrichedMetadata.put("fileName", metadata.getFilename());
				enrichedMetadata.put("contentType", metadata.getContentType());
				enrichedMetadata.put("chunkIndex", i);
				enrichedMetadata.put("userId", metadata.getUser().getId().toString());

				Object pageNumber = enrichedMetadata.remove("page_number");
				if (pageNumber == null) {
					pageNumber = enrichedMetadata.get("pageNumber");
				}
				if (pageNumber != null) {
					enrichedMetadata.put("pageNumber", pageNumber);
				}

				String text = chunk.getText() != null ? chunk.getText() : "";
				enrichedChunks.add(new Document(text, enrichedMetadata));
			}

			log.info("Writing {} vector chunks to PgVectorStore for document: {}", enrichedChunks.size(),
					metadata.getFilename());
			vectorStore.add(enrichedChunks);

			metadata.setStatus(DocumentStatus.INDEXED);
			metadata.setTotalChunks(enrichedChunks.size());
			metadata.setErrorMessage(null);
			documentMetadataRepo.save(metadata);

			log.info("Successfully indexed document [id={}, name={}, chunks={}]", metadata.getId(),
					metadata.getFilename(), enrichedChunks.size());

			return enrichedChunks.size();
		} catch (DocumentProcessingException ex) {
			throw ex;
		} catch (Exception ex) {
			log.error("Failed to index {}", metadata.getId(), ex);
			throw new DocumentProcessingException("Failed to index document", ex);
		}
	}
}
