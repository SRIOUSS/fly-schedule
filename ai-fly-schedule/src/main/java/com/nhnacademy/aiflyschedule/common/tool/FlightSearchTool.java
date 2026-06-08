package com.nhnacademy.aiflyschedule.common.tool;

import com.nhnacademy.aiflyschedule.common.util.DateUtil;
import com.nhnacademy.aiflyschedule.dto.FlightInfoResponse;
import com.nhnacademy.aiflyschedule.service.AirportCodeService;
import com.nhnacademy.aiflyschedule.service.ApiClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class FlightSearchTool {

    private final ApiClientService apiClientService;
    private final AirportCodeService airportCodeService;

    private List<FlightInfoResponse> getFlights(String departure, String arrival, String date) {
        String depAirportId = airportCodeService.getAirportCode(departure);
        String arrAirportId = airportCodeService.getAirportCode(arrival);
        String parsedDate = DateUtil.parseDate(date);
        log.info("항공편 조회: {} ({}) -> {} ({}) / {}",
                departure, depAirportId, arrival, arrAirportId, parsedDate);

        return apiClientService.getFlightSchedule(depAirportId, arrAirportId, parsedDate);
    }

    @Tool(description = """
            ## 항공편을 검색
            
            항공편을 검색하여 항공사별로 그룹핑하여 반환합니다.
            
            ### 언제 사용하는가
            - 사용자가 특정 노선의 항공편을 물어볼 때
            - 특정 날짜의 항공편 스케줄을 조회할 때
            
            ### 파라미터
            - `departure`: 출발 공항 이름 **한글** (예: 광주, 김포, 제주)
            - `arrival`: 도착 공항 이름 **한글** (예: 제주, 김포, 부산)
            - `date`: **내일**, **모레** 또는 **YYYY-MM-DD** 형식 (예: 2026-06-08)
            
            ### 반환 데이터 형식
            - `flightId`: 항공편명 (예: OZ8141)
            - `airlineName`: 항공사명 (예: 아시아나항공)
            - `departureTime`: 출발시간 YYYYMMDDHHMI (예: 202606081000 → 10시 00분)
            - `arrivalTime`: 도착시간 YYYYMMDDHHMI (예: 202606081050 → 10시 50분)
            - `economyCharge`: 일반석 요금 (단위: 원, 0이면 요금 정보 없음)
            - `departureAirport`: 출발 공항명
            - `arrivalAirport`: 도착 공항명
            
            ### 응답 시 주의사항
            - `departureTime` 형식: YYYYMMDDHHMI → 뒤 4자리가 시간 (예: 1000 → 10:00)
            - `arrivalTime` 형식: 동일
            - `economyCharge` 가 **0이면 "무료"가 아니라 "요금 정보 없음"으로 표시**
            - 출발/도착 시간을 **반드시 함께 표시**
            """)
    public Map<String, List<FlightInfoResponse>> searchFlightsByAirline(@ToolParam(description = "출발 공항 이름 한글 (예: 광주, 김포, 제주)") String departure,
                                                                        @ToolParam(description = "도착 공항 이름 한글 (예: 제주, 김포, 부산") String arrival,
                                                                        @ToolParam(description = "날짜 - 내일, 모레 또는 YYYY-MM-DD (예: 2026-06-08)") String date
    ) {
        return getFlights(departure, arrival, date).stream()
                .collect(Collectors.groupingBy(FlightInfoResponse::getAirlineName));
    }

    @Tool(description = """
            ## 시간 이후 항공편 겸색
            
            특정 시간 이후 출발하는 항공편을 항공사별로 그룹하여 반환합니다.
            
            ### 언제 사용하는가?
            - 사용자가 특정 시간 이후 항공편을 물어볼 때 (예: 오후 2시 이후)
            
            ### 파라미터
            - `departure`: 출발 공항 이름 **한글** (예: 광주, 김포, 제주)
            - `arrival`: 도착 공항 이름 **한글** (예: 제주, 김포, 부산)
            - `date`: **내일**, **모레** 또는 **YYYY-MM-DD** 형식
            - `afterTime`: 이 시간 이후 4자리 숫자 (예: 1400 -> 14시 이후, 0900 -> 9시 이후)
            
            ### 응답 시 주의사항
            - `economyCharge` 가 **0이면 "무료"가 아니라 "요금 정보 없음"으로 표시**
            - 출발/도착 시간 **반드시 함께 표시**
            - `departureTime` 뒤 4자리가 시간 (예: 1400 -> 14:00)
            """)
    public Map<String, List<FlightInfoResponse>> filterByTime(@ToolParam(description = "출발 공항 이름 한글 (예: 광주, 김포, 제주)") String departure,
                                                              @ToolParam(description = "도착 공항 이름 한글 (예: 제주, 김포, 부산") String arrival,
                                                              @ToolParam(description = "날짜 - 내일, 모레 또는 YYYY-MM-DD (예: 2026-06-08)") String date,
                                                              @ToolParam(description = "이 시간 이후 - 24시간 형식 4자리 숫자 (오전 9시 → 0900, 오후 2시 → 1400, 저녁 6시 → 1800)") String afterTime
    ) {
        String timeFilter = afterTime.replace(":", "");
        return getFlights(departure, arrival, date).stream()
                .filter(f -> f.getDepartureTime().substring(8).compareTo(timeFilter) >= 0)
                .collect(Collectors.groupingBy(FlightInfoResponse::getAirlineName));
    }

    @Tool(description = """
            ## 가격 범위로 항공편 검색
            
            특정 가격 범위의 항공편을 항공사별로 그룹핑하여 반환합니다.
            
            ### 언제 사용하는가
            - 사용자가 특정 가격 범위의 항공편을 물어볼 때 (예: 5만원 이하)
            
            ### 파라미터
            - `departure`: 출발 공항 이름 **한글** (예: 광주, 김포, 제주)
            - `arrival`: 도착 공항 이름 **한글** (예: 제주, 김포, 부산)
            - `date`: **내일**, **모레** 또는 **YYYY-MM-DD** 형식
            - `minPrice`: 최소 가격 (원, 없으면 null)
            - `maxPrice`: 최대 가격 (원, 없으면 null)
            
            ### 응답 시 주의사항
            - `economyCharge` 가 **0이면 "무료"가 아니라 "요금 정보 없음"으로 표시**
            - `economyCharge` 0인 항공편은 가격 필터에서 **제외**
            - 출발/도착 시간을 **반드시 함께 표시**
            """)
    public Map<String, List<FlightInfoResponse>> filterByPrice(@ToolParam(description = "출발 공항 이름 한글 (예: 광주, 김포, 제주)") String departure,
                                                               @ToolParam(description = "도착 공항 이름 한글 (예: 제주, 김포, 부산)") String arrival,
                                                               @ToolParam(description = "날짜 - 내일, 모레 또는 YYYY-MM-DD") String date,
                                                               @ToolParam(description = "최소 가격 (원)") Integer minPrice,
                                                               @ToolParam(description = "최대 가격 (원)") Integer maxPrice
    ) {
        return getFlights(departure, arrival, date).stream()
                .filter(f -> f.getEconomyCharge() > 0)
                .filter(f -> (Objects.isNull(minPrice) || f.getEconomyCharge() >= minPrice)
                        && (Objects.isNull(maxPrice) || f.getEconomyCharge() <= maxPrice))
                .collect(Collectors.groupingBy(FlightInfoResponse::getAirlineName));
    }
}
