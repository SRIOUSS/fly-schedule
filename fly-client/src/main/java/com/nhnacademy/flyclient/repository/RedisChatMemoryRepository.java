package com.nhnacademy.flyclient.repository;

import com.nhnacademy.flyclient.dto.MessageDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class RedisChatMemoryRepository implements ChatMemoryRepository {

    private final RedisTemplate<String, String> redisTemplate;
    private final JsonMapper redisJsonMapper;
    private static final String KEY_PREFIX = "chat:memory:";


    private String key(String conversationId) {
        return KEY_PREFIX + conversationId;
    }

    @Override
    public @NonNull List<String> findConversationIds() {
        Set<String> keys = redisTemplate.keys(KEY_PREFIX + "*");
        if (Objects.isNull(keys)) {
            return Collections.emptyList();
        }
        return keys.stream().map(k -> k.replace(KEY_PREFIX, "")).toList();
    }

    @Override
    public @NonNull List<Message> findByConversationId(@NonNull String conversationId) {
        String json = redisTemplate.opsForValue().get(key(conversationId));
        if (json == null) {
            return Collections.emptyList();
        }
        try {
            List<MessageDto> dtos = redisJsonMapper.readValue(json, new TypeReference<>() {});
            return dtos.stream()
                    .map(MessageDto::toMessage)
                    .toList();
        } catch (Exception e) {
            log.error("Redis Message 역직렬화 실패: {}", conversationId, e);
            return Collections.emptyList();
        }
    }

    @Override
    public void saveAll(String conversationId, @NonNull List<Message> messages) {
        if (conversationId.isBlank()) {
            throw new IllegalArgumentException("conversationId cannot be blank");
        }
        try {
            List<MessageDto> dtos = messages.stream()
                    .map(m -> new MessageDto(m.getMessageType(), m.getText()))
                    .toList();
            String json = redisJsonMapper.writeValueAsString(dtos);
            redisTemplate.opsForValue().set(key(conversationId), json, 30, TimeUnit.MINUTES);
            log.debug("Conversation saved: {}, ({}개 메시지)", conversationId, messages.size());
        } catch (Exception e) {
            log.error("Redis message 직렬화 실패: {}", conversationId, e);
        }
    }

    @Override
    public void deleteByConversationId(@NonNull String conversationId) {
        redisTemplate.delete(key(conversationId));
    }
}