package com.Application.DocumentReader.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.Application.DocumentReader.Exception.ResourceNotFoundException;
import com.Application.DocumentReader.Model.ChatMessage;
import com.Application.DocumentReader.Model.Conversation;
import com.Application.DocumentReader.Model.MessageType;
import com.Application.DocumentReader.Repo.ChatMessageRepository;
import com.Application.DocumentReader.Repo.ConversationRepository;

@Service
public class JpaChatMemory implements ChatMemory {

	private final ChatMessageRepository chatMessageRepository;
	private final ConversationRepository conversationRepository;

	public JpaChatMemory(ChatMessageRepository chatMessageRepository, ConversationRepository conversationRepository) {
		this.chatMessageRepository = chatMessageRepository;
		this.conversationRepository = conversationRepository;
	}

	@Transactional
	@Override
	public void add(String conversationId, List<Message> messages) {
		if (messages == null || messages.isEmpty()) {
			return;
		}

		Conversation conversation = conversationRepository.findById(conversationId)
				.orElseThrow(() -> new ResourceNotFoundException("Conversation not found: " + conversationId));

		List<ChatMessage> entities = new ArrayList<>(messages.size());
		for (Message msg : messages) {
			MessageType type = switch (msg.getMessageType()) {
			case USER -> MessageType.USER;
			case ASSISTANT -> MessageType.ASSISTANT;
			case SYSTEM -> MessageType.SYSTEM;
			default -> MessageType.USER;
			};

			entities.add(ChatMessage.builder().conversation(conversation).messageType(type)
					.content(msg.getText() != null ? msg.getText() : "").createdAt(LocalDateTime.now()).build());
		}

		chatMessageRepository.saveAll(entities);
		conversation.setUpdatedAt(LocalDateTime.now());
		conversationRepository.save(conversation);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Message> get(String conversationId) {
		List<ChatMessage> fetched = chatMessageRepository.findLastNMessages(conversationId, 10);
		if (fetched == null || fetched.isEmpty()) {
			return Collections.emptyList();
		}

		List<ChatMessage> sorted = new ArrayList<>(fetched);
		sorted.sort(Comparator.comparing(ChatMessage::getCreatedAt).thenComparing(ChatMessage::getId,
				Comparator.nullsLast(Comparator.naturalOrder())));

		List<Message> springAIMessages = new ArrayList<>(sorted.size());
		for (ChatMessage chatMessage : sorted) {
			switch (chatMessage.getMessageType()) {
			case USER -> springAIMessages.add(new UserMessage(chatMessage.getContent()));
			case ASSISTANT -> springAIMessages.add(new AssistantMessage(chatMessage.getContent()));
			case SYSTEM -> springAIMessages.add(new SystemMessage(chatMessage.getContent()));
			}
		}

		return springAIMessages;
	}

	@Override
	@Transactional
	public void clear(String conversationId) {
		chatMessageRepository.deleteByConversation_Id(conversationId);
	}
}
