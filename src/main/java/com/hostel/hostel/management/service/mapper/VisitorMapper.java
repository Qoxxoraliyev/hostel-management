package com.hostel.hostel.management.service.mapper;

import java.sql.Time;

import com.hostel.hostel.management.entity.Visitor;
import com.hostel.hostel.management.service.dto.VisitorCreateDTO;
import com.hostel.hostel.management.service.dto.VisitorResponseDTO;

public class VisitorMapper {

    public static Visitor toEntity(VisitorCreateDTO dto){
        Visitor v=new Visitor();
        v.setName(dto.name());
        v.setTimeIn(dto.timeIn() == null ? null : Time.valueOf(dto.timeIn()));
        v.setTimeOut(dto.timeOut() == null ? null : Time.valueOf(dto.timeOut()));
        v.setVisitDate(dto.visitDate());
        return v;
    }

    public static VisitorResponseDTO toResponse(Visitor v){
        return new VisitorResponseDTO(
                v.getVisitorId(),
                v.getName(),
                v.getTimeIn() == null ? null : v.getTimeIn().toLocalTime(),
                v.getTimeOut() == null ? null : v.getTimeOut().toLocalTime(),
                v.getVisitDate()
        );
    }


}
