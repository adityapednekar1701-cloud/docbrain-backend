package com.Application.DocumentReader.Config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app")
public class AppProperties {

	private RagProperties rag = new RagProperties();
	private CorsProperties cors = new CorsProperties();

	public static class CorsProperties {
		private String allowedOrigins = "*";
		private String allowedMethods = "GET,POST,PUT,DELETE,OPTIONS";
		private String allowedHeaders = "*";

		public String getAllowedOrigins() {
			return allowedOrigins;
		}

		public void setAllowedOrigins(String allowedOrigins) {
			this.allowedOrigins = allowedOrigins;
		}

		public String getAllowedMethods() {
			return allowedMethods;
		}

		public void setAllowedMethods(String allowedMethods) {
			this.allowedMethods = allowedMethods;
		}

		public String getAllowedHeaders() {
			return allowedHeaders;
		}

		public void setAllowedHeaders(String allowedHeaders) {
			this.allowedHeaders = allowedHeaders;
		}
	}

	public static class RagProperties {
		private int chunkSize = 600;
		private int minChunkSizeChars = 350;
		private int minChunkLengthToEmbed = 5;
		private int maxNumChunks = 10000;
		private int topK = 5;
		private double similarityThreshold = 0.0;

		public int getChunkSize() {
			return chunkSize;
		}

		public void setChunkSize(int chunkSize) {
			this.chunkSize = chunkSize;
		}

		public int getMinChunkSizeChars() {
			return minChunkSizeChars;
		}

		public void setMinChunkSizeChars(int minChunkSizeChars) {
			this.minChunkSizeChars = minChunkSizeChars;
		}

		public int getMinChunkLengthToEmbed() {
			return minChunkLengthToEmbed;
		}

		public void setMinChunkLengthToEmbed(int minChunkLengthToEmbed) {
			this.minChunkLengthToEmbed = minChunkLengthToEmbed;
		}

		public int getMaxNumChunks() {
			return maxNumChunks;
		}

		public void setMaxNumChunks(int maxNumChunks) {
			this.maxNumChunks = maxNumChunks;
		}

		public int getTopK() {
			return topK;
		}

		public void setTopK(int topK) {
			this.topK = topK;
		}

		public double getSimilarityThreshold() {
			return similarityThreshold;
		}

		public void setSimilarityThreshold(double similarityThreshold) {
			this.similarityThreshold = similarityThreshold;
		}
	}

	public RagProperties getRag() {
		return rag;
	}

	public void setRag(RagProperties rag) {
		this.rag = rag;
	}

	public CorsProperties getCors() {
		return cors;
	}

	public void setCors(CorsProperties cors) {
		this.cors = cors;
	}
}
