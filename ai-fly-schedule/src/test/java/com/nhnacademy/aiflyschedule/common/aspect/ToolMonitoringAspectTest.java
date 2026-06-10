package com.nhnacademy.aiflyschedule.common.aspect;

import com.nhnacademy.aiflyschedule.common.monitor.PerformanceMonitor;
import com.nhnacademy.aiflyschedule.common.tool.FlightSearchTool;
import com.nhnacademy.aiflyschedule.dto.FlightInfoResponse;
import com.nhnacademy.aiflyschedule.service.FlightService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ToolMonitoringAspectTest {

    @Mock
    private PerformanceMonitor performanceMonitor;

    @Mock
    private FlightService flightService;


    @Test
    void monitoringToolAspectTest() {
        FlightSearchTool target = new FlightSearchTool(flightService);
        AspectJProxyFactory factory = new AspectJProxyFactory(target);
        factory.addAspect(new ToolMonitoringAspect(performanceMonitor));
        FlightSearchTool proxy = factory.getProxy();

        given(flightService.searchByAirline(any(), any(), any())).willAnswer(invocation -> Map.of("아시아나 항공", List.of()));

        Map<String, List<FlightInfoResponse>> result = proxy.searchFlightsByAirline("광주", "제주", "내일");

        assertNotNull(result);
        verify(flightService).searchByAirline("광주", "제주", "내일");
        verify(performanceMonitor).recordToolCall(eq("searchFlightsByAirline"), anyLong());
    }
}