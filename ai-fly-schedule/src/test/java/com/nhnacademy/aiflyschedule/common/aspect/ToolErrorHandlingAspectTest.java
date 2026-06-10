package com.nhnacademy.aiflyschedule.common.aspect;

import com.nhnacademy.aiflyschedule.common.tool.FlightSearchTool;
import com.nhnacademy.aiflyschedule.service.FlightService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class ToolErrorHandlingAspectTest {

    private FlightSearchTool proxy;

    @Mock
    private FlightService flightService;

    @Test
    void errorHandlingAspectTest() {
        FlightSearchTool target = new FlightSearchTool(flightService);
        AspectJProxyFactory factory = new AspectJProxyFactory(target);
        factory.addAspect(new ToolErrorHandlingAspect());
        factory.setProxyTargetClass(true);
        proxy = factory.getProxy();

        given(flightService.searchByAirline(any(), any(), any())).willThrow(new RuntimeException("API 호출 실패"));

        assertThatThrownBy(() -> proxy.searchFlightsByAirline("광주", "제주", "내일"))
                .isInstanceOf(Exception.class)
                .hasMessageContaining("API 호출 실패");
    }
}