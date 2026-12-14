package com.hostel.hostel.management.controller;

import com.hostel.hostel.management.service.FloorService;
import com.hostel.hostel.management.service.dto.FloorCreateDTO;
import com.hostel.hostel.management.service.dto.FloorResponseDTO;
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
@RequestMapping("/api/floors")
@Tag(name = "Floors", description = "Floors of a hostel")
public class FloorController {

    private final FloorService floorService;

    public FloorController(FloorService floorService) {
        this.floorService = floorService;
    }

    @GetMapping
    @Operation(summary = "List floors (paginated: ?page=0&size=20&sort=id)")
    public List<FloorResponseDTO> getAll(@ParameterObject Pageable pageable) {
        return floorService.getAll(pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get by id")
    public FloorResponseDTO getById(@PathVariable Long id) {
        return floorService.getById(id);
    }

    @PostMapping
    @Operation(summary = "Create (ADMIN)")
    public ResponseEntity<FloorResponseDTO> create(@RequestBody FloorCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(floorService.create(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update (ADMIN)")
    public FloorResponseDTO update(@PathVariable Long id, @RequestBody FloorCreateDTO dto) {
        return floorService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete (ADMIN)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        floorService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/statistics")
    @Operation(summary = "Number of rooms and empty rooms on a floor")
    public Map<String, Integer> statistics(@PathVariable Long id) {
        return Map.of(
                "roomCount", floorService.getRoomCount(id),
                "emptyRoomCount", floorService.getEmptyRoomCount(id)
        );
    }
}
