package com.nhnacademy.aiflyschedule.orchestration;

import com.nhnacademy.aiflyschedule.agent.FlightSearchAgent;
import com.nhnacademy.aiflyschedule.agent.PriceFilterAgent;
import com.nhnacademy.aiflyschedule.agent.TimeFilterAgent;
import com.nhnacademy.aiflyschedule.dto.FlightInfoResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class MultiAgentOrchestrator {

    private final FlightSearchAgent flightSearchAgent;

    public Map<String, List<FlightInfoResponse>> coordinateBasicSearch(String departure, String arrival, String date) {
        return  flightSearchAgent.searchAndGroupByAirline(departure, arrival, date);
    }

    public Map<String, List<FlightInfoResponse>> coordinateTimeFilterSearch(String departure, String arrival, String date, String afterTime) {
        return flightSearchAgent.searchWithTimeFilter(departure, arrival, date, afterTime);
    }

    public Map<String, List<FlightInfoResponse>> coordinatePriceFilterSearch(String departure, String arrival, String date, Integer minPrice, Integer maxPrice) {
        return flightSearchAgent.searchWithPriceFilter(departure, arrival, date, minPrice, maxPrice);
    }

}
