package com.hostel.hostel.management.controller;

import com.hostel.hostel.management.service.MessEmployeeService;
import com.hostel.hostel.management.service.dto.MessEmployeeCreateDTO;
import com.hostel.hostel.management.service.dto.MessEmployeeResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mess-employees")
@Tag(name = "Mess employees", description = "Canteen staff")
public class MessEmployeeController {

    private final MessEmployeeService messEmployeeService;

    public MessEmployeeController(MessEmployeeService messEmployeeService) {
        this.messEmployeeService = messEmployeeService;
    }

    @GetMapping
    @Operation(summary = "List mess employees (paginated: ?page=0&size=20&sort=id)")
    public List<MessEmployeeResponseDTO> getAll(@ParameterObject Pageable pageable) {
        return messEmployeeService.getAll(pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get by id")
    public MessEmployeeResponseDTO getById(@PathVariable Long id) {
        return messEmployeeService.getById(id);
    }

    @PostMapping
    @Operation(summary = "Create (ADMIN)")
    public ResponseEntity<MessEmployeeResponseDTO> create(@RequestBody MessEmployeeCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(messEmployeeService.create(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update (ADMIN)")
    public MessEmployeeResponseDTO update(@PathVariable Long id, @RequestBody MessEmployeeCreateDTO dto) {
        return messEmployeeService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete (ADMIN)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        messEmployeeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
