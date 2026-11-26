package com.example.Backend.controller;

import com.example.Backend.dto.product.ProductRequestDTO;
import com.example.Backend.dto.product.ProductResponseDTO;
import com.example.Backend.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {
    @Autowired
    private ProductService productService;


    @PreAuthorize("hasAnyRole('MANAGER', 'SUPER_MANAGER')")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductResponseDTO> createProduct(@ModelAttribute ProductRequestDTO dto) {
        return ResponseEntity.ok(productService.create(dto));
    }


    @GetMapping("/{id}")
    public ProductResponseDTO getById(@PathVariable Long id) {
        return productService.getById(id);
    }

    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER', 'SUPER_MANAGER')")
    @GetMapping
    public ResponseEntity<Page<ProductResponseDTO>> getProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) List<String> categories,
            @RequestParam(required = false) Long factoryId
    ) {
        return ResponseEntity.ok(
                productService.getProducts(page, size, search, categories, factoryId)
        );
    }


    @PreAuthorize("hasAnyRole('MANAGER', 'SUPER_MANAGER')")
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductResponseDTO> update(
            @PathVariable Long id,
            @ModelAttribute ProductRequestDTO dto
    ) {
        return ResponseEntity.ok(productService.update(id, dto));
    }


    @PreAuthorize("hasAnyRole('MANAGER', 'SUPER_MANAGER')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }
    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/available")
    public ResponseEntity<Page<ProductResponseDTO>> getAvailableProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search
    ) {
        // Pozivamo servis koji će filtrirati samo forSale = true
        return ResponseEntity.ok(
                productService.getAvailableProducts(page, size, search)
        );
    }
/*
    @GetMapping("/with-stock")
    public ResponseEntity<List<ProductResponseDTO>> getProductsWithStock() {
        // Servis treba da prođe kroz sve magacine i sumira količine
        return ResponseEntity.ok(productService.getAllWithTotalStock());
    }*/
}
