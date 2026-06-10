package com.nhnacademy.aiflyschedule.service;

import com.nhnacademy.aiflyschedule.common.properties.ApiProperties;
import com.nhnacademy.aiflyschedule.dto.AirlineResponse;
import com.nhnacademy.aiflyschedule.dto.AirportResponse;
import com.nhnacademy.aiflyschedule.dto.ApiResponseWrapper;
import com.nhnacademy.aiflyschedule.dto.FlightInfoResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class ApiClientServiceTest {

    @Mock
    private RestClient restClient;

    @Mock
    private RestClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @Mock
    private RestClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private RestClient.ResponseSpec responseSpec;

    @Mock
    private ApiProperties apiProperties;

    @InjectMocks
    private ApiClientService apiClientService;

    @BeforeEach
    void setUp() {
        lenient().when(apiProperties.getServiceKey()).thenReturn("testServiceKey");
        given(restClient.get()).willReturn(requestHeadersUriSpec);
        given(requestHeadersUriSpec.uri(any(Function.class))).willReturn(requestHeadersSpec);
        given(requestHeadersSpec.retrieve()).willReturn(responseSpec);
    }

    @Test
    void getFlightScheduleSuccess() {
        FlightInfoResponse flight = new FlightInfoResponse();
        ReflectionTestUtils.setField(flight, "flightId", "OZ8141");

        ApiResponseWrapper<FlightInfoResponse> wrapper = createWrapper("00", List.of(flight));
        given(responseSpec.body(any(ParameterizedTypeReference.class))).willReturn(wrapper);

        List<FlightInfoResponse> result = apiClientService.getFlightSchedule("NAARKJJ", "NAARKPC", "20260610");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getFlightId()).isEqualTo("OZ8141");
    }

    @Test
    @DisplayName("항공편 조회 API 에러 시 빈 리스트 반환")
    void getFlightScheduleApiError() {
        ApiResponseWrapper<FlightInfoResponse> wrapper = createWrapper("99", List.of());
        given(responseSpec.body(any(ParameterizedTypeReference.class))).willReturn(wrapper);

        List<FlightInfoResponse> result = apiClientService.getFlightSchedule("NAARKJJ", "NAARKPC", "20260610");
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("항공편 조회 예외 발생 시 빈 리스트 반환")
    void getFlightScheduleException() {
        given(responseSpec.body(any(ParameterizedTypeReference.class)))
                .willThrow(new RuntimeException("API 호출 실패"));

        List<FlightInfoResponse> result = apiClientService.getFlightSchedule("NAARKJJ", "NAARKPC", "20260610");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("공항 목록 조회 성공")
    void getAirportListSuccess() {
        AirportResponse airport = new AirportResponse();
        ReflectionTestUtils.setField(airport, "airportId", "NAARKJJ");
        ReflectionTestUtils.setField(airport, "airportNm", "광주");

        ApiResponseWrapper<AirportResponse> wrapper = createWrapper("00", List.of(airport));
        given(responseSpec.body(any(ParameterizedTypeReference.class))).willReturn(wrapper);

        List<AirportResponse> result = apiClientService.getAirportList();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getAirportId()).isEqualTo("NAARKJJ");
    }

    @Test
    @DisplayName("항공사 목록 조회 성공")
    void getAirlineListSuccess() {
        AirlineResponse airline = new AirlineResponse("AAR", "아시아나항공");
        ApiResponseWrapper<AirlineResponse> wrapper = createWrapper("00", List.of(airline));
        given(responseSpec.body(any(ParameterizedTypeReference.class))).willReturn(wrapper);

        List<AirlineResponse> result = apiClientService.getAirlineList();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getAirlineId()).isEqualTo("AAR");
    }

    private <T> ApiResponseWrapper<T> createWrapper(String resultCode, List<T> items) {
        ApiResponseWrapper<T> wrapper = new ApiResponseWrapper<>();
        ApiResponseWrapper.ApiResponse<T> response = new ApiResponseWrapper.ApiResponse<>();
        ApiResponseWrapper.ResponseHeader header = new ApiResponseWrapper.ResponseHeader();
        ApiResponseWrapper.ResponseBody<T> body = new ApiResponseWrapper.ResponseBody<>();
        ApiResponseWrapper.Items<T> itemsWrapper = new ApiResponseWrapper.Items<>();

        ReflectionTestUtils.setField(header, "resultCode", resultCode);
        ReflectionTestUtils.setField(header, "resultMessage", "OK");
        ReflectionTestUtils.setField(itemsWrapper, "item", items);
        ReflectionTestUtils.setField(body, "items", itemsWrapper);
        ReflectionTestUtils.setField(response, "header", header);
        ReflectionTestUtils.setField(response, "body", body);
        ReflectionTestUtils.setField(wrapper, "response", response);

        return wrapper;
    }
}