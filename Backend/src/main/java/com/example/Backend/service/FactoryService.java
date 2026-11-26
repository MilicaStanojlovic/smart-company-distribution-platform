package com.example.Backend.service;

import com.example.Backend.domain.Factory;
import com.example.Backend.domain.Location;
import com.example.Backend.dto.common.RestPageImpl;
import com.example.Backend.dto.factory.FactoryOptionDTO;
import com.example.Backend.dto.factory.FactoryRequestDTO;
import com.example.Backend.dto.factory.FactoryResponseDTO;
import com.example.Backend.mapper.FactoryMapper;
import com.example.Backend.repository.FactoryRepository;
import com.example.Backend.repository.LocationRepository;
import com.example.Backend.service.interfaces.IFactoryService;
import com.example.Backend.service.interfaces.IFileStorageService;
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
import org.springframework.web.multipart.MultipartFile;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


@Service
public class FactoryService implements IFactoryService {
    private static final int AUTOCOMPLETE_LIMIT = 20;

    @Autowired
    private FactoryRepository factoryRepository;

    @Autowired
    private FactoryMapper factoryMapper;

    @Autowired
    private LocationRepository locationRepository;
    @Autowired
    private IFileStorageService fileStorageService;

    @Autowired
    @Lazy
    private FactoryService self;


    @Override
    public Set<Factory> getByIds(Set<Long> ids) {
        return new HashSet<>(factoryRepository.findAllById(ids));
    }


    @Override
    @Transactional(readOnly = true)
    public Page<FactoryResponseDTO> getFactories(int page, int size, String search) {
        if (search != null && !search.isBlank()) {
            return fetchFromDb(page, size, search);
        }
        return self.getAllFactoriesPaged(page, size);
    }


    @Cacheable(
            value = "factories_paged",
            key = "'page_' + #page + '_size_' + #size",
            condition = "#page <= 1"
    )
    public Page<FactoryResponseDTO> getAllFactoriesPaged(int page, int size) {
        return fetchFromDb(page, size, null);
    }


    private Page<FactoryResponseDTO> fetchFromDb(int page, int size, String search) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());

        String searchParam = (search != null && !search.isEmpty()) ? "%" + search + "%" : null;
        Page<Factory> factories = factoryRepository.search(searchParam, pageable);

        List<FactoryResponseDTO> dtos = factories.getContent().stream().map(factory -> {
            FactoryResponseDTO dto = factoryMapper.toDto(factory);
            if (factory.getPictures() != null) {
                dto.setPictures(factory.getPictures().stream()
                        .map(fileStorageService::getFileUrl)
                        .toList());
            }
            return dto;
        }).collect(Collectors.toList());

        return new RestPageImpl<>(dtos, pageable, factories.getTotalElements());
    }


    @Transactional(readOnly = true)
    @Cacheable(value = "factoryOptions", key = "#query")
    @Override
    public List<FactoryOptionDTO> searchFactories(String query, int limit) {
        int safeLimit = Math.min(limit, AUTOCOMPLETE_LIMIT);
        return factoryRepository.searchFactoryOptions(
                query,
                PageRequest.of(0, safeLimit)
        );
    }


    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = {"factories_paged", "factoryOptions", "factoryDetails"}, allEntries = true)
    @Override
    public FactoryResponseDTO create(FactoryRequestDTO dto) {
        Factory factory = factoryMapper.toEntity(dto);

        if (dto.getLocationId() != null) {
            Location location = locationRepository.findById(dto.getLocationId())
                    .orElseThrow(() -> new RuntimeException("Location not found!"));

            factory.setLocation(location);
        }
        else {
            throw new RuntimeException("Location must be provided!");
        }

        List<String> pictureNames = new ArrayList<>();
        if (dto.getImages() != null) {
            for (MultipartFile file : dto.getImages()) {
                if (!file.isEmpty()) {
                    String fileName = fileStorageService.storeFile(file);
                    pictureNames.add(fileName);
                }
            }
        }
        factory.setPictures(pictureNames);

        return factoryMapper.toDto(factoryRepository.save(factory));
    }


    @Transactional(readOnly = true)
    @Cacheable(value = "factoryDetails", key = "#id")
    @Override
    public FactoryResponseDTO getById(Long id) {
        Factory factory = factoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Factory not found!"));

        FactoryResponseDTO dto = factoryMapper.toDto(factory);

        if (factory.getPictures() != null) {
            List<String> urls = factory.getPictures().stream()
                    .filter(this::isImageFile)
                    .map(p -> p.startsWith("http") ? p : fileStorageService.getFileUrl(p))
                    .toList();
            dto.setPictures(urls);
        } else {
            dto.setPictures(null);
        }

        return dto;
    }


    private boolean isImageFile(String fileName) {
        if (fileName == null) return false;
        String lowerName = fileName.toLowerCase();
        return lowerName.endsWith(".jpg") ||
                lowerName.endsWith(".jpeg") ||
                lowerName.endsWith(".png") ||
                lowerName.endsWith(".webp");
    }



    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = {"factories_paged", "factoryOptions", "factoryDetails"}, allEntries = true)
    @Override
    public FactoryResponseDTO update(Long id, FactoryRequestDTO dto) {
        Factory factory = factoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Factory not found!"));

        factory.setName(dto.getName());
        factory.setAddress(dto.getAddress());

        if (dto.getLocationId() != null) {
            Location location = locationRepository.findById(dto.getLocationId())
                    .orElseThrow(() -> new RuntimeException("Location not found!"));
            factory.setLocation(location);
        }

        List<String> finalPictures = new ArrayList<>();

        if (dto.getExistingPictures() != null) {
            for (String url : dto.getExistingPictures()) {
                String processed = extractFileNameFromUrl(url);
                if (processed != null) {
                    finalPictures.add(processed);
                }
            }
        }

        if (dto.getImages() != null) {
            for (MultipartFile file : dto.getImages()) {
                if (!file.isEmpty()) {
                    String fileName = fileStorageService.storeFile(file);
                    finalPictures.add(fileName);
                }
            }
        }

        factory.setPictures(finalPictures);

        Factory saved = factoryRepository.save(factory);
        return factoryMapper.toDto(saved);
    }


    private String extractFileNameFromUrl(String url) {
        if (url == null || url.isEmpty()) return null;

        String cleanUrl = url;
        int questionMarkIndex = url.indexOf('?');
        if (questionMarkIndex != -1) {
            cleanUrl = url.substring(0, questionMarkIndex);
        }

        int lastSlashIndex = cleanUrl.lastIndexOf('/');
        if (lastSlashIndex != -1 && lastSlashIndex < cleanUrl.length() - 1) {
            return cleanUrl.substring(lastSlashIndex + 1);
        }

        return cleanUrl;
    }


    @Transactional
    @CacheEvict(value = {"factories_paged", "factoryOptions", "factoryDetails"}, allEntries = true)
    @Override
    public void delete(Long id) {
        Factory factory = factoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Factory not found!"));

        factoryRepository.delete(factory);
    }

}
