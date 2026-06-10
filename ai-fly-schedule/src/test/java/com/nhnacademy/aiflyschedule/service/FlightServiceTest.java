package com.nhnacademy.aiflyschedule.service;

import com.nhnacademy.aiflyschedule.dto.FlightInfoResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class FlightServiceTest {

    @Mock
    private ApiClientService apiClientService;

    @Mock
    private AirportCodeService airportCodeService;

    @Mock
    private FlightGroupingService flightGroupingService;

    @InjectMocks
    private FlightService flightService;

    private FlightInfoResponse createFlight(String departureTime) {
        FlightInfoResponse flight = new FlightInfoResponse();
        ReflectionTestUtils.setField(flight, "airlineName", "아시아나항공");
        ReflectionTestUtils.setField(flight, "departureTime", departureTime);
        ReflectionTestUtils.setField(flight, "economyCharge", 49800);
        return flight;
    }

    @BeforeEach
    void setUp() {
        given(airportCodeService.getAirportCode("광주")).willReturn("NAARKJJ");
        given(airportCodeService.getAirportCode("제주")).willReturn("NAARKPC");
    }

    @Test
    void getFlights() {
        List<FlightInfoResponse> flights = List.of(
                createFlight("202606101000")
        );
        given(apiClientService.getFlightSchedule(eq("NAARKJJ"), eq("NAARKPC"), anyString()))
                .willReturn(flights);
        List<FlightInfoResponse> result = flightService.getFlights("광주", "제주", "내일");

        assertThat(result).hasSize(1);
        verify(airportCodeService).getAirportCode("광주");
        verify(airportCodeService).getAirportCode("제주");
        verify(apiClientService).getFlightSchedule(eq("NAARKJJ"), eq("NAARKPC"), anyString());
    }

    @Test
    void searchByAirline() {
        List<FlightInfoResponse> flights = List.of(
                createFlight("202606101000")
        );
        Map<String, List<FlightInfoResponse>> grouped = Map.of("아시아나항공", flights);

        given(apiClientService.getFlightSchedule(any(), any(), any())).willReturn(flights);
        given(flightGroupingService.groupByAirline(flights)).willReturn(grouped);

        Map<String, List<FlightInfoResponse>> result =
                flightService.searchByAirline("광주", "제주", "내일");

        assertThat(result).containsKey("아시아나항공");
        verify(flightGroupingService).groupByAirline(flights);
    }

    @Test
    void searchByTimeSlot() {
        List<FlightInfoResponse> flights = List.of(
                createFlight("202606101000")
        );
        Map<String, List<FlightInfoResponse>> grouped = Map.of("오전 (00:00~11:59)", flights);

        given(apiClientService.getFlightSchedule(any(), any(), any())).willReturn(flights);
        given(flightGroupingService.groupByTimeSlot(flights)).willReturn(grouped);

        Map<String, List<FlightInfoResponse>> result =
                flightService.searchByTimeSlot("광주", "제주", "내일");

        assertThat(result).containsKey("오전 (00:00~11:59)");
        verify(flightGroupingService).groupByTimeSlot(flights);
    }

    @Test
    void filterByTime() {
        List<FlightInfoResponse> flights = List.of(
                createFlight("202606101400")
        );
        Map<String, List<FlightInfoResponse>> filtered = Map.of("아시아나항공", flights);

        given(apiClientService.getFlightSchedule(any(), any(), any())).willReturn(flights);
        given(flightGroupingService.groupByAirlineFilterByTime(flights, "1400")).willReturn(filtered);

        Map<String, List<FlightInfoResponse>> result =
                flightService.filterByTime("광주", "제주", "내일", "1400");

        assertThat(result).containsKey("아시아나항공");
        verify(flightGroupingService).groupByAirlineFilterByTime(flights, "1400");
    }

    @Test
    void filterByPrice() {
        List<FlightInfoResponse> flights = List.of(
                createFlight("202606101000")
        );
        Map<String, List<FlightInfoResponse>> filtered = Map.of("아시아나항공", flights);

        given(apiClientService.getFlightSchedule(any(), any(), any())).willReturn(flights);
        given(flightGroupingService.groupByAirlineFilterByPrice(flights, 30000, 70000))
                .willReturn(filtered);

        Map<String, List<FlightInfoResponse>> result =
                flightService.filterByPrice("광주", "제주", "내일", 30000, 70000);

        assertThat(result).containsKey("아시아나항공");
        verify(flightGroupingService).groupByAirlineFilterByPrice(flights, 30000, 70000);
    }
}