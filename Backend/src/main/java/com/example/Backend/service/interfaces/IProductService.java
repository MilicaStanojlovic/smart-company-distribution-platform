package com.example.Backend.service.interfaces;

import com.example.Backend.dto.product.ProductRequestDTO;
import com.example.Backend.dto.product.ProductResponseDTO;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IProductService {
    ProductResponseDTO create(ProductRequestDTO dto);
    ProductResponseDTO getById(Long id);
    Page<ProductResponseDTO> getProducts(
            int page,
            int size,
            String search,
            List<String> categories,
            Long factoryId
    );
    Page<ProductResponseDTO> getAllProductsPaged(int page, int size);
    ProductResponseDTO update(Long id, ProductRequestDTO dto);
    void delete(Long id);
    Page<ProductResponseDTO> getAvailableProducts(int page, int size, String search);
}
