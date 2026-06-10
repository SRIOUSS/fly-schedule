package com.nhnacademy.aiflyschedule.agent;

import com.nhnacademy.aiflyschedule.dto.FlightInfoResponse;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PriceFilterAgentTest {

    private final PriceFilterAgent priceFilterAgent = new PriceFilterAgent();

    private FlightInfoResponse createFlight(String airline, int price) {
        FlightInfoResponse flight = new FlightInfoResponse();
        ReflectionTestUtils.setField(flight, "airlineName", airline);
        ReflectionTestUtils.setField(flight, "economyCharge", price);
        return flight;
    }

    @Test
    void filterByPriceRange() {
        List<FlightInfoResponse> flights = List.of(
                createFlight("아시아나항공", 49800),
                createFlight("대한항공", 80000),
                createFlight("진에어", 0)
        );

        List<FlightInfoResponse> result = priceFilterAgent.filterByPriceRange(flights, 30000, 70000);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getAirlineName()).isEqualTo("아시아나항공");
    }

    @Test
    void filterByPriceRangeNullMin() {
        List<FlightInfoResponse> flights = List.of(
                createFlight("아시아나항공", 49800),
                createFlight("대한항공", 30000)
        );

        List<FlightInfoResponse> result = priceFilterAgent.filterByPriceRange(flights, null, 70000);

        assertThat(result).hasSize(2);
    }

    @Test
    void filterByPriceRangeNullMax() {
        List<FlightInfoResponse> flights = List.of(
                createFlight("아시아나항공", 49800),
                createFlight("대한항공", 100000)
        );

        List<FlightInfoResponse> result = priceFilterAgent.filterByPriceRange(flights, 30000, null);

        assertThat(result).hasSize(2);
    }

    @Test
    void filterByPriceRangeZeroPrice() {
        List<FlightInfoResponse> flights = List.of(
                createFlight("진에어", 0),
                createFlight("아시아나항공", 49800)
        );

        List<FlightInfoResponse> result = priceFilterAgent.filterByPriceRange(flights, null, null);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getAirlineName()).isEqualTo("아시아나항공");
    }

    @Test
    void filterByPriceRangeEmpty() {
        assertThat(priceFilterAgent.filterByPriceRange(List.of(), 30000, 70000)).isEmpty();
        assertThat(priceFilterAgent.filterByPriceRange(null, 30000, 70000)).isEmpty();
    }

    @Test
    void findCheapest() {
        List<FlightInfoResponse> flights = List.of(
                createFlight("아시아나항공", 49800),
                createFlight("대한항공", 30000),
                createFlight("진에어", 0)
        );

        FlightInfoResponse result = priceFilterAgent.findCheapest(flights);

        assertThat(result.getAirlineName()).isEqualTo("대한항공");
    }

    @Test
    void findMostExpensive() {
        List<FlightInfoResponse> flights = List.of(
                createFlight("아시아나항공", 49800),
                createFlight("대한항공", 80000)
        );

        FlightInfoResponse result = priceFilterAgent.findMostExpensive(flights);

        assertThat(result.getAirlineName()).isEqualTo("대한항공");
    }

    @Test
    void calculateAveragePrice() {
        List<FlightInfoResponse> flights = List.of(
                createFlight("아시아나항공", 50000),
                createFlight("대한항공", 100000),
                createFlight("진에어", 0)
        );

        double result = priceFilterAgent.calculateAveragePrice(flights);

        assertThat(result).isEqualTo(75000.0);
    }
}