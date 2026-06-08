package com.nhnacademy.aiflyschedule.common.tool;

import com.nhnacademy.aiflyschedule.dto.AirlineResponse;
import com.nhnacademy.aiflyschedule.service.ApiClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class AirlineInfoTool {

    private final ApiClientService apiClientService;

    @Tool(description = """
            ## 전체 항공사 조회
            
            국내 모든 항공가의 코드와 이름을 반환합니다.
            
            ### 언제 사용하는가
            - 사용자가 항공가 목록을 물어볼 때
            - 어떤 항공사가 있는지 물어볼 때
            """)
    public List<AirlineResponse> getAirlineList() {
        log.info("Tool 호출: getAirlineList()");
        return apiClientService.getAirlineList();
    }

    @Tool(description = """
            ## 항공사 ID 조회
            
            항공사 이름으로 항공사 ID를 조회힙니다.
            
            ### 언제 사용하는가
            - 항공사 이름으로 ID가 필요할 떄
            
            ### 파라미터
            - `airlineName`: 항공사 이름 (예: 아시아나항공, 대한항공, 제주항공)
            """)
    public String getAirlineId(@ToolParam(description = "항공사 이름 (예: 아시아나항공, 대한항공, 제주항공") String airlineName) {
        log.info("Tool 호출: getAirlineId({})", airlineName);
        return apiClientService.getAirlineList()
                .stream()
                .filter(a -> a.getAirlineName().equals(airlineName))
                .map(AirlineResponse::getAirlineId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 항공사: %s".formatted(airlineName)));
    }
}
