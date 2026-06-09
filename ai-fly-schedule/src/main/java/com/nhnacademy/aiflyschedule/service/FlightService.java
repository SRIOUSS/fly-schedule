package com.nhnacademy.aiflyschedule.service;

import com.nhnacademy.aiflyschedule.common.util.DateUtil;
import com.nhnacademy.aiflyschedule.dto.FlightInfoResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlightService {

    private final ApiClientService apiClientService;
    private final AirportCodeService airportCodeService;
    private final FlightGroupingService flightGroupingService;

    public List<FlightInfoResponse> getFlights(String departure, String arrival, String date) {
        String depAirportId = airportCodeService.getAirportCode(departure);
        String arrAirportId = airportCodeService.getAirportCode(arrival);
        String parsedDate = DateUtil.parseDate(date);
        log.info("항공편 조회: {} ({}) -> {} ({}) / {}", departure, depAirportId, arrival, arrAirportId, parsedDate);

        return apiClientService.getFlightSchedule(depAirportId, arrAirportId, parsedDate);
    }

    public Map<String ,List<FlightInfoResponse>> searchByAirline(String departure,
                                                                 String arrival,
                                                                 String date
    ) {
        return flightGroupingService.groupByAirline(getFlights(departure, arrival, date));
    }

    public Map<String, List<FlightInfoResponse>> searchByTimeSlot(String departure,
                                                                  String arrival,
                                                                  String date
    ) {
        return flightGroupingService.groupByTimeSlot(getFlights(departure, arrival, date));
    }

    public Map<String, List<FlightInfoResponse>> filterByTime(String departure,
                                                              String arrival,
                                                              String date,
                                                              String afterTime
    ) {
        return flightGroupingService.groupByAirlineFilterByTime(getFlights(departure, arrival, date), afterTime);
    }

    public Map<String, List<FlightInfoResponse>> filterByPrice(String departure,
                                                               String arrival,
                                                               String date,
                                                               Integer minPrice,
                                                               Integer maxPrice
    ) {
        return flightGroupingService.groupByAirlineFilterByPrice(getFlights(departure, arrival, date), minPrice, maxPrice);

    }
}
