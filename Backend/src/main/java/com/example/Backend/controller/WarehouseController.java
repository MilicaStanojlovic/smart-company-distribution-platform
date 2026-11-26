package com.example.Backend.controller;

import com.example.Backend.domain.Warehouse;
import com.example.Backend.dto.warehouse.TemperatureGraphDataDTO;
import com.example.Backend.service.WarehouseService;
import com.example.Backend.service.interfaces.IWarehouseService;
import org.springframework.web.bind.annotation.*;
import com.example.Backend.dto.warehouse.GetWarehouseDTO;
import com.example.Backend.dto.warehouse.WarehouseCreateUpdateDTO;
import com.example.Backend.service.interfaces.IWarehouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/warehouses")
@CrossOrigin
public class WarehouseController {
    @Autowired
    private IWarehouseService warehouseService;

    // LIST + PRETRAGA (efikasan mehanizam)
    @GetMapping
    public ResponseEntity<Page<GetWarehouseDTO>> searchWarehouses(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(
                warehouseService.searchWarehouses(search, /*country, city,*/ page, size)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<GetWarehouseDTO> getWarehouse(@PathVariable Long id) {
        return ResponseEntity.ok(warehouseService.getWarehouse(id));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<GetWarehouseDTO> createWarehouse(
            @ModelAttribute WarehouseCreateUpdateDTO dto
    ) {
        return ResponseEntity.ok(warehouseService.createWarehouse(dto));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<GetWarehouseDTO> updateWarehouse(
            @PathVariable Long id,
            @ModelAttribute WarehouseCreateUpdateDTO dto
    ) {
        return ResponseEntity.ok(warehouseService.updateWarehouse(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWarehouse(@PathVariable Long id) {
        warehouseService.deleteWarehouse(id);
        return ResponseEntity.noContent().build();
    }

}