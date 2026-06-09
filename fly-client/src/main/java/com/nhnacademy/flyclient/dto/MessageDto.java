package com.nhnacademy.flyclient.dto;

import org.springframework.ai.chat.messages.*;

public record MessageDto(MessageType type, String text) {

    public Message toMessage() {
        return switch (type) {
            case USER -> new UserMessage(text);
            case ASSISTANT -> new AssistantMessage(text);
            case SYSTEM -> new SystemMessage(text);
            default -> throw new IllegalArgumentException("지원하지 않는 메시지 타입: %s".formatted(type));
        };
    }
}
