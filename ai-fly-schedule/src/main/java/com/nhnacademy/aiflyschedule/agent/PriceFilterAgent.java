package com.nhnacademy.aiflyschedule.agent;

import com.nhnacademy.aiflyschedule.dto.FlightInfoResponse;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Component
public class PriceFilterAgent {

    public List<FlightInfoResponse> filterByPriceRange(List<FlightInfoResponse> flights,
                                                       Integer minPrice,
                                                       Integer maxPrice
    ) {
        if (Objects.isNull(flights) || flights.isEmpty()) {
            return List.of();
        }
        return flights.stream()
                .filter(flight -> {
                    Integer price = flight.getEconomyCharge();
                    if (Objects.isNull(price) || price == 0) {
                        return false;
                    }
                    if (Objects.nonNull(minPrice) && price < minPrice) {
                        return false;
                    }
                    return Objects.isNull(maxPrice) || price <= maxPrice;
                }).toList();
    }

    public FlightInfoResponse findCheapest(List<FlightInfoResponse> flights) {
        return flights.stream()
                .filter(flightInfoResponse ->
                        flightInfoResponse.getEconomyCharge() != null
                                && flightInfoResponse.getEconomyCharge() > 0
                )
                .min(Comparator.comparing(FlightInfoResponse::getEconomyCharge))
                .orElse(null);
    }

    public FlightInfoResponse findMostExpensive(List<FlightInfoResponse> flights) {
        return flights.stream()
                .filter(flightInfoResponse ->
                        flightInfoResponse.getEconomyCharge() != null
                                && flightInfoResponse.getEconomyCharge() > 0
                )
                .max(Comparator.comparing(FlightInfoResponse::getEconomyCharge))
                .orElse(null);
    }

    public double calculateAveragePrice(List<FlightInfoResponse> flights) {
        return flights.stream()
                .filter(flightInfoResponse ->
                        flightInfoResponse.getEconomyCharge() != null
                            && flightInfoResponse.getEconomyCharge() > 0
                )
                .mapToInt(FlightInfoResponse::getEconomyCharge)
                .average()
                .orElse(0.0);
    }
}
