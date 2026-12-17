package com.Application.DocumentReader.Dto;

import java.util.UUID;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class SearchRequestDto {

	@NotBlank(message = "Query cannot be empty")
	@Size(max = 4000, message = "Query cannot exceed 4000 characters")
	private String query;

	private UUID documentId;

	@Min(value = 1, message = "topK must be at least 1")
	@Max(value = 50, message = "topK cannot exceed 50")
	private Integer topK;

	@DecimalMin(value = "0.0", message = "similaritySearch must be at least 0.0")
	@DecimalMax(value = "1.0", message = "similaritySearch cannot exceed 1.0")
	private Double similaritySearch;

	public String getQuery() {
		return query;
	}

	public void setQuery(String query) {
		this.query = query;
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

	public Double getSimilaritySearch() {
		return similaritySearch;
	}

	public void setSimilaritySearch(Double similaritySearch) {
		this.similaritySearch = similaritySearch;
	}
}
