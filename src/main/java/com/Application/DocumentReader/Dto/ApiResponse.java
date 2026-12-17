package com.Application.DocumentReader.Dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

	private Boolean success;
	private String message;
	private T data;
	private LocalDateTime timestamp;

	public ApiResponse() {
	}

	private ApiResponse(Builder<T> builder) {
		this.success = builder.success;
		this.message = builder.message;
		this.data = builder.data;
		this.timestamp = builder.timestamp != null ? builder.timestamp : LocalDateTime.now();
	}

	public static <T> Builder<T> builder() {
		return new Builder<>();
	}

	public static <T> ApiResponse<T> ok(T data) {
		return ApiResponse.<T>builder().success(true).data(data).timestamp(LocalDateTime.now()).build();
	}

	public static <T> ApiResponse<T> error(String message) {
		return ApiResponse.<T>builder().success(false).message(message).timestamp(LocalDateTime.now()).build();
	}

	public static class Builder<T> {
		private Boolean success;
		private String message;
		private T data;
		private LocalDateTime timestamp;

		public Builder<T> success(Boolean success) {
			this.success = success;
			return this;
		}

		public Builder<T> message(String message) {
			this.message = message;
			return this;
		}

		public Builder<T> data(T data) {
			this.data = data;
			return this;
		}

		public Builder<T> timestamp(LocalDateTime timestamp) {
			this.timestamp = timestamp;
			return this;
		}

		public ApiResponse<T> build() {
			return new ApiResponse<>(this);
		}
	}

	public Boolean getSuccess() {
		return success;
	}

	public void setSuccess(Boolean success) {
		this.success = success;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public T getData() {
		return data;
	}

	public void setData(T data) {
		this.data = data;
	}

	public LocalDateTime getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(LocalDateTime timestamp) {
		this.timestamp = timestamp;
	}
}
