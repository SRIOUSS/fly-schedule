package com.nhnacademy.aiflyschedule.common.config;

import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class McpConfigTest {

    @Autowired
    private ToolCallbackProvider toolCallbackProvider;

    @Test
    void toolCallbackProviderBeanExists() {
        assertThat(toolCallbackProvider).isNotNull();
    }

    @Test
    void toolNamesRegisteredTest() {
        ToolCallback[] callbacks = toolCallbackProvider.getToolCallbacks();
        List<String> toolNames = Arrays.stream(callbacks)
                .map(callback -> callback.getToolDefinition().name())  // ← 수정
                .toList();
        assertThat(toolNames).contains(
                "searchFlightsByAirline",
                "searchByTimeSlot",
                "filterByTime",
                "getAirportList",
                "getAirportList",
                "getAirlineList",
                "getAirlineId"
        );
    }
}