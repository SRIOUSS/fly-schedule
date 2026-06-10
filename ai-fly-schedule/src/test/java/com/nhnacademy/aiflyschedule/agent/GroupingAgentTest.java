package com.nhnacademy.aiflyschedule.agent;

import com.nhnacademy.aiflyschedule.dto.FlightInfoResponse;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class GroupingAgentTest {

    private final GroupingAgent groupingAgent = new GroupingAgent();

    private FlightInfoResponse createFlight(String airline, String departureTime) {
        FlightInfoResponse flight = new FlightInfoResponse();
        ReflectionTestUtils.setField(flight, "airlineName", airline);
        ReflectionTestUtils.setField(flight, "departureTime", departureTime);
        return flight;
    }

    @Test
    void groupByAirline() {
        List<FlightInfoResponse> flights = List.of(
                createFlight("아시아나항공", "202606101000"),
                createFlight("아시아나항공", "202606101400"),
                createFlight("진에어", "202606100915")
        );

        Map<String, List<FlightInfoResponse>> result = groupingAgent.groupByAirline(flights);

        assertThat(result).hasSize(2);
        assertThat(result.get("아시아나항공")).hasSize(2);
        assertThat(result.get("진에어")).hasSize(1);
    }

    @Test
    void groupByTimeSlot() {
        List<FlightInfoResponse> flights = List.of(
                createFlight("아시아나항공", "202606100900"),  // 오전
                createFlight("진에어", "202606101400"),        // 오후
                createFlight("제주항공", "202606101820")       // 저녁
        );

        Map<String, List<FlightInfoResponse>> result = groupingAgent.groupByTimeSlot(flights);

        assertThat(result).hasSize(3);
        assertThat(result.get("오전 (00:00~11:59)")).hasSize(1);
        assertThat(result.get("오후 (12:00~17:59)")).hasSize(1);
        assertThat(result.get("저녁 (18:00~23:59)")).hasSize(1);
    }

    @Test
    void groupByAirlineEmpty() {
        Map<String, List<FlightInfoResponse>> result = groupingAgent.groupByAirline(List.of());
        assertThat(result).isEmpty();
    }
}