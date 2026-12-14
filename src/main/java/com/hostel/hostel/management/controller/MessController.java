package com.hostel.hostel.management.controller;

import com.hostel.hostel.management.service.MessService;
import com.hostel.hostel.management.service.dto.MessCreateDTO;
import com.hostel.hostel.management.service.dto.MessResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messes")
@Tag(name = "Mess", description = "Hostel canteens (mess)")
public class MessController {

    private final MessService messService;

    public MessController(MessService messService) {
        this.messService = messService;
    }

    @GetMapping
    @Operation(summary = "List mess (paginated: ?page=0&size=20&sort=id)")
    public List<MessResponseDTO> getAll(@ParameterObject Pageable pageable) {
        return messService.getAll(pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get by id")
    public MessResponseDTO getById(@PathVariable Long id) {
        return messService.getById(id);
    }

    @PostMapping
    @Operation(summary = "Create (ADMIN)")
    public ResponseEntity<MessResponseDTO> create(@RequestBody MessCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(messService.create(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update (ADMIN)")
    public MessResponseDTO update(@PathVariable Long id, @RequestBody MessCreateDTO dto) {
        return messService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete (ADMIN)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        messService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
