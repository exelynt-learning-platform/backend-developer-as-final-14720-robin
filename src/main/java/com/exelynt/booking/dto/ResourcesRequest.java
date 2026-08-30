package com.exelynt.booking.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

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
public class ResourcesRequest {

    @NotBlank(message = "Resource name is required")
    @Size(
            max = 100,
            message = "Resource name must not exceed 100 characters"
    )
    private String name;


    @Size(
            max = 500,
            message = "Description must not exceed 500 characters"
    )
    private String description;


    @NotBlank(message = "Resource type is required")
    @Size(
            max = 50,
            message = "Resource type must not exceed 50 characters"
    )
    private String type;


    @NotBlank(message = "Location is required")
    @Size(
            max = 150,
            message = "Location must not exceed 150 characters"
    )
    private String location;


    @NotNull(message = "Price per hour is required")
    @DecimalMin(
            value = "0.01",
            message = "Price per hour must be greater than 0"
    )
    private BigDecimal pricePerHour;


    private Boolean available;
}