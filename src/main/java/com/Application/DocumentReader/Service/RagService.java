package com.Application.DocumentReader.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.stereotype.Service;

import com.Application.DocumentReader.Config.AppProperties;
import com.Application.DocumentReader.Dto.ChatRequestDto;
import com.Application.DocumentReader.Dto.ChatResponseDto;
import com.Application.DocumentReader.Dto.CitationDto;
import com.Application.DocumentReader.Dto.SearchRequestDto;
import com.Application.DocumentReader.Dto.SearchResultDto;
import com.Application.DocumentReader.Exception.ResourceNotFoundException;
import com.Application.DocumentReader.Model.Conversation;
import com.Application.DocumentReader.Model.User;
import com.Application.DocumentReader.Repo.ConversationRepository;

import reactor.core.publisher.Flux;

@Service
public class RagService {

	private static final Logger log = LoggerFactory.getLogger(RagService.class);
	private static final int MAX_TOP_K = 50;

	private final VectorStore vectorStore;
	private final AppProperties appProperties;
	private final ChatClient chatClient;
	private final ConversationRepository conversationRepository;

	public RagService(VectorStore vectorStore, AppProperties appProperties, ChatClient chatClient,
			ConversationRepository conversationRepository) {
		this.appProperties = appProperties;
		this.vectorStore = vectorStore;
		this.chatClient = chatClient;
		this.conversationRepository = conversationRepository;
	}

	public ChatResponseDto askQuestion(ChatRequestDto request, User user) {
		long startTime = System.currentTimeMillis();

		String conversationId = (request.getConversationId() != null && !request.getConversationId().isBlank())
				? request.getConversationId()
				: UUID.randomUUID().toString();

		ensureConversationExists(conversationId, user, request.getQuestion());

		List<Document> similarDocuments = retrieveRelevantDocuments(request.getQuestion(), request.getDocumentId(),
				request.getTopK(), request.getMinSimilarity(), user);

		List<CitationDto> citationDtos = similarDocuments.stream().map(this::mapToCitation).toList();
		String contextText = buildContextString(similarDocuments);

		String answer = this.chatClient.prompt().system(s -> s.param("doc_context", contextText))
				.user(request.getQuestion()).advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId)).call()
				.content();

		long responseTime = System.currentTimeMillis() - startTime;
		return ChatResponseDto.builder().answer(answer).conversationId(conversationId).citations(citationDtos)
				.responseTimeMs(responseTime).build();
	}

	public Flux<String> streamQuestionAnswer(ChatRequestDto requestDto, User user) {
		String conversationId = (requestDto.getConversationId() != null && !requestDto.getConversationId().isBlank())
				? requestDto.getConversationId()
				: UUID.randomUUID().toString();

		ensureConversationExists(conversationId, user, requestDto.getQuestion());

		List<Document> relevantDocuments = retrieveRelevantDocuments(requestDto.getQuestion(),
				requestDto.getDocumentId(), requestDto.getTopK(), requestDto.getMinSimilarity(), user);
		String contextText = buildContextString(relevantDocuments);

		return Flux.concat(Flux.just("[CONVERSATION_ID]:" + conversationId),
				chatClient.prompt().system(s -> s.param("doc_context", contextText)).user(requestDto.getQuestion())
						.advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId)).stream().content(),
				Flux.just("[DONE]"));
	}

	private void ensureConversationExists(String conversationId, User user, String question) {
		Conversation existing = conversationRepository.findById(conversationId).orElse(null);
		if (existing == null) {
			String title = question.length() > 50 ? question.substring(0, 47) + "..." : question;
			conversationRepository.save(Conversation.builder().id(conversationId).title(title).user(user)
					.createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now()).build());
		} else if (!existing.getUser().getId().equals(user.getId())) {
			throw new ResourceNotFoundException("Conversation not found.");
		}
	}

	private String buildContextString(List<Document> similarDocuments) {
		if (similarDocuments == null || similarDocuments.isEmpty()) {
			return "No matching document excerpts found.";
		}

		return similarDocuments.stream().map(doc -> {
			String fileName = (String) doc.getMetadata().getOrDefault("fileName", "Unknown File");
			Object page = doc.getMetadata().getOrDefault("pageNumber", "N/A");
			return String.format("[Source: %s | Page: %s]\n%s", fileName, page, doc.getText());
		}).collect(Collectors.joining("\n\n---\n\n"));
	}

	public SearchResultDto searchSimilarChunks(SearchRequestDto request, User user) {
		List<Document> matchedDocs = retrieveRelevantDocuments(request.getQuery(), request.getDocumentId(),
				request.getTopK(), request.getSimilaritySearch(), user);

		List<CitationDto> citations = matchedDocs.stream().map(this::mapToCitation).toList();

		return SearchResultDto.builder().query(request.getQuery()).totalMatches(citations.size()).matches(citations)
				.build();
	}

	private CitationDto mapToCitation(Document document) {
		Map<String, Object> meta = document.getMetadata();
		UUID docId = null;
		if (meta.get("documentId") != null) {
			try {
				docId = UUID.fromString(meta.get("documentId").toString());
			} catch (Exception ignore) {
			}
		}

		Integer chunkIndex = (meta.get("chunkIndex") instanceof Number n) ? n.intValue() : null;
		Integer pageNumber = (meta.get("pageNumber") instanceof Number n) ? n.intValue()
				: (meta.get("page_number") instanceof Number n2) ? n2.intValue() : null;
		Double score = (meta.get("distance") instanceof Number n) ? 1.0 - n.doubleValue() : null;

		return CitationDto.builder().documentId(docId).fileName((String) meta.getOrDefault("fileName", "Unknown"))
				.chunkIndex(chunkIndex).pageNumber(pageNumber).snippet(document.getText()).similarityScore(score)
				.metadata(meta).build();
	}

	private List<Document> retrieveRelevantDocuments(String query, UUID documentId, Integer topK,
			Double similaritySearch, User user) {

		int requestedTopK = (topK != null && topK > 0) ? topK : appProperties.getRag().getTopK();
		int effectiveTopK = Math.min(requestedTopK, MAX_TOP_K);

		double effectiveSimilarity = (similaritySearch != null) ? similaritySearch
				: appProperties.getRag().getSimilarityThreshold();

		SearchRequest.Builder searchRequestBuilder = SearchRequest.builder().query(query).topK(effectiveTopK);

		if (effectiveSimilarity > 0.0) {
			searchRequestBuilder.similarityThreshold(effectiveSimilarity);
		}

		FilterExpressionBuilder b = new FilterExpressionBuilder();
		Filter.Expression filterExpression = (documentId != null)
				? b.and(b.eq("userId", user.getId().toString()), b.eq("documentId", documentId.toString())).build()
				: b.eq("userId", user.getId().toString()).build();

		searchRequestBuilder.filterExpression(filterExpression);

		List<Document> documents = vectorStore.similaritySearch(searchRequestBuilder.build());
		log.info("Retrieved {} chunks for query (scoped docId: {})", documents.size(), documentId);
		return documents;
	}
}
