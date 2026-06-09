package com.nhnacademy.aiflyschedule.service;

import com.nhnacademy.aiflyschedule.common.properties.ApiProperties;
import com.nhnacademy.aiflyschedule.dto.AirlineResponse;
import com.nhnacademy.aiflyschedule.dto.AirportResponse;
import com.nhnacademy.aiflyschedule.dto.ApiResponseWrapper;
import com.nhnacademy.aiflyschedule.dto.FlightInfoResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
public class ApiClientService {

    private final ApiProperties apiProperties;
    private final RestClient restClient;

    public ApiClientService(ApiProperties apiProperties,
                            RestClient restClient) {
        this.apiProperties = apiProperties;
        this.restClient = restClient;
    }

    @Cacheable(value = "flights", key = "#depAirportId + '-' + #arrAirportId + '-' + #data", unless = "#result.empty")
    public List<FlightInfoResponse> getFlightSchedule(String depAirportId,
                                                      String arrAirportId,
                                                      String data) {
        log.info("API 호출");
        try {
            ApiResponseWrapper<FlightInfoResponse> response = restClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/GetFlightOpratInfoList")
                            .queryParam("serviceKey", apiProperties.getServiceKey())
                            .queryParam("depAirportId", depAirportId)
                            .queryParam("arrAirportId", arrAirportId)
                            .queryParam("depPlandTime", data)
                            .queryParam("_type", "json")
                            .build(true)
                    )
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });

            if (Objects.nonNull(response) && Objects.nonNull(response.getResponse())) {
                String resultCode = response.getResponse().getHeader().getResultCode();

                if ("00".equals(resultCode)) {
                    List<FlightInfoResponse> items = response.getResponse().getBody().getItems().getItem();
                    log.info("항공편 {}건 조회 완료", items.size());
                    return items;
                } else {
                    log.error("API 에러: {} - {}", resultCode, response.getResponse().getHeader().getResultMessage());
                }
            }
            return Collections.emptyList();
        } catch (Exception e) {
            log.error("API 호출 실패", e);
            return Collections.emptyList();
        }
    }

    @Cacheable(value = "airportList", key = "#root.methodName", unless = "#result.empty")
    public List<AirportResponse> getAirportList() {
        try {
            ApiResponseWrapper<AirportResponse> response = restClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/GetArprtList")
                            .queryParam("serviceKey", apiProperties.getServiceKey())
                            .queryParam("_type", "json")
                            .build(true)
                    )
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });

            if (response != null && "00".equals(response.getResponse().getHeader().getResultCode())) {
                List<AirportResponse> airports = response.getResponse().getBody().getItems().getItem();
                log.info("공항 {}건 조회 완료", airports.size());
                return airports;
            }

            log.error("공항 목록 API 에러: {} - {}",
                    Objects.requireNonNull(response).getResponse().getHeader().getResultCode(),
                    response.getResponse().getHeader().getResultMessage()
            );
            return Collections.emptyList();
        } catch (Exception e) {
            log.error("공항 목록 API 호출 실패", e);
            return Collections.emptyList();
        }
    }

    @Cacheable(value = "airlineCodes", key = "#root.methodName",unless = "#result.empty")
    public List<AirlineResponse> getAirlineList() {
        try {
            ApiResponseWrapper<AirlineResponse> response = restClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/GetAirmanList")
                            .queryParam("serviceKey", apiProperties.getServiceKey())
                            .queryParam("_type", "json")
                            .build(true)
                    )
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            if (Objects.nonNull(response) && Objects.nonNull(response.getResponse())) {
                String resultCode = response.getResponse().getHeader().getResultCode();
                if ("00".equals(resultCode)) {
                    List<AirlineResponse> airlines = response.getResponse().getBody().getItems().getItem();
                    log.info("항공사 {}", airlines.size());
                    return airlines;
                } else {
                    log.error("항공사 목록 API 에러: {} - {}",
                            resultCode,
                            response.getResponse().getHeader().getResultMessage()
                    );
                }
            }
            return Collections.emptyList();
        } catch (Exception e) {
            log.error("항공사 목록 조회 실패", e);
            return Collections.emptyList();
        }
    }
}
