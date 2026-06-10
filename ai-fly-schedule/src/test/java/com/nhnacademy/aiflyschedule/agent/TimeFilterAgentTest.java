package com.nhnacademy.aiflyschedule.agent;

import com.nhnacademy.aiflyschedule.dto.FlightInfoResponse;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TimeFilterAgentTest {

    private final TimeFilterAgent timeFilterAgent = new TimeFilterAgent();

    private FlightInfoResponse createFlight(String departureTime) {
        FlightInfoResponse flight = new FlightInfoResponse();
        ReflectionTestUtils.setField(flight, "departureTime", departureTime);
        return flight;
    }

    @Test
    void parseTime24Hour() {
        assertThat(timeFilterAgent.parseTime("1400")).isEqualTo(LocalTime.of(14, 0));
    }

    @Test
    void parseTimeWithColon() {
        assertThat(timeFilterAgent.parseTime("14:00")).isEqualTo(LocalTime.of(14, 0));
    }

    @Test
    void parseTimeAfternoon() {
        assertThat(timeFilterAgent.parseTime("오후 2시")).isEqualTo(LocalTime.of(14, 0));
    }

    @Test
    void parseTimeMorning() {
        assertThat(timeFilterAgent.parseTime("오전 9시")).isEqualTo(LocalTime.of(9, 0));
    }

    @Test
    void parseTimeNull() {
        assertThatThrownBy(() -> timeFilterAgent.parseTime(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void parseTimeInvalid() {
        assertThatThrownBy(() -> timeFilterAgent.parseTime("abc"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void filterAfterTime() {
        List<FlightInfoResponse> flights = List.of(
                createFlight("202606101000"),
                createFlight("202606101400"),
                createFlight("202606101600")
        );

        List<FlightInfoResponse> result =
                timeFilterAgent.filterAfterTime(flights, LocalTime.of(14, 0));

        assertThat(result).hasSize(2);
    }

    @Test
    void filterBeforeTime() {
        List<FlightInfoResponse> flights = List.of(
                createFlight("202606101000"),
                createFlight("202606101400"),
                createFlight("202606101600")
        );

        List<FlightInfoResponse> result =
                timeFilterAgent.filterBeforeTime(flights, LocalTime.of(14, 0));

        assertThat(result).hasSize(2);
    }

    @Test
    void filterAfterTimeEmpty() {
        assertThat(timeFilterAgent.filterAfterTime(List.of(), LocalTime.of(14, 0))).isEmpty();
        assertThat(timeFilterAgent.filterAfterTime(null, LocalTime.of(14, 0))).isEmpty();
    }

    @Test
    void parseDepartureTime() {
        assertThat(timeFilterAgent.parseDepartureTime("202606101400"))
                .isEqualTo(LocalTime.of(14, 0));
    }

    @Test
    void parseDepartureTimeNull() {
        assertThatThrownBy(() -> timeFilterAgent.parseDepartureTime(null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}