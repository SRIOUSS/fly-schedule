package com.nhnacademy.flyclient.repository;

import com.nhnacademy.flyclient.dto.MessageDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class RedisChatMemoryRepositoryTest {

    @Mock
    private RedisTemplate<String, String> redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @Mock
    private JsonMapper redisJsonMapper;

    @InjectMocks
    private RedisChatMemoryRepository repository;


    @Test
    void findConversationIds() {
        given(redisTemplate.keys("chat:memory:*"))
                .willReturn(Set.of("chat:memory:abc123", "chat:memory:xyz789"));

        List<String> result = repository.findConversationIds();

        assertThat(result).hasSize(2).contains("abc123", "xyz789");
    }

    @Test
    void findConversationIdsEmpty() {
        given(redisTemplate.keys("chat:memory:*")).willReturn(null);

        List<String> result = repository.findConversationIds();

        assertThat(result).isEmpty();
    }

    @Test
    void findByConversationId() throws Exception {
        given(redisTemplate.opsForValue()).willReturn(valueOperations);
        String json = """
                [
                    {"type": "USER", "text": "광주에서 제주 가는 항공편"},
                    {"type": "ASSISTANT", "text": "검색 결과입니다."}
                ]
                """;
        given(valueOperations.get("chat:memory:abc123")).willReturn(json);
        given(redisJsonMapper.readValue(eq(json), any(tools.jackson.core.type.TypeReference.class)))
                .willReturn(List.of(
                        new MessageDto(MessageType.USER, "광주에서 제주 가는 항공편"),
                        new MessageDto(MessageType.ASSISTANT, "검색 결과입니다.")
                ));

        List<Message> result = repository.findByConversationId("abc123");

        assertThat(result).hasSize(2);
        assertThat(result.get(0)).isInstanceOf(UserMessage.class);
        assertThat(result.get(1)).isInstanceOf(AssistantMessage.class);
    }

    @Test
    void findByConversationIdEmpty() {
        given(redisTemplate.opsForValue()).willReturn(valueOperations);
        given(valueOperations.get("chat:memory:abc123")).willReturn(null);
        List<Message> result = repository.findByConversationId("abc123");

        assertThat(result).isEmpty();
    }

    @Test
    void saveAll() {
        given(redisTemplate.opsForValue()).willReturn(valueOperations);
        List<Message> messages = List.of(
                new UserMessage("광주에서 제주 가는 항공편"),
                new AssistantMessage("검색 결과입니다.")
        );
        given(redisJsonMapper.writeValueAsString(any())).willReturn("[{...}]");

        repository.saveAll("abc123", messages);

        verify(valueOperations).set(eq("chat:memory:abc123"), anyString(), eq(30L), eq(TimeUnit.MINUTES));
    }

    @Test
    void saveAllBlankConversationId() {
        List<Message> emptyMessages = List.of();
        assertThatThrownBy(() -> repository.saveAll("", emptyMessages))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("conversationId cannot be blank");
    }

    @Test
    void saveAllSerializationFail() {
        given(redisJsonMapper.writeValueAsString(any()))
                .willThrow(new RuntimeException("직렬화 실패"));

        assertThatNoException().isThrownBy(() ->
                repository.saveAll("abc123", List.of(new UserMessage("테스트"))));
    }

    @Test
    @DisplayName("대화 삭제")
    void deleteByConversationId() {
        repository.deleteByConversationId("abc123");
        verify(redisTemplate).delete("chat:memory:abc123");
    }
}