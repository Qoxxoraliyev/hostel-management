package com.hostel.hostel.management.controller;

import com.hostel.hostel.management.service.FurnitureService;
import com.hostel.hostel.management.service.dto.FurnitureCreateDTO;
import com.hostel.hostel.management.service.dto.FurnitureResponseDTO;
import com.hostel.hostel.management.enums.FurnitureStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/furniture")
@Tag(name = "Furniture", description = "Room furniture and inventory")
public class FurnitureController {

    private final FurnitureService furnitureService;

    public FurnitureController(FurnitureService furnitureService) {
        this.furnitureService = furnitureService;
    }

    @GetMapping
    @Operation(summary = "List furniture (paginated: ?page=0&size=20&sort=id)")
    public List<FurnitureResponseDTO> getAll(@ParameterObject Pageable pageable) {
        return furnitureService.getAll(pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get by id")
    public FurnitureResponseDTO getById(@PathVariable Long id) {
        return furnitureService.getById(id);
    }

    @PostMapping
    @Operation(summary = "Create (ADMIN)")
    public ResponseEntity<FurnitureResponseDTO> create(@RequestBody FurnitureCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(furnitureService.create(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update (ADMIN)")
    public FurnitureResponseDTO update(@PathVariable Long id, @RequestBody FurnitureCreateDTO dto) {
        return furnitureService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete (ADMIN)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        furnitureService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/hostel/{hostelId}")
    @Operation(summary = "All furniture in a hostel")
    public List<FurnitureResponseDTO> byHostel(@PathVariable Long hostelId) {
        return furnitureService.getByHostel(hostelId);
    }

    @GetMapping("/room/{roomId}")
    @Operation(summary = "Furniture in a room")
    public List<FurnitureResponseDTO> byRoom(@PathVariable Long roomId) {
        return furnitureService.getByRoom(roomId);
    }

    @GetMapping("/room/{roomId}/status/{status}")
    @Operation(summary = "Furniture in a room by status, e.g. BROKEN")
    public List<FurnitureResponseDTO> byRoomAndStatus(@PathVariable Long roomId, @PathVariable FurnitureStatus status) {
        return furnitureService.getBrokenFurniture(roomId, status);
    }

    @GetMapping("/low-stock")
    @Operation(summary = "Items with quantity below the threshold")
    public List<FurnitureResponseDTO> lowStock(@RequestParam(defaultValue = "2") Integer threshold) {
        return furnitureService.getLowStock(threshold);
    }
}
