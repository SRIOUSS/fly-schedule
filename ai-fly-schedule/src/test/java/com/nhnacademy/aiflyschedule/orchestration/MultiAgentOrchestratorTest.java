package com.nhnacademy.aiflyschedule.orchestration;

import com.nhnacademy.aiflyschedule.agent.FlightSearchAgent;
import com.nhnacademy.aiflyschedule.dto.FlightInfoResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MultiAgentOrchestratorTest {

    @Mock
    private FlightSearchAgent flightSearchAgent;

    @InjectMocks
    private MultiAgentOrchestrator orchestrator;

    private Map<String, List<FlightInfoResponse>> mockResult;

    @BeforeEach
    void setUp() {
        FlightInfoResponse flight = new FlightInfoResponse();
        ReflectionTestUtils.setField(flight, "airlineName", "아시아나항공");
        ReflectionTestUtils.setField(flight, "departureTime", "202606101000");
        mockResult = Map.of("아시아나항공", List.of(flight));
    }

    @Test
    @DisplayName("기본 검색 조율")
    void coordinateBasicSearch() {
        given(flightSearchAgent.searchAndGroupByAirline("광주", "제주", "내일"))
                .willReturn(mockResult);

        Map<String, List<FlightInfoResponse>> result =
                orchestrator.coordinateBasicSearch("광주", "제주", "내일");

        assertThat(result).containsKey("아시아나항공");
        verify(flightSearchAgent).searchAndGroupByAirline("광주", "제주", "내일");
    }

    @Test
    @DisplayName("시간 필터 검색 조율")
    void coordinateTimeFilterSearch() {
        given(flightSearchAgent.searchWithTimeFilter("광주", "제주", "내일", "1400"))
                .willReturn(mockResult);

        Map<String, List<FlightInfoResponse>> result =
                orchestrator.coordinateTimeFilterSearch("광주", "제주", "내일", "1400");

        assertThat(result).containsKey("아시아나항공");
        verify(flightSearchAgent).searchWithTimeFilter("광주", "제주", "내일", "1400");
    }

    @Test
    @DisplayName("가격 필터 검색 조율")
    void coordinatePriceFilterSearch() {
        given(flightSearchAgent.searchWithPriceFilter("광주", "제주", "내일", 30000, 70000))
                .willReturn(mockResult);

        Map<String, List<FlightInfoResponse>> result =
                orchestrator.coordinatePriceFilterSearch("광주", "제주", "내일", 30000, 70000);

        assertThat(result).containsKey("아시아나항공");
        verify(flightSearchAgent).searchWithPriceFilter("광주", "제주", "내일", 30000, 70000);
    }

    @Test
    @DisplayName("가격 필터 - null 조건 허용")
    void coordinatePriceFilterSearchNullPrice() {
        given(flightSearchAgent.searchWithPriceFilter("광주", "제주", "내일", null, null))
                .willReturn(mockResult);

        Map<String, List<FlightInfoResponse>> result =
                orchestrator.coordinatePriceFilterSearch("광주", "제주", "내일", null, null);

        assertThat(result).containsKey("아시아나항공");
        verify(flightSearchAgent).searchWithPriceFilter("광주", "제주", "내일", null, null);
    }
}