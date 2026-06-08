package com.nhnacademy.aiflyschedule.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApiResponseWrapper<T> {

    @JsonProperty("response")
    private ApiResponse<T> response;

    @Data
    public static class ApiResponse<T> {
        @JsonProperty("header")
        private ResponseHeader header;

        @JsonProperty("body")
        private ResponseBody<T> body;
    }

    @Data
    public static class ResponseHeader {
        @JsonProperty("resultCode")
        private String resultCode;

        @JsonProperty("resultMsg")
        private String resultMessage;
    }

    @Data
    public static class ResponseBody<T> {
        @JsonProperty("items")
        private Items<T> items;

        @JsonProperty("numOfRows")
        private Integer numOfRows;

        @JsonProperty("pageNo")
        private Integer pageNo;

        @JsonProperty("totalCount")
        private Integer totalCount;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Items<T> {

        @JsonProperty("item")
        private List<T> item;
    }
}
