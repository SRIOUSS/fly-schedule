package com.nhnacademy.aiflyschedule.agent;

import com.nhnacademy.aiflyschedule.dto.FlightInfoResponse;
import com.nhnacademy.aiflyschedule.service.ApiClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class FlightSearchAgent {

    private final ApiClientService apiClientService;
    private final DateParserAgent dateParserAgent;
    private final AirportCodeAgent airportCodeAgent;
    private final GroupingAgent groupingAgent;
    private final TimeFilterAgent timeFilterAgent;
    private final PriceFilterAgent priceFilterAgent;


    public Map<String, List<FlightInfoResponse>> searchAndGroupByAirline(String departure,
                                                                         String arrival,
                                                                         String date
    ) {
        return groupingAgent.groupByAirline( // 항공사별 Grouping
                apiClientService.getFlightSchedule( // API 호출
                        airportCodeAgent.getAirportCode(departure), // 공항 코드
                        airportCodeAgent.getAirportCode(arrival), // 공항 코드
                        dateParserAgent.parseDate(date)) // 날짜 파싱
        );
    }

    public Map<String, List<FlightInfoResponse>> searchWithTimeFilter(String departure,
                                                                      String arrival,
                                                                      String date,
                                                                      String afterTime
    ) {
        return searchAndGroupByAirline(departure, arrival, date)
                .entrySet()
                .stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> timeFilterAgent.filterAfterTime(entry.getValue(), timeFilterAgent.parseTime(afterTime)))
                );
    }

    public Map<String, List<FlightInfoResponse>> searchWithPriceFilter(String departure,
                                                                       String arrival,
                                                                       String date,
                                                                       Integer minPrice,
                                                                       Integer maxPrice
    ) {
        return searchAndGroupByAirline(departure, arrival, date)
                .entrySet()
                .stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> priceFilterAgent.filterByPriceRange(entry.getValue(), minPrice, maxPrice))
                );
    }
}
