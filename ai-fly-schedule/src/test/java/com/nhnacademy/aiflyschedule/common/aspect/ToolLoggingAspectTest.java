package com.nhnacademy.aiflyschedule.common.aspect;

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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ToolLoggingAspectTest {

    @Mock
    private FlightService flightService;

    @Test
    void toolLoggingTest() {
        FlightSearchTool target = new FlightSearchTool(flightService);
        AspectJProxyFactory factory = new AspectJProxyFactory(target);
        factory.addAspect(new ToolLoggingAspect());
        factory.setProxyTargetClass(true);
        FlightSearchTool proxy = factory.getProxy();

        Map<String, List<FlightInfoResponse>> expected = Map.of("아시아나항공", List.of());
        given(flightService.searchByAirline(any(), any(), any())).willReturn(expected);

        Map<String, List<FlightInfoResponse>> result = proxy.searchFlightsByAirline("광주", "제주", "내일");
        assertThat(result).isEqualTo(expected);
        verify(flightService).searchByAirline("광주", "제주", "내일");
    }

}