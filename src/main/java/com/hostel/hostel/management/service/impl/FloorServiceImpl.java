package com.hostel.hostel.management.service.impl;
import com.hostel.hostel.management.entity.Floor;
import com.hostel.hostel.management.enums.ErrorCode;
import com.hostel.hostel.management.exceptions.AppException;
import com.hostel.hostel.management.repository.FloorRepository;
import com.hostel.hostel.management.repository.RoomRepository;
import com.hostel.hostel.management.service.FloorService;
import com.hostel.hostel.management.service.dto.FloorCreateDTO;
import com.hostel.hostel.management.service.dto.FloorResponseDTO;
import com.hostel.hostel.management.service.mapper.FloorMapper;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class FloorServiceImpl implements FloorService {

    private final FloorRepository floorRepository;
    private final EntityLookup lookup;

    private final RoomRepository roomRepository;

    public FloorServiceImpl(FloorRepository floorRepository, RoomRepository roomRepository, EntityLookup lookup) {
        this.lookup = lookup;
        this.floorRepository = floorRepository;
        this.roomRepository = roomRepository;
    }


    @Override
    public FloorResponseDTO create(FloorCreateDTO floorCreateDTO){
        Floor floor= FloorMapper.toEntity(floorCreateDTO);
        floor.setHostel(lookup.hostel(floorCreateDTO.hostelId()));
        Floor savedFloor=floorRepository.save(floor);
        return FloorMapper.toResponse(savedFloor);
    }

    @Override
    public FloorResponseDTO update(Long floorId,FloorCreateDTO floorCreateDTO){
        Floor floor=getFloorOrThrow(floorId);
        floor.setFloorNumber(floorCreateDTO.floorNumber());
        if (floorCreateDTO.hostelId() != null) floor.setHostel(lookup.hostel(floorCreateDTO.hostelId()));
        Floor saved=floorRepository.save(floor);
        return FloorMapper.toResponse(saved);
    }


    @Override
    @Transactional(readOnly = true)
    public FloorResponseDTO getById(Long floorId){
        return FloorMapper.toResponse(getFloorOrThrow(floorId));
    }


    @Override
    public void delete(Long floorId){
        floorRepository.delete(getFloorOrThrow(floorId));
    }


    @Override
    @Transactional(readOnly = true)
    public List<FloorResponseDTO> getAll(Pageable pageable){
        return floorRepository.findAll(pageable)
                .getContent()
                .stream()
                .map(FloorMapper::toResponse)
                .collect(Collectors.toList());
    }


    @Override
    @Transactional(readOnly = true)
    public int getRoomCount(Long floorId){
        getFloorOrThrow(floorId);
        return roomRepository.findByFloorFloorId(floorId).size();
    }


    @Override
    @Transactional(readOnly = true)
    public int getEmptyRoomCount(Long floorId){
        getFloorOrThrow(floorId);
        return roomRepository.findEmptyRoomsFloor(floorId).size();
    }


    private Floor getFloorOrThrow(Long floorId){
        return floorRepository.findById(floorId)
                .orElseThrow(()->new AppException(ErrorCode.FLOOR_NOT_FOUND,"Floor not found with id: "+floorId));
    }


}
