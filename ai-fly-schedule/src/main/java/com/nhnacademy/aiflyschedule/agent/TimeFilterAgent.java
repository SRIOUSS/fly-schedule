package com.nhnacademy.aiflyschedule.agent;

import com.nhnacademy.aiflyschedule.dto.FlightInfoResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

@Slf4j
@Component
public class TimeFilterAgent {
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HHmm");

    public LocalTime parseTime(String timeInput) {
        if (Objects.isNull(timeInput) || timeInput.isBlank()) {
            throw new IllegalArgumentException("timeInput cannot be null or blank");
        }

        String normalized = timeInput.trim().toLowerCase();

        if (normalized.contains("오후")) {
            String numberOnly = normalized.replaceAll("\\D", "");
            int hour = Integer.parseInt(numberOnly);
            if (hour < 12) {
                hour += 12;
            }
            if (hour >= 24) {
                hour = 12;
            }
            return LocalTime.of(hour, 0);
        }
        if (normalized.contains("오전")) {
            String numbersOnly = normalized.replaceAll("\\D", "");
            if (!numbersOnly.isEmpty()) {
                int hour = Integer.parseInt(numbersOnly);
                if (hour == 12) {
                    hour = 0;
                }
                return LocalTime.of(hour, 0);
            }
        }
        return parse24HourTime(normalized);
    }

    public List<FlightInfoResponse> filterAfterTime(List<FlightInfoResponse> flights, LocalTime afterTime) {
        return filterByTime(flights, depTime -> !depTime.isBefore(afterTime));
    }

    public List<FlightInfoResponse> filterBeforeTime(List<FlightInfoResponse> flights, LocalTime beforeTime) {
        return filterByTime(flights, depTime -> !depTime.isAfter(beforeTime));
    }

    private List<FlightInfoResponse> filterByTime(List<FlightInfoResponse> flights, Predicate<LocalTime> condition) {  // 조건을 파라미터로 받기위해서
        if (flights == null || flights.isEmpty()) {
            return List.of();
        }
        return flights.stream()
                .filter(flight -> {
                    try {
                        return condition.test(parseDepartureTime(flight.getDepartureTime()));
                    } catch (Exception e) {
                        log.warn("시간 파싱 실패: {}", flight.getDepartureTime());
                        return false;
                    }
                }).toList();

    }

    public LocalTime parseDepartureTime(String departureTime) {
        if (Objects.isNull(departureTime) || departureTime.isBlank()) {
            throw new IllegalArgumentException("잘못된 출발 시간 형식");
        }
        String timePart = departureTime.substring(8, 12);
        return LocalTime.parse(timePart, TIME_FORMATTER);
    }

    private LocalTime parse24HourTime(String normalized) {
        try {
            String cleaned = normalized.replace(":", "");
            return LocalTime.parse(cleaned, TIME_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("시간 형식이 올바르지 않음: %s".formatted(normalized));
        }
    }
}
