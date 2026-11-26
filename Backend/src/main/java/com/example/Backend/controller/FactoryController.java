package com.example.Backend.controller;

import com.example.Backend.dto.factory.FactoryOptionDTO;
import com.example.Backend.dto.factory.FactoryRequestDTO;
import com.example.Backend.dto.factory.FactoryResponseDTO;
import com.example.Backend.service.FactoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/factories")
@CrossOrigin(origins = "*")
public class FactoryController {
    @Autowired
    private FactoryService factoryService;


    @GetMapping("/{id}")
    public ResponseEntity<FactoryResponseDTO> getFactory(@PathVariable("id") Long id) {
        return ResponseEntity.ok(factoryService.getById(id));
    }


    @GetMapping("/search")
    public ResponseEntity<List<FactoryOptionDTO>> searchFactories(
            @RequestParam String q,
            @RequestParam(defaultValue = "10") int limit
    ) {
        List<FactoryOptionDTO> result = factoryService.searchFactories(q, limit);
        return ResponseEntity.ok(result);
    }


    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('MANAGER', 'SUPER_MANAGER')")
    public ResponseEntity<FactoryResponseDTO> create(@ModelAttribute FactoryRequestDTO dto) {
        return ResponseEntity.ok(factoryService.create(dto));
    }


    @PreAuthorize("hasAnyRole('MANAGER', 'SUPER_MANAGER')")
    @GetMapping
    public ResponseEntity<Page<FactoryResponseDTO>> getFactories(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search
    ) {
        return ResponseEntity.ok(
                factoryService.getFactories(page, size, search)
        );
    }


    @PreAuthorize("hasAnyRole('MANAGER', 'SUPER_MANAGER')")
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FactoryResponseDTO> update(@PathVariable Long id, @ModelAttribute FactoryRequestDTO dto) {
        return ResponseEntity.ok(factoryService.update(id, dto));
    }


    @PreAuthorize("hasAnyRole('MANAGER', 'SUPER_MANAGER')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        factoryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
