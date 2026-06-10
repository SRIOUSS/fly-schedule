package com.nhnacademy.aiflyschedule.service;

import com.nhnacademy.aiflyschedule.dto.FlightInfoResponse;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class FlightGroupingServiceTest {

    private final FlightGroupingService flightGroupingService = new FlightGroupingService();

    private FlightInfoResponse createFlight(String airlineName, String departureTime, int economyCharge) {
        FlightInfoResponse flight = new FlightInfoResponse();
        ReflectionTestUtils.setField(flight, "airlineName", airlineName);
        ReflectionTestUtils.setField(flight, "departureTime", departureTime);
        ReflectionTestUtils.setField(flight, "economyCharge", economyCharge);
        return flight;
    }

    @Test
    void groupByAirline() {
        List<FlightInfoResponse> flights = List.of(
                createFlight("아시아나항공", "202606101000", 49800),
                createFlight("아시아나항공", "202606101300", 49800),
                createFlight("진에어", "202606100915", 0)
        );

        Map<String, List<FlightInfoResponse>> result = flightGroupingService.groupByAirline(flights);

        assertThat(result).hasSize(2);
        assertThat(result.get("아시아나항공")).hasSize(2);
        assertThat(result.get("진에어")).hasSize(1);
    }

    @Test
    void groupByTimeSlot() {
        List<FlightInfoResponse> flights = List.of(
                createFlight("아시아나항공", "202606100900", 49800),
                createFlight("진에어", "202606101400", 0),
                createFlight("제주항공", "202606101820", 0)
        );

        Map<String, List<FlightInfoResponse>> result = flightGroupingService.groupByTimeSlot(flights);

        assertThat(result).hasSize(3);
        assertThat(result.get("오전 (00:00~11:59)")).hasSize(1);
        assertThat(result.get("오후 (12:00~17:59)")).hasSize(1);
        assertThat(result.get("저녁 (18:00~23:59)")).hasSize(1);
    }

    @Test
    void groupByAirlineFilterByTime() {
        List<FlightInfoResponse> flights = List.of(
                createFlight("아시아나항공", "202606101000", 49800),
                createFlight("아시아나항공", "202606101400", 49800),
                createFlight("진에어", "202606101600", 0)
        );

        Map<String, List<FlightInfoResponse>> result =
                flightGroupingService.groupByAirlineFilterByTime(flights, "1400");

        assertThat(result.get("아시아나항공")).hasSize(1);
        assertThat(result.get("아시아나항공").getFirst().getDepartureTime()).isEqualTo("202606101400");

        assertThat(result.get("진에어")).hasSize(1);
    }

    @Test
    void groupByAirlineFilterByPrice() {
        List<FlightInfoResponse> flights = List.of(
                createFlight("아시아나항공", "202606101000", 49800),
                createFlight("대한항공", "202606101040", 80000),
                createFlight("진에어", "202606100915", 0)
        );

        Map<String, List<FlightInfoResponse>> result =
                flightGroupingService.groupByAirlineFilterByPrice(flights, 30000, 70000);

        assertThat(result).hasSize(1);
        assertThat(result.get("아시아나항공")).hasSize(1);
    }

    @Test
    void groupByAirlineFilterByPriceNullMin() {
        List<FlightInfoResponse> flights = List.of(
                createFlight("아시아나항공", "202606101000", 49800),
                createFlight("대한항공", "202606101040", 30000)
        );

        Map<String, List<FlightInfoResponse>> result =
                flightGroupingService.groupByAirlineFilterByPrice(flights, null, 70000);

        assertThat(result).hasSize(2);
    }

    @Test
    void groupByAirlineFilterByPriceNullMax() {
        List<FlightInfoResponse> flights = List.of(
                createFlight("아시아나항공", "202606101000", 49800),
                createFlight("대한항공", "202606101040", 100000)
        );

        Map<String, List<FlightInfoResponse>> result =
                flightGroupingService.groupByAirlineFilterByPrice(flights, 30000, null);

        assertThat(result).hasSize(2);
    }
}