package com.hostel.hostel.management.service.dto;


import java.time.LocalTime;
import java.time.LocalDate;

public record VisitorResponseDTO(
        Long visitorId,
        String name,
        LocalTime timeIn,
        LocalTime timeOut,
        LocalDate visitDate
) {}
