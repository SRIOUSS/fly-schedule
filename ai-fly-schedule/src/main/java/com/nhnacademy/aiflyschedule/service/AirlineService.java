package com.nhnacademy.aiflyschedule.service;

import com.nhnacademy.aiflyschedule.dto.AirlineResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AirlineService {

    private final ApiClientService apiClientService;

    public List<AirlineResponse> getAirlineList() {
        return apiClientService.getAirlineList();
    }

    public String getAirlineId(String airlineName) {
        return apiClientService.getAirlineList()
                .stream()
                .filter(airlineResponse -> airlineResponse.getAirlineName().equals(airlineName))
                .map(AirlineResponse::getAirlineId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("unexist airline: %s".formatted(airlineName)));
    }
}
