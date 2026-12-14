package com.hostel.hostel.management.service.impl;

import com.hostel.hostel.management.entity.*;
import com.hostel.hostel.management.enums.ErrorCode;
import com.hostel.hostel.management.exceptions.AppException;
import com.hostel.hostel.management.repository.*;
import org.springframework.stereotype.Component;

/**
 * Resolves parent entities by id when creating or updating child records
 * (e.g. the floor of a room, the room of a student).
 */
@Component
public class EntityLookup {

    private final HostelRepository hostelRepository;
    private final FloorRepository floorRepository;
    private final RoomRepository roomRepository;
    private final StudentRepository studentRepository;
    private final FeeRepository feeRepository;
    private final MessRepository messRepository;

    public EntityLookup(HostelRepository hostelRepository,
                        FloorRepository floorRepository,
                        RoomRepository roomRepository,
                        StudentRepository studentRepository,
                        FeeRepository feeRepository,
                        MessRepository messRepository) {
        this.hostelRepository = hostelRepository;
        this.floorRepository = floorRepository;
        this.roomRepository = roomRepository;
        this.studentRepository = studentRepository;
        this.feeRepository = feeRepository;
        this.messRepository = messRepository;
    }

    public Hostel hostel(Long id) {
        requireId(id, "hostelId");
        return hostelRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.HOSTEL_NOT_FOUND, "Hostel not found with id: " + id));
    }

    public Floor floor(Long id) {
        requireId(id, "floorId");
        return floorRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.FLOOR_NOT_FOUND, "Floor not found with id: " + id));
    }

    public Room room(Long id) {
        requireId(id, "roomId");
        return roomRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ROOM_NOT_FOUND, "Room not found with id: " + id));
    }

    public Student student(Long id) {
        requireId(id, "studentId");
        return studentRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.STUDENT_NOT_FOUND, "Student not found with id: " + id));
    }

    public Fee fee(Long id) {
        requireId(id, "feeId");
        return feeRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.FEE_NOT_FOUND, "Fee not found with id: " + id));
    }

    public Mess mess(Long id) {
        requireId(id, "messId");
        return messRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.MESS_NOT_FOUND, "Mess not found with id: " + id));
    }

    private static void requireId(Long id, String name) {
        if (id == null) {
            throw new IllegalArgumentException(name + " is required");
        }
    }
}
