package com.nhnacademy.aiflyschedule.common.config;

import com.nhnacademy.aiflyschedule.common.tool.AirlineInfoTool;
import com.nhnacademy.aiflyschedule.common.tool.AirportInfoTool;
import com.nhnacademy.aiflyschedule.common.tool.FlightSearchTool;
import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.McpServerFeatures;
import io.modelcontextprotocol.server.transport.WebMvcSseServerTransportProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.McpToolUtils;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class McpConfig {

    private final FlightSearchTool flightSearchTool;
    private final AirportInfoTool airportInfoTool;
    private final AirlineInfoTool airlineInfoTool;

    @Bean
    public ToolCallbackProvider toolCallbackProvider() {
        return MethodToolCallbackProvider.builder()
                .toolObjects(flightSearchTool, airportInfoTool, airlineInfoTool)
                .build();
    }
}
