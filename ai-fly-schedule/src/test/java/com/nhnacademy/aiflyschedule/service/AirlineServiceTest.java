package com.nhnacademy.aiflyschedule.service;

import com.nhnacademy.aiflyschedule.dto.AirlineResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AirlineServiceTest {

    @Mock
    private ApiClientService apiClientService;

    @InjectMocks
    private AirlineService airlineService;

    @Test
    void getAirlineList() {
        given(apiClientService.getAirlineList()).willReturn(List.of());
        airlineService.getAirlineList();
        verify(apiClientService, times(1)).getAirlineList();
    }

    @Test
    void getAirlineId() {
        AirlineResponse airlineResponse = new AirlineResponse("AAR", "아시아나항공");
        given(apiClientService.getAirlineList()).willReturn(List.of(airlineResponse));
        String result = airlineService.getAirlineId("아시아나항공");
        assertThat(result).isEqualTo("AAR");
    }
}