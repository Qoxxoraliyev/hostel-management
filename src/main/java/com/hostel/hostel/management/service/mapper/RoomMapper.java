package com.hostel.hostel.management.service.mapper;

import com.hostel.hostel.management.entity.Room;
import com.hostel.hostel.management.service.dto.FurnitureResponseDTO;
import com.hostel.hostel.management.service.dto.RoomCreateDTO;
import com.hostel.hostel.management.service.dto.RoomResponseDTO;
import com.hostel.hostel.management.service.dto.StudentResponseDTO;

public class RoomMapper {

    public static Room toEntity(RoomCreateDTO dto){
        Room r=new Room();
        r.setCapacity(dto.capacity());
        r.setRoomNumber(dto.roomNumber());
        if (dto.status() != null) r.setCleaningStatus(dto.status());
        return r;
    }

    public static RoomResponseDTO toResponse(Room r){
        return new RoomResponseDTO(
                r.getRoomId(),
                r.getRoomNumber(),
                r.getCapacity(),
                r.getCleaningStatus(),
                MapperUtils.safe(r.getStudents()).stream().map(StudentMapper::toResponse).toList(),
                MapperUtils.safe(r.getFurnitures()).stream().map(FurnitureMapper::toResponse).toList()
        );
    }

}
