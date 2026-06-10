package com.nhnacademy.aiflyschedule.agent;

import com.nhnacademy.aiflyschedule.common.properties.ApiProperties;
import com.nhnacademy.aiflyschedule.dto.AirportResponse;
import com.nhnacademy.aiflyschedule.dto.ApiResponseWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class AirportCodeAgent {

    private final RestClient restClient;
    private final ApiProperties apiProperties;

    public String getAirportCode(String airportName) {
        if (Objects.isNull(airportName) || airportName.isBlank()) {
            throw new IllegalArgumentException("airportName cannot be null or blank");
        }
        String normalized = normalize(airportName);

        if (isAirportCode(normalized)) {
            return normalized;
        }

        List<AirportResponse> airports = fetchAirportList();

        return airports.stream()
                .filter(airportResponse ->  airportResponse.getAirportNm().equals(normalized))
                .map(AirportResponse::getAirportId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("unexpected airports: %s".formatted(airportName)));
    }

    private List<AirportResponse> fetchAirportList() {
        try {
            ApiResponseWrapper<AirportResponse> response = restClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/GetArprtList")
                            .queryParam("serviceKey", apiProperties.getServiceKey())
                            .queryParam("_type", "json")
                            .build(true)
                    )
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            if (Objects.nonNull(response) && "00".equals(response.getResponse().getHeader().getResultCode())) {
                return response.getResponse().getBody().getItems().getItem();
            }
            return Collections.emptyList();
        } catch (Exception e) {
            log.error("공항 목록 조회 실패", e);
            return Collections.emptyList();
        }
    }

    private String normalize(String name) {
        return name.replaceAll("\\s+", "")
                .replace("공항", "")
                .replaceAll("\\(.*\\)", "");
    }

    private boolean isAirportCode(String value) {
        return value.matches("NAARK[A-Z]{2}");
    }

    public boolean isValidAirport(String airportName) {
        if (Objects.isNull(airportName) || airportName.isBlank()) {
            return false;
        }
        try {
            getAirportCode(airportName);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
