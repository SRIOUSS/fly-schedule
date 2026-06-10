package com.nhnacademy.aiflyschedule.service;

import com.nhnacademy.aiflyschedule.dto.AirportResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AirportCodeServiceTest {

    @Mock
    private ApiClientService apiClientService;

    @InjectMocks
    private AirportCodeService airportCodeService;

    private AirportResponse createAirport(String airportId, String airportNm) {
        AirportResponse airport = new AirportResponse();
        ReflectionTestUtils.setField(airport, "airportId", airportId);
        ReflectionTestUtils.setField(airport, "airportNm", airportNm);
        return airport;
    }

    @Test
    void getAirportCode() {
        given(apiClientService.getAirportList())
                .willReturn(List.of(createAirport("NAARKJJ", "광주")));

        String result = airportCodeService.getAirportCode("광주");
        assertThat(result).isEqualTo("NAARKJJ");
        verify(apiClientService).getAirportList();
    }


    @Test
    void getAirportCodeNotFound() {
        given(apiClientService.getAirportList()).willReturn(List.of());

        assertThatThrownBy(() -> airportCodeService.getAirportCode("화성"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("화성");
    }

    @ParameterizedTest
    @CsvSource({
            "광주,      NAARKJJ",
            "광주공항,  NAARKJJ",
            "광주(국내), NAARKJJ",
            "광 주,     NAARKJJ"
    })
    void getAirportCodeNormalize(String input, String expected) {
        given(apiClientService.getAirportList())
                .willReturn(List.of(createAirport("NAARKJJ", "광주")));

        String result = airportCodeService.getAirportCode(input);
        assertThat(result).isEqualTo(expected);
    }
}