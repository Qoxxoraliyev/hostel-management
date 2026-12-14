package com.hostel.hostel.management.controller;

import com.hostel.hostel.management.service.HostelService;
import com.hostel.hostel.management.service.dto.HostelCreateDTO;
import com.hostel.hostel.management.service.dto.HostelDetailDTO;
import com.hostel.hostel.management.service.dto.HostelExpensesCreateDTO;
import com.hostel.hostel.management.service.dto.HostelExpensesResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/hostels")
@Tag(name = "Hostels", description = "Hostels, statistics and expenses")
public class HostelController {

    private final HostelService hostelService;

    public HostelController(HostelService hostelService) {
        this.hostelService = hostelService;
    }

    @GetMapping
    @Operation(summary = "List hostels with floors, rooms and messes (paginated)")
    public List<HostelDetailDTO> getAll(@ParameterObject Pageable pageable) {
        return hostelService.getAll(pageable);
    }

    @GetMapping("/active")
    @Operation(summary = "List active hostels")
    public List<HostelDetailDTO> getActive(@ParameterObject Pageable pageable) {
        return hostelService.getActiveHostels(pageable);
    }

    @GetMapping("/search")
    @Operation(summary = "Search hostels by name (case-insensitive)")
    public List<HostelDetailDTO> search(@RequestParam String name) {
        return hostelService.getByName(name);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get hostel by id")
    public HostelDetailDTO getById(@PathVariable Long id) {
        return hostelService.getById(id);
    }

    @PostMapping
    @Operation(summary = "Create hostel (ADMIN)")
    public ResponseEntity<HostelDetailDTO> create(@RequestBody HostelCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(hostelService.create(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update hostel (ADMIN)")
    public HostelDetailDTO update(@PathVariable Long id, @RequestBody HostelCreateDTO dto) {
        return hostelService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete hostel (ADMIN)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        hostelService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/statistics")
    @Operation(summary = "Number of students and empty rooms in a hostel")
    public Map<String, Long> statistics(@PathVariable Long id) {
        hostelService.getById(id);
        return Map.of(
                "studentCount", hostelService.getStudentCount(id),
                "emptyRoomCount", hostelService.getEmptyRoomCount(id)
        );
    }

    @PostMapping("/{id}/expenses")
    @Operation(summary = "Add an expense to a hostel (ADMIN)")
    public ResponseEntity<HostelExpensesResponseDTO> addExpense(@PathVariable Long id,
                                                                @RequestBody HostelExpensesCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(hostelService.addExpense(id, dto.description(), dto.amount(), dto.expenseDate()));
    }

    @GetMapping("/{id}/expenses")
    @Operation(summary = "List expenses of a hostel")
    public List<HostelExpensesResponseDTO> getExpenses(@PathVariable Long id) {
        return hostelService.getExpenses(id);
    }

    @GetMapping("/{id}/expenses/monthly")
    @Operation(summary = "Total expenses for a month, e.g. ?year=2026&month=12")
    public Map<String, Object> monthly(@PathVariable Long id, @RequestParam int year, @RequestParam int month) {
        BigDecimal total = hostelService.getMonthlyExpenses(id, year, month);
        return Map.of("hostelId", id, "year", year, "month", month, "total", total);
    }

    @GetMapping("/{id}/expenses/yearly")
    @Operation(summary = "Total expenses for a year, e.g. ?year=2026")
    public Map<String, Object> yearly(@PathVariable Long id, @RequestParam int year) {
        BigDecimal total = hostelService.getYearlyExpenses(id, year);
        return Map.of("hostelId", id, "year", year, "total", total);
    }
}
