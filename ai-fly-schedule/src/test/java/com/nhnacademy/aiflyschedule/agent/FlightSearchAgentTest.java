package com.nhnacademy.aiflyschedule.agent;

import com.nhnacademy.aiflyschedule.dto.FlightInfoResponse;
import com.nhnacademy.aiflyschedule.service.ApiClientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class FlightSearchAgentTest {

    @Mock
    private ApiClientService apiClientService;
    @Mock
    private DateParserAgent dateParserAgent;
    @Mock
    private AirportCodeAgent airportCodeAgent;
    @Mock
    private GroupingAgent groupingAgent;
    @Mock
    private TimeFilterAgent timeFilterAgent;
    @Mock
    private PriceFilterAgent priceFilterAgent;

    @InjectMocks
    private FlightSearchAgent flightSearchAgent;

    private FlightInfoResponse createFlight(String airline, String depTime, int price) {
        FlightInfoResponse f = new FlightInfoResponse();
        ReflectionTestUtils.setField(f, "airlineName", airline);
        ReflectionTestUtils.setField(f, "departureTime", depTime);
        ReflectionTestUtils.setField(f, "economyCharge", price);
        return f;
    }

    @BeforeEach
    void setUp() {
        given(airportCodeAgent.getAirportCode("광주")).willReturn("NAARKJJ");
        given(airportCodeAgent.getAirportCode("제주")).willReturn("NAARKPC");
        given(dateParserAgent.parseDate("내일")).willReturn("20260611");
    }

    @Test
    void searchAndGroupByAirline() {
        List<FlightInfoResponse> flights = List.of(createFlight("아시아나항공", "202606111000", 49800));
        Map<String, List<FlightInfoResponse>> grouped = Map.of("아시아나항공", flights);

        given(apiClientService.getFlightSchedule("NAARKJJ", "NAARKPC", "20260611")).willReturn(flights);
        given(groupingAgent.groupByAirline(flights)).willReturn(grouped);

        Map<String, List<FlightInfoResponse>> result =
                flightSearchAgent.searchAndGroupByAirline("광주", "제주", "내일");

        assertThat(result).containsKey("아시아나항공");
        verify(groupingAgent).groupByAirline(flights);
    }

    @Test
    void searchWithTimeFilter() {
        List<FlightInfoResponse> flights = List.of(createFlight("아시아나항공", "202606111400", 49800));
        Map<String, List<FlightInfoResponse>> grouped = Map.of("아시아나항공", flights);

        given(apiClientService.getFlightSchedule(any(), any(), any())).willReturn(flights);
        given(groupingAgent.groupByAirline(flights)).willReturn(grouped);
        given(timeFilterAgent.parseTime("1400")).willReturn(LocalTime.of(14, 0));
        given(timeFilterAgent.filterAfterTime(flights, LocalTime.of(14, 0))).willReturn(flights);

        Map<String, List<FlightInfoResponse>> result =
                flightSearchAgent.searchWithTimeFilter("광주", "제주", "내일", "1400");

        assertThat(result).containsKey("아시아나항공");
    }

    @Test
    void searchWithPriceFilter() {
        List<FlightInfoResponse> flights = List.of(createFlight("아시아나항공", "202606111000", 49800));
        Map<String, List<FlightInfoResponse>> grouped = Map.of("아시아나항공", flights);

        given(apiClientService.getFlightSchedule(any(), any(), any())).willReturn(flights);
        given(groupingAgent.groupByAirline(flights)).willReturn(grouped);
        given(priceFilterAgent.filterByPriceRange(flights, 30000, 70000)).willReturn(flights);

        Map<String, List<FlightInfoResponse>> result =
                flightSearchAgent.searchWithPriceFilter("광주", "제주", "내일", 30000, 70000);

        assertThat(result).containsKey("아시아나항공");
    }
}