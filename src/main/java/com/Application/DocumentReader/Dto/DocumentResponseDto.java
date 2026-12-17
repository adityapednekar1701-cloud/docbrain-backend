package com.Application.DocumentReader.Dto;

import java.util.UUID;

import com.Application.DocumentReader.Model.DocumentStatus;

public class DocumentResponseDto {

	private UUID id;
	private String fileName;
	private Long fileSize;
	private DocumentStatus status;
	private Integer chunksCreated;
	private String message;
	private Long userId;

	public DocumentResponseDto() {
	}

	private DocumentResponseDto(Builder builder) {
		this.id = builder.id;
		this.fileName = builder.fileName;
		this.fileSize = builder.fileSize;
		this.status = builder.status;
		this.chunksCreated = builder.chunksCreated;
		this.message = builder.message;
		this.userId = builder.userId;
	}

	public static Builder builder() {
		return new Builder();
	}

	public static class Builder {
		private UUID id;
		private String fileName;
		private Long fileSize;
		private DocumentStatus status;
		private Integer chunksCreated;
		private String message;
		private Long userId;

		public Builder id(UUID id) {
			this.id = id;
			return this;
		}

		public Builder fileName(String fileName) {
			this.fileName = fileName;
			return this;
		}

		public Builder fileSize(Long fileSize) {
			this.fileSize = fileSize;
			return this;
		}

		public Builder status(DocumentStatus status) {
			this.status = status;
			return this;
		}

		public Builder chunksCreated(Integer chunksCreated) {
			this.chunksCreated = chunksCreated;
			return this;
		}

		public Builder message(String message) {
			this.message = message;
			return this;
		}

		public Builder userId(Long userId) {
			this.userId = userId;
			return this;
		}

		public DocumentResponseDto build() {
			return new DocumentResponseDto(this);
		}
	}

	public UUID getId() {
		return id;
	}

	public void setId(UUID id) {
		this.id = id;
	}

	public String getFileName() {
		return fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public Long getFileSize() {
		return fileSize;
	}

	public void setFileSize(Long fileSize) {
		this.fileSize = fileSize;
	}

	public DocumentStatus getStatus() {
		return status;
	}

	public void setStatus(DocumentStatus status) {
		this.status = status;
	}

	public Integer getChunksCreated() {
		return chunksCreated;
	}

	public void setChunksCreated(Integer chunksCreated) {
		this.chunksCreated = chunksCreated;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}
}
