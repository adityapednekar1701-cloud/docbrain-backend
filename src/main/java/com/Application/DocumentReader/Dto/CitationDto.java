package com.Application.DocumentReader.Dto;

import java.util.Map;
import java.util.UUID;

public class CitationDto {

	private UUID documentId;
	private String fileName;
	private Integer chunkIndex;
	private Integer pageNumber;
	private String snippet;
	private Double similarityScore;
	private Map<String, Object> metadata;

	public CitationDto() {
	}

	private CitationDto(Builder builder) {
		this.documentId = builder.documentId;
		this.fileName = builder.fileName;
		this.chunkIndex = builder.chunkIndex;
		this.pageNumber = builder.pageNumber;
		this.snippet = builder.snippet;
		this.similarityScore = builder.similarityScore;
		this.metadata = builder.metadata;
	}

	public static Builder builder() {
		return new Builder();
	}

	public static class Builder {
		private UUID documentId;
		private String fileName;
		private Integer chunkIndex;
		private Integer pageNumber;
		private String snippet;
		private Double similarityScore;
		private Map<String, Object> metadata;

		public Builder documentId(UUID documentId) {
			this.documentId = documentId;
			return this;
		}

		public Builder fileName(String fileName) {
			this.fileName = fileName;
			return this;
		}

		public Builder chunkIndex(Integer chunkIndex) {
			this.chunkIndex = chunkIndex;
			return this;
		}

		public Builder pageNumber(Integer pageNumber) {
			this.pageNumber = pageNumber;
			return this;
		}

		public Builder snippet(String snippet) {
			this.snippet = snippet;
			return this;
		}

		public Builder similarityScore(Double similarityScore) {
			this.similarityScore = similarityScore;
			return this;
		}

		public Builder metadata(Map<String, Object> metadata) {
			this.metadata = metadata;
			return this;
		}

		public CitationDto build() {
			return new CitationDto(this);
		}
	}

	public UUID getDocumentId() {
		return documentId;
	}

	public void setDocumentId(UUID documentId) {
		this.documentId = documentId;
	}

	public String getFileName() {
		return fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public Integer getChunkIndex() {
		return chunkIndex;
	}

	public void setChunkIndex(Integer chunkIndex) {
		this.chunkIndex = chunkIndex;
	}

	public Integer getPageNumber() {
		return pageNumber;
	}

	public void setPageNumber(Integer pageNumber) {
		this.pageNumber = pageNumber;
	}

	public String getSnippet() {
		return snippet;
	}

	public void setSnippet(String snippet) {
		this.snippet = snippet;
	}

	public Double getSimilarityScore() {
		return similarityScore;
	}

	public void setSimilarityScore(Double similarityScore) {
		this.similarityScore = similarityScore;
	}

	public Map<String, Object> getMetadata() {
		return metadata;
	}

	public void setMetadata(Map<String, Object> metadata) {
		this.metadata = metadata;
	}
}
