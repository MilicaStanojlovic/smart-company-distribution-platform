package com.example.Backend.service;

import com.example.Backend.domain.*;
import com.example.Backend.dto.common.RestPageImpl;
import com.example.Backend.dto.product.ProductRequestDTO;
import com.example.Backend.dto.product.ProductResponseDTO;
import com.example.Backend.mapper.ProductMapper;
import com.example.Backend.repository.ProductRepository;
import com.example.Backend.service.interfaces.IFileStorageService;
import com.example.Backend.service.interfaces.IProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProductService implements IProductService {
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private FactoryService factoryService;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private IFileStorageService fileStorageService;

    @Autowired
    @Lazy
    private ProductService self;

    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = {"products_paged", "productDetails"}, allEntries = true)
    @Override
    public ProductResponseDTO create(ProductRequestDTO dto) {
        Product product = productMapper.toEntity(dto);

        Set<Factory> factories = new HashSet<>(
                factoryService.getByIds(dto.getFactoryIds())
        );
        product.setFactories(factories);

        if (dto.getImage() != null && !dto.getImage().isEmpty()) {
            String storedFileName = fileStorageService.storeFile(dto.getImage());
            product.setImageUrl(storedFileName);
        }

        return productMapper.toDto(productRepository.save(product));
    }


    @Transactional(readOnly = true)
    @Cacheable(value = "productDetails", key = "#id")
    @Override
    public ProductResponseDTO getById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        ProductResponseDTO dto = productMapper.toDto(product);

        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            dto.setImageUrl(fileStorageService.getFileUrl(product.getImageUrl()));
        }
        else {
            dto.setImageUrl(null);
        }

        return dto;
    }


    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = {"products_paged", "productDetails"}, allEntries = true)
    @Override
    public ProductResponseDTO update(Long id, ProductRequestDTO dto) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        productMapper.updateEntityFromDto(dto, product);

        Set<Factory> factories = new HashSet<>(
                factoryService.getByIds(dto.getFactoryIds())
        );
        product.setFactories(factories);

        if (dto.getImage() != null && !dto.getImage().isEmpty()) {
            String storedFileName = fileStorageService.storeFile(dto.getImage());
            product.setImageUrl(storedFileName);
        }

        return productMapper.toDto(productRepository.save(product));
    }




    @Cacheable(
            value = "products_paged",
            key = "'page_' + #page + '_size_' + #size",
            condition = "#page <= 1"
    )
    public Page<ProductResponseDTO> getAllProductsPaged(int page, int size) {
        return fetchFromDb(page, size, null, null, null);
    }

    private Page<ProductResponseDTO> fetchFromDb(int page, int size, String search, List<String> categories, Long factoryId) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Object[]> results = productRepository.searchWithTotalProduced(search, categories, factoryId, pageable);

        List<ProductResponseDTO> dtos = results.getContent().stream().map(row -> {
            Product product = (Product) row[0];
            Long totalProduced = (Long) row[1];
            ProductResponseDTO dto = productMapper.toDto(product);
            dto.setTotalProduced(totalProduced != null ? totalProduced.intValue() : 0);
            if (product.getImageUrl() != null) {
                dto.setImageUrl(fileStorageService.getFileUrl(product.getImageUrl()));
            }
            return dto;
        }).collect(Collectors.toList());

        return new RestPageImpl<>(dtos, pageable, results.getTotalElements());
    }


    public Page<ProductResponseDTO> getAvailableProducts(int page, int size, String search) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> productPage;

        if (search != null && !search.isEmpty()) {
            // Pretraga po imenu + provera da je za prodaju
            productPage = productRepository.findByNameContainingIgnoreCaseAndForSaleTrue(search, pageable);
        } else {
            // Samo svi koji su za prodaju
            productPage = productRepository.findByForSaleTrue(pageable);
        }

        return productPage.map(product -> {
            ProductResponseDTO dto = productMapper.toDto(product);

            // Veoma važno: Generisanje URL-a za sliku da se vidi na frontendu
            if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                dto.setImageUrl(fileStorageService.getFileUrl(product.getImageUrl()));
            }

            return dto;
        }); // Prebacivanje u DTO
    }

    @Transactional
    @CacheEvict(value = {"products_paged", "productDetails"}, allEntries = true)
    @Override
    public void delete(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        productRepository.delete(product);
    }


    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponseDTO> getProducts(
            int page,
            int size,
            String search,
            List<String> categories,
            Long factoryId
    ) {
        // 1. Provera: Ako korisnik bilo šta filtrira, idemo direktno na bazu (ne keširamo pretragu)
        if ((search != null && !search.isBlank()) ||
                (categories != null && !categories.isEmpty()) ||
                factoryId != null) {

            return fetchFromDb(page, size, search, categories, factoryId);
        }

        // 2. Ako nema filtera (običan pregled tabele), zovemo keširanu metodu preko SELF
        // Ovo je mesto gde se "pali" keširanje
        return self.getAllProductsPaged(page, size);
    }
}
