package com.hostel.hostel.management.controller;

import com.hostel.hostel.management.service.FeeService;
import com.hostel.hostel.management.service.dto.FeeCreateDTO;
import com.hostel.hostel.management.service.dto.FeeResponseDTO;
import com.hostel.hostel.management.enums.FeeStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fees")
@Tag(name = "Fees", description = "Monthly fees of students")
public class FeeController {

    private final FeeService feeService;

    public FeeController(FeeService feeService) {
        this.feeService = feeService;
    }

    @GetMapping
    @Operation(summary = "List fees (paginated: ?page=0&size=20&sort=id)")
    public List<FeeResponseDTO> getAll(@ParameterObject Pageable pageable) {
        return feeService.getAll(pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get by id")
    public FeeResponseDTO getById(@PathVariable Long id) {
        return feeService.getById(id);
    }

    @PostMapping
    @Operation(summary = "Create (ADMIN)")
    public ResponseEntity<FeeResponseDTO> create(@RequestBody FeeCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(feeService.create(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update (ADMIN)")
    public FeeResponseDTO update(@PathVariable Long id, @RequestBody FeeCreateDTO dto) {
        return feeService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete (ADMIN)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        feeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/overdue")
    @Operation(summary = "Unpaid fees whose due date has passed")
    public List<FeeResponseDTO> overdue() {
        return feeService.getOverdueFees();
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Fees by status")
    public List<FeeResponseDTO> byStatus(@PathVariable FeeStatus status) {
        return feeService.getByStatus(status);
    }
}
