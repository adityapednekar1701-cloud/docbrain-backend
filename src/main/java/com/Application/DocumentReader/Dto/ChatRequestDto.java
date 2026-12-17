package com.Application.DocumentReader.Dto;

import java.util.UUID;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ChatRequestDto {

	@NotBlank(message = "Question cannot be empty")
	@Size(max = 4000, message = "Question cannot exceed 4000 characters")
	private String question;

	private UUID documentId;

	@Min(value = 1, message = "topK must be at least 1")
	@Max(value = 20, message = "topK cannot exceed 20")
	private Integer topK;

	@DecimalMin(value = "0.0", message = "minSimilarity must be at least 0.0")
	@DecimalMax(value = "1.0", message = "minSimilarity cannot exceed 1.0")
	private Double minSimilarity;

	@Size(max = 64, message = "conversationId cannot exceed 64 characters")
	private String conversationId;

	public String getQuestion() {
		return question;
	}

	public void setQuestion(String question) {
		this.question = question;
	}

	public UUID getDocumentId() {
		return documentId;
	}

	public void setDocumentId(UUID documentId) {
		this.documentId = documentId;
	}

	public Integer getTopK() {
		return topK;
	}

	public void setTopK(Integer topK) {
		this.topK = topK;
	}

	public Double getMinSimilarity() {
		return minSimilarity;
	}

	public void setMinSimilarity(Double minSimilarity) {
		this.minSimilarity = minSimilarity;
	}

	public String getConversationId() {
		return conversationId;
	}

	public void setConversationId(String conversationId) {
		this.conversationId = conversationId;
	}
}
