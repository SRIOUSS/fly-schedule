package com.nhnacademy.aiflyschedule.common.tool;

import com.nhnacademy.aiflyschedule.dto.AirportResponse;
import com.nhnacademy.aiflyschedule.service.AirportCodeService;
import com.nhnacademy.aiflyschedule.service.ApiClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class AirportInfoTool {

    private final AirportCodeService airportCodeService;
    private final ApiClientService apiClientService;

    @Tool(description = """
           ## 전체 공학 목록 조회
           
           국내 모든 공항의 코드와 이름을 반환합니다.
           
           ### 언제 사용하는가
           - 사용자가 공항 목록을 물어볼 때
           - 어느 공항이 있는 물어볼 때
           """)
    public List<AirportResponse> getAirportList() {
        log.info("Tool 호출: getAirportList()");
        return apiClientService.getAirportList();
    }

    @Tool(description = """
           ## 공항 코드 조회
           
           공항 이름으로 공항 코드를 조회함
           
           ### 언제 사용하는가
           - 공항 이름으로 코드가 필요할 때
           
           ### 파라미터
           - `airportName`: 공항 이름 (예: 광주, 김포, 제주)
           """)
    public String getAirportCode(@ToolParam(description = "공항 이름 (예: 광주, 김포, 제주") String airportName) {
        log.info("Tool 호출: getAirportCode()");
        return airportCodeService.getAirportCode(airportName);
    }

}
