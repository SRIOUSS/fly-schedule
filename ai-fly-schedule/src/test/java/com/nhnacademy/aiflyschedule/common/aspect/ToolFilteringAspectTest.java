package com.nhnacademy.aiflyschedule.common.aspect;

import com.nhnacademy.aiflyschedule.common.tool.AirportInfoTool;
import com.nhnacademy.aiflyschedule.service.AirportCodeService;
import com.nhnacademy.aiflyschedule.service.ApiClientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class ToolFilteringAspectTest {

    private AirportInfoTool proxy;

    @Mock
    private AirportCodeService airportCodeService;

    @Mock
    private ApiClientService apiClientService;

    @BeforeEach
    void setUp() {
        AirportInfoTool target = new AirportInfoTool(airportCodeService, apiClientService);
        AspectJProxyFactory factory = new AspectJProxyFactory(target);
        factory.addAspect(new ToolFilteringAspect());
        factory.setProxyTargetClass(true);
        proxy = factory.getProxy();

    }

    @Test
    void shortResultPassThrough() {
        given(airportCodeService.getAirportCode("광주")).willReturn("NAARKJ");
        String result = proxy.getAirportCode("광주");
        assertThat(result).isEqualTo("NAARKJ");
    }

    @Test
    void longResultTruncated() {
        String longString = "a".repeat(1000);
        given(airportCodeService.getAirportCode("광주")).willReturn(longString);
        String result = proxy.getAirportCode("광주");

        assertThat(result).hasSize(503).endsWith("...");
    }
}