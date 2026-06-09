package com.nhnacademy.flyclient.controller;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@Slf4j
@RestController
@RequiredArgsConstructor
public class ChatController {

    private final ChatClient ollamaChatClient;
    private final ChatClient geminiChatClient;

    @GetMapping("/")
    public void index(HttpServletResponse response) throws IOException {
        response.sendRedirect("/index.html");
    }

    @GetMapping("/api/chat")
    public String chat(
            @RequestParam String message,
            @RequestParam(defaultValue = "gemini") String model,
            HttpSession session) {

        String conversationId = session.getId();

        log.info("Chat API 호출 (model={}, session={}): {}", model, conversationId, message);

        ChatClient selectedClient = "ollama".equalsIgnoreCase(model) 
                ? ollamaChatClient 
                : geminiChatClient;

        try {
            String response = selectedClient.prompt()
                    .user(message)
                    .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, conversationId))
                    .call()
                    .content();
            
            log.info("AI 응답 완료: {} 자", response != null ? response.length() : 0);
            return response;
        } catch (Exception e) {
            log.error("AI 응답 생성 중 오류 발생", e);
            return "오류가 발생했습니다: " + e.getMessage();
        }
    }
}
