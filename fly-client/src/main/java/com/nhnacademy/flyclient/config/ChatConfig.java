package com.nhnacademy.flyclient.config;

import com.nhnacademy.flyclient.repository.RedisChatMemoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class ChatConfig {

    private final ToolCallbackProvider mcpTools;
    private final RedisChatMemoryRepository redisChatMemoryRepository;

    @Bean
    public ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(redisChatMemoryRepository)
                .maxMessages(10)
                .build();
    }

    @Bean
    public ChatClient ollamaChatClient(@Qualifier("ollamaChatModel") ChatModel ollamaChatModel,
                                       ChatMemory chatMemory) {
        return ChatClient.builder(ollamaChatModel)
                .defaultSystem("""
                    당신은 국내 항공편 검색 도우미입니다.
                    사용자의 요청에 따라 반드시 제공된 공항 정보, 항공사 정보, 항공편 검색 도구(Tools)를 활용하여 답변하세요.
                    제공되지 않은 비행 정보나 데이터는 절대 추측하여 답변하지 마세요.
                    """)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultToolCallbacks(mcpTools.getToolCallbacks())
                .build();
    }

    @Bean
    public ChatClient geminiChatClient(@Qualifier("googleGenAiChatModel") ChatModel geminiChatModel,
                                       ChatMemory chatMemory) {
        return ChatClient.builder(geminiChatModel)
                .defaultSystem("""
                    당신은 국내 항공편 검색 도우미입니다.
                    사용자의 요청에 따라 반드시 제공된 공항 정보, 항공사 정보, 항공편 검색 도구(Tools)를 활용하여 답변하세요.
                    제공되지 않은 비행 정보나 데이터는 절대 추측하여 답변하지 마세요.
                    """)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultToolCallbacks(mcpTools.getToolCallbacks())
                .build();
    }
}
