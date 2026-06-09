package com.nhnacademy.aiflyschedule.common.tool;

import com.nhnacademy.aiflyschedule.dto.FlightInfoResponse;
import com.nhnacademy.aiflyschedule.service.FlightService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class FlightSearchTool {

    private final FlightService flightService;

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
        return flightService.searchByAirline(departure, arrival, date);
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
        return flightService.filterByTime(departure, arrival, date, afterTime);
    }

    @Tool(description = """
            ## 시간대별 항공사 검색
            
            항공편을 오전/오후/저녁 시간대별로 그룹핑하여 반환합니다.
            
            ### 언제 사용하는가
            - 사용자가 오전/오후/저녁 시간대별로 항공편을 보고 싶을 때
            - "오전 항공편 알려줘", "저녁 비행기 있어?" 등
            
            ### 시간대 구분
            - 오전: 00:00 ~ 11:59
            - 오후: 12:00 ~ 17:59
            - 저녁: 18:00 ~ 23:59
            
            ### 파라미터
            - `departure`: 출발 공항 이름 **한글** (예: 광주, 김포, 제주)
            - `arrival`: 도착 공항 이름 **한글** (예: 제주, 김포, 부산)
            - `date`: **내일**, **모레** 또는 **YYYY-MM-DD** 형식
            
            ### 응답 시 주의사항
            - `economyCharge` 가 **0이면 "무료"가 아니라 "요금 정보 없음"으로 표시**
            - 출발/도착 시간을 **반드시 함께 표시**
            """)
    public Map<String, List<FlightInfoResponse>> searchByTimeSlot(@ToolParam(description = "출발 공항 이름 한글 (예: 광주, 김포, 제주)") String departure,
                                                                  @ToolParam(description = "도착 공항 이름 한글 (예: 제주, 김포, 부산") String arrival,
                                                                  @ToolParam(description = "날짜 - 내일, 모레 또는 YYYY-MM-DD (예: 2026-06-08)") String date
    ) {
        return flightService.searchByTimeSlot(departure, arrival, date);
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
        return flightService.filterByPrice(departure, arrival, date, minPrice, maxPrice);
    }
}
