package com.hostel.hostel.management.controller;

import com.hostel.hostel.management.service.RoomService;
import com.hostel.hostel.management.service.dto.RoomCreateDTO;
import com.hostel.hostel.management.service.dto.RoomResponseDTO;
import java.util.Map;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
@Tag(name = "Rooms", description = "Rooms, occupancy and availability")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping
    @Operation(summary = "List rooms (paginated: ?page=0&size=20&sort=id)")
    public List<RoomResponseDTO> getAll(@ParameterObject Pageable pageable) {
        return roomService.getAll(pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get by id")
    public RoomResponseDTO getById(@PathVariable Long id) {
        return roomService.getById(id);
    }

    @PostMapping
    @Operation(summary = "Create (ADMIN)")
    public ResponseEntity<RoomResponseDTO> create(@RequestBody RoomCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(roomService.create(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update (ADMIN)")
    public RoomResponseDTO update(@PathVariable Long id, @RequestBody RoomCreateDTO dto) {
        return roomService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete (ADMIN)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        roomService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/availability")
    @Operation(summary = "Current occupancy and availability (AVAILABLE / FULL)")
    public Map<String, Object> availability(@PathVariable Long id) {
        return Map.of(
                "roomId", id,
                "occupancy", roomService.getCurrentOccupancy(id),
                "availability", roomService.getAvailability(id)
        );
    }
}
