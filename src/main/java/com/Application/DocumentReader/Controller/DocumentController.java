package com.Application.DocumentReader.Controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.Application.DocumentReader.Dto.ApiResponse;
import com.Application.DocumentReader.Dto.DocumentMetadataDto;
import com.Application.DocumentReader.Dto.DocumentResponseDto;
import com.Application.DocumentReader.Model.User;
import com.Application.DocumentReader.Service.DocumentMetaDataService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/documents")
@Tag(name = "Document Management", description = "Endpoints for uploading, listing, and deleting documents")
public class DocumentController {

	private static final Logger log = LoggerFactory.getLogger(DocumentController.class);

	private final DocumentMetaDataService documentService;

	public DocumentController(DocumentMetaDataService documentService) {
		this.documentService = documentService;
	}

	@PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@Operation(summary = "Upload and index a document (PDF, DOCX, TEXT, MD, CSV)")
	public ResponseEntity<ApiResponse<DocumentResponseDto>> uploadDocument(@RequestParam("file") MultipartFile file,
			@AuthenticationPrincipal User user) {

		log.info("Document upload started for user: {}", user.getUsername());
		DocumentResponseDto documentResponseDto = this.documentService.uploadAndProcess(file, user);
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(ApiResponse.<DocumentResponseDto>builder().success(true).data(documentResponseDto)
						.timestamp(LocalDateTime.now()).message("Document uploaded and indexed successfully").build());
	}

	@PostMapping(value = "/upload-multiple", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@Operation(summary = "Upload and index multiple documents simultaneously")
	public ResponseEntity<ApiResponse<List<DocumentResponseDto>>> uploadMultiple(
			@RequestParam("files") List<MultipartFile> files, @AuthenticationPrincipal User user) {

		List<DocumentResponseDto> responseDtos = documentService.uploadMultipleDocuments(files, user);
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(ApiResponse.<List<DocumentResponseDto>>builder().message("Documents uploaded successfully")
						.success(true).timestamp(LocalDateTime.now()).data(responseDtos).build());
	}

	@GetMapping("/user")
	@Operation(summary = "List all uploaded documents of the logged-in user")
	public ResponseEntity<ApiResponse<List<DocumentMetadataDto>>> getAllDocumentOfLoggedInUser(
			@AuthenticationPrincipal User user) {

		List<DocumentMetadataDto> documents = documentService.getAllDocumentsByUser(user);
		return ResponseEntity.ok(ApiResponse.<List<DocumentMetadataDto>>builder().message("User documents retrieved")
				.success(true).timestamp(LocalDateTime.now()).data(documents).build());
	}

	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping
	@Operation(summary = "List all uploaded documents across all users (Admin only)")
	public ResponseEntity<ApiResponse<List<DocumentMetadataDto>>> getAllDocuments() {
		List<DocumentMetadataDto> documents = documentService.getAllDocuments();
		return ResponseEntity.ok(ApiResponse.<List<DocumentMetadataDto>>builder().message("All documents retrieved")
				.success(true).timestamp(LocalDateTime.now()).data(documents).build());
	}

	@GetMapping("/{id}")
	@Operation(summary = "Get metadata of a specific document owned by the user")
	public ResponseEntity<ApiResponse<DocumentMetadataDto>> getDocumentById(@PathVariable UUID id,
			@AuthenticationPrincipal User user) {

		DocumentMetadataDto document = documentService.getDocumentById(id, user);
		return ResponseEntity.ok(ApiResponse.<DocumentMetadataDto>builder().message("Document retrieved").success(true)
				.timestamp(LocalDateTime.now()).data(document).build());
	}

	@DeleteMapping("/{id}")
	@Operation(summary = "Delete a document owned by the user and purge its vector embeddings")
	public ResponseEntity<ApiResponse<Void>> deleteDocument(@PathVariable UUID id, @AuthenticationPrincipal User user) {

		documentService.deleteDocument(id, user);
		return ResponseEntity.ok(ApiResponse.<Void>builder().message("Document deleted successfully").success(true)
				.timestamp(LocalDateTime.now()).data(null).build());
	}
}
