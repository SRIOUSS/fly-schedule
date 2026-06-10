package com.nhnacademy.aiflyschedule.agent;

import com.nhnacademy.aiflyschedule.common.properties.ApiProperties;
import com.nhnacademy.aiflyschedule.dto.AirportResponse;
import com.nhnacademy.aiflyschedule.dto.ApiResponseWrapper;
import org.junit.jupiter.api.BeforeEach;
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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class AirportCodeAgentTest {

    @Mock
    private RestClient restClient;

    @Mock
    private RestClient.RequestHeadersUriSpec<?> requestHeadersUriSpec;

    @Mock
    private RestClient.RequestHeadersSpec<?> requestHeadersSpec;

    @Mock
    private RestClient.ResponseSpec responseSpec;

    @Mock
    private ApiProperties apiProperties;

    @InjectMocks
    private AirportCodeAgent airportCodeAgent;

    @BeforeEach
    void setUp() {
        lenient().when(apiProperties.getServiceKey()).thenReturn("testKey");
        lenient().doReturn(requestHeadersUriSpec).when(restClient).get();
        lenient().doReturn(requestHeadersSpec).when(requestHeadersUriSpec).uri(any(Function.class));
        lenient().doReturn(responseSpec).when(requestHeadersSpec).retrieve();
    }

    private AirportResponse createAirport(String id, String nm) {
        AirportResponse airport = new AirportResponse();
        ReflectionTestUtils.setField(airport, "airportId", id);
        ReflectionTestUtils.setField(airport, "airportNm", nm);
        return airport;
    }

    private ApiResponseWrapper<AirportResponse> createWrapper(List<AirportResponse> airports) {
        ApiResponseWrapper<AirportResponse> wrapper = new ApiResponseWrapper<>();
        ApiResponseWrapper.ApiResponse<AirportResponse> response = new ApiResponseWrapper.ApiResponse<>();
        ApiResponseWrapper.ResponseHeader header = new ApiResponseWrapper.ResponseHeader();
        ApiResponseWrapper.ResponseBody<AirportResponse> body = new ApiResponseWrapper.ResponseBody<>();
        ApiResponseWrapper.Items<AirportResponse> items = new ApiResponseWrapper.Items<>();
        ReflectionTestUtils.setField(header, "resultCode", "00");
        ReflectionTestUtils.setField(items, "item", airports);
        ReflectionTestUtils.setField(body, "items", items);
        ReflectionTestUtils.setField(response, "header", header);
        ReflectionTestUtils.setField(response, "body", body);
        ReflectionTestUtils.setField(wrapper, "response", response);
        return wrapper;
    }

    @Test
    void getAirportCode() {
        given(responseSpec.body(any(ParameterizedTypeReference.class)))
                .willReturn(createWrapper(List.of(createAirport("NAARKJJ", "광주"))));

        assertThat(airportCodeAgent.getAirportCode("광주")).isEqualTo("NAARKJJ");
    }

    @Test
    void getAirportCodeAlreadyCode() {
        assertThat(airportCodeAgent.getAirportCode("NAARKJJ")).isEqualTo("NAARKJJ");
    }

    @Test
    void getAirportCodeNull() {
        assertThatThrownBy(() -> airportCodeAgent.getAirportCode(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void getAirportCodeNotFound() {
        given(responseSpec.body(any(ParameterizedTypeReference.class)))
                .willReturn(createWrapper(List.of()));

        assertThatThrownBy(() -> airportCodeAgent.getAirportCode("화성"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("화성");
    }

    @Test
    void isValidAirport() {
        given(responseSpec.body(any(ParameterizedTypeReference.class)))
                .willReturn(createWrapper(List.of(createAirport("NAARKJJ", "광주"))));

        assertThat(airportCodeAgent.isValidAirport("광주")).isTrue();
    }

    @Test
    void isValidAirportFalse() {
        given(responseSpec.body(any(ParameterizedTypeReference.class)))
                .willReturn(createWrapper(List.of()));

        assertThat(airportCodeAgent.isValidAirport("화성")).isFalse();
    }

    @Test
    void isValidAirportNull() {
        assertThat(airportCodeAgent.isValidAirport(null)).isFalse();
    }
}