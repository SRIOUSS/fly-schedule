package com.nhnacademy.aiflyschedule.common.aspect;

import com.nhnacademy.aiflyschedule.common.monitor.PerformanceMonitor;
import com.nhnacademy.aiflyschedule.common.tool.FlightSearchTool;
import com.nhnacademy.aiflyschedule.service.FlightService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ToolMonitoringAspectTest {

    private FlightSearchTool proxy;

    @Mock
    private PerformanceMonitor performanceMonitor;

    @Mock
    private FlightService flightService;


    @Test
    void monitoringToolAspectTest() {
        FlightSearchTool target = new FlightSearchTool(flightService);
        AspectJProxyFactory factory = new AspectJProxyFactory(target);
        factory.addAspect(new ToolMonitoringAspect(performanceMonitor));
        proxy = factory.getProxy();

//        given(flightService.searchByAirline(any(), any(), any())).willReturn(invocation -> {
//
//        })
    }
}