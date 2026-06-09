package com.nhnacademy.aiflyschedule.service;

import com.nhnacademy.aiflyschedule.dto.FlightInfoResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
public class FlightGroupingService {

    // 항공사별
    public Map<String, List<FlightInfoResponse>> groupByAirline(List<FlightInfoResponse> flights) {
        return flights.stream().collect(Collectors.groupingBy(FlightInfoResponse::getAirlineName));
    }

    // 출발 시간
    public Map<String, List<FlightInfoResponse>> groupByTimeSlot(List<FlightInfoResponse> flights) {
        return flights.stream().collect(Collectors.groupingBy(f -> toTimeSlot(f.getDepartureTime())));
    }

    public Map<String, List<FlightInfoResponse>> groupByAirlineFilterByTime(List<FlightInfoResponse> flights, String afterTime) {
        String timeFilter = afterTime.replace(":", "");
        return flights.stream()
                .filter(f -> f.getDepartureTime().substring(8).compareTo(timeFilter) >= 0)
                .collect(Collectors.groupingBy(FlightInfoResponse::getAirlineName));
    }

    public Map<String, List<FlightInfoResponse>> groupByAirlineFilterByPrice(List<FlightInfoResponse> flights, Integer minPrice, Integer maxPrice) {
        return flights.stream()
                .filter(f -> f.getEconomyCharge() > 0)
                .filter(f ->
                        (Objects.isNull(minPrice) || f.getEconomyCharge() >= minPrice)
                        && (Objects.isNull(maxPrice) || f.getEconomyCharge() <= maxPrice)
                )
                .collect(Collectors.groupingBy(FlightInfoResponse::getAirlineName));
    }

    private String toTimeSlot(String departureTime) {
        int hour = Integer.parseInt(departureTime.substring(8, 10));
        if (hour < 12) {
            return "오전 (00:00~11:59)";
        } else if (hour < 18) {
            return "오후 (12:00~17:59)";
        } else {
            return "저녁 (18:00~23:59)";
        }
    }
}
