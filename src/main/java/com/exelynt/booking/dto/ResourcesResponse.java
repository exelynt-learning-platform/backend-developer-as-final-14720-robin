package com.exelynt.booking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResourcesResponse {

    private Long id;

    private String name;

    private String description;

    private String type;

    private String location;

    private BigDecimal pricePerHour;

    private boolean available;
}