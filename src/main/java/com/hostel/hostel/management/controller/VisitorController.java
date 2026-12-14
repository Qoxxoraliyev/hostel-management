package com.hostel.hostel.management.controller;

import com.hostel.hostel.management.service.VisitorService;
import com.hostel.hostel.management.service.dto.VisitorCreateDTO;
import com.hostel.hostel.management.service.dto.VisitorResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/visitors")
@Tag(name = "Visitors", description = "Visitor log")
public class VisitorController {

    private final VisitorService visitorService;

    public VisitorController(VisitorService visitorService) {
        this.visitorService = visitorService;
    }

    @GetMapping
    @Operation(summary = "List visitors (paginated: ?page=0&size=20&sort=id)")
    public List<VisitorResponseDTO> getAll(@ParameterObject Pageable pageable) {
        return visitorService.getAll(pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get by id")
    public VisitorResponseDTO getById(@PathVariable Long id) {
        return visitorService.getById(id);
    }

    @PostMapping
    @Operation(summary = "Create (ADMIN)")
    public ResponseEntity<VisitorResponseDTO> create(@RequestBody VisitorCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(visitorService.create(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update (ADMIN)")
    public VisitorResponseDTO update(@PathVariable Long id, @RequestBody VisitorCreateDTO dto) {
        return visitorService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete (ADMIN)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        visitorService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
