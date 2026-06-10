package com.nhnacademy.aiflyschedule.agent;

import com.nhnacademy.aiflyschedule.dto.FlightInfoResponse;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class GroupingAgent {

    public Map<String, List<FlightInfoResponse>> groupByAirline(List<FlightInfoResponse> flights) {
        return flights.stream().collect(Collectors.groupingBy(FlightInfoResponse::getAirlineName));
    }

    public Map<String, List<FlightInfoResponse>> groupByTimeSlot(List<FlightInfoResponse> flights) {
       return flights.stream().collect(Collectors.groupingBy(flight -> toTimeSlot(flight.getDepartureTime())));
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
