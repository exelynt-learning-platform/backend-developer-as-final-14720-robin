//package com.exelynt.booking.dto;
//
//import lombok.*;
//
//import java.time.LocalDateTime;
//
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//@Builder
//public class ResourceResponse {
//
//    private Long id;
//    private String name;
//    private String description;
//    private String type;
//    private boolean available;
//    private LocalDateTime createdAt;
//    private LocalDateTime updatedAt;
//}



package com.exelynt.booking.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResourceResponse {

    private Long id;
    private String name;
    private String description;
    private String type;
    private String location;
//    private Double pricePerHour;
private BigDecimal pricePerHour;
    private boolean available;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}