package com.Application.DocumentReader.Controller;

import java.time.LocalDateTime;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.Application.DocumentReader.Dto.ApiResponse;
import com.Application.DocumentReader.Dto.ChatRequestDto;
import com.Application.DocumentReader.Dto.ChatResponseDto;
import com.Application.DocumentReader.Dto.SearchRequestDto;
import com.Application.DocumentReader.Dto.SearchResultDto;
import com.Application.DocumentReader.Model.User;
import com.Application.DocumentReader.Service.RagService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/v1/chat")
@Tag(name = "Chat Management", description = "All chat related apis goes here.")
public class ChatController {

	private final RagService ragService;

	public ChatController(RagService ragService) {
		this.ragService = ragService;
	}

	@PostMapping("/query")
	@Operation(summary = "Ask a question against all documents or a specific document with citations")
	public ResponseEntity<ApiResponse<ChatResponseDto>> askQuestion(@Valid @RequestBody ChatRequestDto requestDto,
			@AuthenticationPrincipal User user) {

		ChatResponseDto chatResponseDto = ragService.askQuestion(requestDto, user);
		return ResponseEntity.ok(ApiResponse.<ChatResponseDto>builder().success(true).message(null)
				.data(chatResponseDto).timestamp(LocalDateTime.now()).build());
	}

	@PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
	@Operation(summary = "Stream real-time Q&A answer tokens via Server-Sent Events (SSE)")
	public Flux<String> streamQuestion(@Valid @RequestBody ChatRequestDto requestDto,
			@AuthenticationPrincipal User user) {
		return ragService.streamQuestionAnswer(requestDto, user);
	}

	@PostMapping("/search/similarity")
	@Operation(summary = "Perform semantic similarity search on stored document vectors")
	public ResponseEntity<ApiResponse<SearchResultDto>> searchSimilar(@Valid @RequestBody SearchRequestDto request,
			@AuthenticationPrincipal User user) {

		SearchResultDto results = ragService.searchSimilarChunks(request, user);
		return ResponseEntity.ok(ApiResponse.<SearchResultDto>builder().success(true).message(null).data(results)
				.timestamp(LocalDateTime.now()).build());
	}
}
