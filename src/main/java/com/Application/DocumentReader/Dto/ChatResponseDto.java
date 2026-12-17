package com.Application.DocumentReader.Dto;

import java.util.Collections;
import java.util.List;

public class ChatResponseDto {

	private String answer;
	private String conversationId;
	private List<CitationDto> citations;
	private Long responseTimeMs;

	public ChatResponseDto() {
	}

	private ChatResponseDto(Builder builder) {
		this.answer = builder.answer;
		this.conversationId = builder.conversationId;
		this.citations = builder.citations != null ? builder.citations : Collections.emptyList();
		this.responseTimeMs = builder.responseTimeMs;
	}

	public static Builder builder() {
		return new Builder();
	}

	public static class Builder {
		private String answer;
		private String conversationId;
		private List<CitationDto> citations;
		private Long responseTimeMs;

		public Builder answer(String answer) {
			this.answer = answer;
			return this;
		}

		public Builder conversationId(String conversationId) {
			this.conversationId = conversationId;
			return this;
		}

		public Builder citations(List<CitationDto> citations) {
			this.citations = citations;
			return this;
		}

		public Builder responseTimeMs(Long responseTimeMs) {
			this.responseTimeMs = responseTimeMs;
			return this;
		}

		public ChatResponseDto build() {
			return new ChatResponseDto(this);
		}
	}

	public String getAnswer() {
		return answer;
	}

	public void setAnswer(String answer) {
		this.answer = answer;
	}

	public String getConversationId() {
		return conversationId;
	}

	public void setConversationId(String conversationId) {
		this.conversationId = conversationId;
	}

	public List<CitationDto> getCitations() {
		return citations;
	}

	public void setCitations(List<CitationDto> citations) {
		this.citations = citations;
	}

	public Long getResponseTimeMs() {
		return responseTimeMs;
	}

	public void setResponseTimeMs(Long responseTimeMs) {
		this.responseTimeMs = responseTimeMs;
	}
}
