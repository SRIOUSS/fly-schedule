package com.nhnacademy.aiflyschedule.common.config;

import com.nhnacademy.aiflyschedule.common.tool.AirlineInfoTool;
import com.nhnacademy.aiflyschedule.common.tool.AirportInfoTool;
import com.nhnacademy.aiflyschedule.common.tool.FlightSearchTool;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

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
