package com.nhnacademy.aiflyschedule.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class AirportResponse {

    @JsonProperty("airportId")
    private String airportId;

    @JsonProperty("airportNm")
    private String airportNm;
}
