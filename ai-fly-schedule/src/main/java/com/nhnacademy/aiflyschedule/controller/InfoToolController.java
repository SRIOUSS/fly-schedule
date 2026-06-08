package com.nhnacademy.aiflyschedule.controller;

import com.nhnacademy.aiflyschedule.common.tool.AirlineInfoTool;
import com.nhnacademy.aiflyschedule.common.tool.AirportInfoTool;
import com.nhnacademy.aiflyschedule.dto.AirlineResponse;
import com.nhnacademy.aiflyschedule.dto.AirportResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/info")
public class InfoToolController {

    private final AirportInfoTool airportTool;
    private final AirlineInfoTool airlineTool;

    @GetMapping("/airports")
    public List<AirportResponse> getAirports() {
        return airportTool.getAirportList();
    }

    @GetMapping("/airlines")
    public List<AirlineResponse> getAirlines() {
        return airlineTool.getAirlineList();
    }

    @GetMapping("/airport-code")
    public String getAirportCode(@RequestParam String name) {
        return airportTool.getAirportCode(name);
    }

    @GetMapping("/airline-id")
    public String getAirlineId(@RequestParam String name) {
        return airlineTool.getAirlineId(name);
    }
}
