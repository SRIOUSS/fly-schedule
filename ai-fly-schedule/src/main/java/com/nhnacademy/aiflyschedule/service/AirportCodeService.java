package com.nhnacademy.aiflyschedule.service;

import com.nhnacademy.aiflyschedule.dto.AirportResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AirportCodeService {

    private final ApiClientService apiClientService;

    @Cacheable(value = "airportCodes", key = "#airportName", unless = "#result.empty")
    public String getAirportCode(String airportName) {
        log.info("공항 코드 API 조회: {}", airportName);
        String normalized = normalize(airportName);
        return apiClientService.getAirportList()
                .stream()
                .filter(a -> a.getAirportNm().equals(normalized))
                .map(AirportResponse::getAirportId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 공항: %s".formatted(airportName)));
    }

    private String normalize(String name) {
        return name.replaceAll("\\s+", "")
                .replace("공항", "")
                .replaceAll("\\(.*\\)", "");
    }

}
