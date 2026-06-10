package com.nhnacademy.aiflyschedule.common.monitor;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PerformanceMonitorTest {

    private final PerformanceMonitor performanceMonitor = new PerformanceMonitor();

    @Test
    void recordToolCall() {
        performanceMonitor.recordToolCall("searchFlightsByAirline", 100L);

        assertThat(performanceMonitor.getCallCount("searchFlightsByAirline")).isEqualTo(1);
        assertThat(performanceMonitor.getTotalDuration("searchFlightsByAirline")).isEqualTo(100L);
        assertThat(performanceMonitor.getMinDuration("searchFlightsByAirline")).isEqualTo(100L);
        assertThat(performanceMonitor.getMaxDuration("searchFlightsByAirline")).isEqualTo(100L);
    }

    @Test
    void recordToolCallMultiple() {
        performanceMonitor.recordToolCall("searchFlightsByAirline", 100L);
        performanceMonitor.recordToolCall("searchFlightsByAirline", 200L);
        performanceMonitor.recordToolCall("searchFlightsByAirline", 300L);

        assertThat(performanceMonitor.getCallCount("searchFlightsByAirline")).isEqualTo(3);
        assertThat(performanceMonitor.getTotalDuration("searchFlightsByAirline")).isEqualTo(600L);
        assertThat(performanceMonitor.getMinDuration("searchFlightsByAirline")).isEqualTo(100L);
        assertThat(performanceMonitor.getMaxDuration("searchFlightsByAirline")).isEqualTo(300L);
    }

    @Test
    void recordDifferentTools() {
        performanceMonitor.recordToolCall("searchFlightsByAirline", 100L);
        performanceMonitor.recordToolCall("filterByTime", 200L);

        assertThat(performanceMonitor.getCallCount("searchFlightsByAirline")).isEqualTo(1);
        assertThat(performanceMonitor.getCallCount("filterByTime")).isEqualTo(1);
        assertThat(performanceMonitor.getTotalDuration("searchFlightsByAirline")).isEqualTo(100L);
        assertThat(performanceMonitor.getTotalDuration("filterByTime")).isEqualTo(200L);
    }
}