package com.javatoai.chat.service;

import com.javatoai.chat.config.AiProperties;
import com.javatoai.chat.dto.ChatDtos.ChatMessage;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.StreamingChatResponseHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class ChatStreamService {

    private static final Logger log = LoggerFactory.getLogger(ChatStreamService.class);

    private final StreamingChatModel chatModel;
    private final AiProperties aiProperties;

    public ChatStreamService(StreamingChatModel chatModel, AiProperties aiProperties) {
        this.chatModel = chatModel;
        this.aiProperties = aiProperties;
    }

    public SseEmitter stream(List<ChatMessage> messages) {
        SseEmitter emitter = new SseEmitter(0L);
        AtomicBoolean completed = new AtomicBoolean(false);

        if (!StringUtils.hasText(aiProperties.apiKey())) {
            safeError(emitter, completed, "AI_API_KEY is not set. Export AI_API_KEY and restart.");
            return emitter;
        }

        emitter.onTimeout(() -> safeComplete(emitter, completed));
        emitter.onCompletion(() -> completed.set(true));
        emitter.onError(error -> completed.set(true));

        ChatRequest request = ChatRequest.builder()
                .messages(messages.stream().map(this::toLangChainMessage).toList())
                .build();

        chatModel.chat(request, new StreamingChatResponseHandler() {
            @Override
            public void onPartialResponse(String partialResponse) {
                // JSON-wrap tokens so leading spaces survive SSE "data: " stripping.
                if (!completed.get() && partialResponse != null && !partialResponse.isEmpty()) {
                    try {
                        emitter.send(SseEmitter.event()
                                .name("message")
                                .data(Map.of("c", partialResponse), MediaType.APPLICATION_JSON));
                    } catch (IOException error) {
                        log.debug("Client disconnected while streaming", error);
                        completed.set(true);
                        emitter.completeWithError(error);
                    }
                }
            }

            @Override
            public void onCompleteResponse(ChatResponse completeResponse) {
                safeComplete(emitter, completed);
            }

            @Override
            public void onError(Throwable error) {
                log.error("LangChain4j streaming request failed", error);
                safeError(emitter, completed,
                        error.getMessage() != null ? error.getMessage() : "model request failed");
            }
        });

        return emitter;
    }

    private dev.langchain4j.data.message.ChatMessage toLangChainMessage(ChatMessage message) {
        return switch (message.role().toLowerCase()) {
            case "system" -> SystemMessage.from(message.content());
            case "assistant" -> AiMessage.from(message.content());
            default -> UserMessage.from(message.content());
        };
    }

    private void safeComplete(SseEmitter emitter, AtomicBoolean completed) {
        if (completed.compareAndSet(false, true)) {
            try {
                emitter.send(SseEmitter.event().name("done").data("[DONE]"));
            } catch (IOException ignored) {
                // Client may already be gone.
            }
            emitter.complete();
        }
    }

    private void safeError(SseEmitter emitter, AtomicBoolean completed, String message) {
        if (completed.compareAndSet(false, true)) {
            try {
                emitter.send(SseEmitter.event().name("error").data(message));
            } catch (IOException ignored) {
                // Client may already be gone.
            }
            emitter.complete();
        }
    }
}
