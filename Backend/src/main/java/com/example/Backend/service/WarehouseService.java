package com.example.Backend.service;


import com.example.Backend.domain.Warehouse;
import com.example.Backend.dto.common.RestPageImpl;
import com.example.Backend.repository.WarehouseRepository;
import com.example.Backend.service.interfaces.IFileStorageService;
import com.example.Backend.service.interfaces.IWarehouseService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import com.example.Backend.domain.Location;
import com.example.Backend.domain.WarehouseSector;
import com.example.Backend.dto.warehouse.GetWarehouseDTO;
import com.example.Backend.dto.warehouse.WarehouseCreateUpdateDTO;
import com.example.Backend.dto.warehouse.WarehouseSectorDTO;
import com.example.Backend.repository.LocationRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.cache.annotation.Caching;
import org.springframework.context.annotation.Lazy;
import org.springframework.cache.annotation.Cacheable;

@Service
public class WarehouseService implements IWarehouseService {
    @Autowired
    private WarehouseRepository warehouseRepository;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private IFileStorageService fileStorageService;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    @Lazy
    private WarehouseService self;
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "warehouses_paged", allEntries = true)
    public GetWarehouseDTO createWarehouse(WarehouseCreateUpdateDTO dto) {
        Warehouse warehouse = new Warehouse();
        applyDtoToEntity(dto, warehouse);
        Warehouse saved = warehouseRepository.save(warehouse);
        return toDto(saved);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @Caching(evict = {
            @CacheEvict(value = "warehouses", key = "#id"),
            @CacheEvict(value = "warehouses_paged", allEntries = true)
    })
    public GetWarehouseDTO updateWarehouse(Long id, WarehouseCreateUpdateDTO dto) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Warehouse not found"));

        applyDtoToEntity(dto, warehouse);
        Warehouse saved = warehouseRepository.save(warehouse);
        return toDto(saved);
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "warehouses", key = "#id"),
            @CacheEvict(value = "warehouses_paged", allEntries = true)
    })
    public void deleteWarehouse(Long id) {
        if (!warehouseRepository.existsById(id)) {
            throw new EntityNotFoundException("Warehouse not found");
        }
        warehouseRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "warehouses", key = "#id")
    public GetWarehouseDTO getWarehouse(Long id) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Warehouse not found"));
        return toDto(warehouse);
    }
    /*
    @Override
    public Page<GetWarehouseDTO> searchWarehouses(String search, String country,
                                                  String city, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        String s = search == null ? "" : search;

        Page<Warehouse> result;
        if (country != null && !country.isBlank() && city != null && !city.isBlank()) {
            result = warehouseRepository
                    .findByNameContainingIgnoreCaseAndLocation_CountryIgnoreCaseAndLocation_CityIgnoreCase(
                            s, country, city, pageable);
        } else if (country != null && !country.isBlank()) {
            result = warehouseRepository
                    .findByNameContainingIgnoreCaseAndLocation_CountryIgnoreCase(
                            s, country, pageable);
        } else if (city != null && !city.isBlank()) {
            result = warehouseRepository
                    .findByNameContainingIgnoreCaseAndLocation_CityIgnoreCase(
                            s, city, pageable);
        } else {
            result = warehouseRepository.findByNameContainingIgnoreCase(s, pageable);
        }

        return result.map(this::toDto);
    }*/
    /*
    @Override radiloo
    @Transactional(readOnly = true)
    public Page<GetWarehouseDTO> searchWarehouses(String search,
                                                  String country,
                                                  String city,
                                                  int page,
                                                  int size) {

        Pageable pageable =
                PageRequest.of(page, size, Sort.by("name").ascending());

        //String s = search == null ? "" : search;

        String s = (search == null || search.isBlank()) ? null : search;

        Page<Warehouse> result = warehouseRepository.searchWarehouses(
                search == null || search.isBlank() ? null : search,
                country == null || country.isBlank() ? null : country,
                city == null || city.isBlank() ? null : city,
                pageable
        );



        return result.map(this::toDto);
    }*/

    @Override
    @Transactional(readOnly = true)
    public Page<GetWarehouseDTO> searchWarehouses(String search,/* String country, String city,*/ int page, int size) {
        // Ako korisnik kuca filtere, idemo direktno na bazu (previše kombinacija za keš)
        if ((search != null && !search.isBlank())/* ||
                (country != null && !country.isBlank()) ||
                (city != null && !city.isBlank())*/) {

            Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
            return warehouseRepository.searchWarehouses(search, /*country, city,*/ pageable).map(this::toDto);
        }

        // Ako nema filtera, pozivamo keširanu metodu preko 'self'
        return self.getCachedWarehouses(page, size);
    }

    // Keširamo samo prve dve stranice (0 i 1) jer su one najposećenije
    @Cacheable(
            value = "warehouses_paged",
            key = "'page_' + #page + '_size_' + #size",
            condition = "#page <= 1"
    )
    public Page<GetWarehouseDTO> getCachedWarehouses(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        Page<Warehouse> result = warehouseRepository.findAll(pageable);

        List<GetWarehouseDTO> dtos = result.getContent().stream()
                .map(this::toDto)
                .collect(Collectors.toList());

        // Koristimo RestPageImpl (kao koleginica) da bi Redis znao da serijalizuje Page objekat
        return new RestPageImpl<>(dtos, pageable, result.getTotalElements());
    }

    private void applyDtoToEntity(WarehouseCreateUpdateDTO dto, Warehouse warehouse) {
        warehouse.setName(dto.getName());
        warehouse.setAddress(dto.getAddress());

        Location location = locationRepository.findById(dto.getLocationId())
                .orElseThrow(() -> new EntityNotFoundException("Location not found"));
        warehouse.setLocation(location);

        // SLIKE LOGIKA
        if (dto.getImages() != null && dto.getImages().length > 0) {
            // 1. Proveri da li je bar jedan fajl zapravo poslat (nije prazan)
            boolean hasNewFiles = false;
            for (MultipartFile file : dto.getImages()) {
                if (file != null && !file.isEmpty()) {
                    hasNewFiles = true;
                    break;
                }
            }

            // 2. Ako imamo nove slike, BRIŠEMO stare i dodajemo nove
            if (hasNewFiles) {
                // Opciono: Ovde bi mogao da pozoveš fileStorageService da obrišeš fizičke fajlove sa diska
                warehouse.getPictures().clear();

                for (MultipartFile file : dto.getImages()) {
                    if (file != null && !file.isEmpty()) {
                        String fileName = fileStorageService.storeFile(file);
                        warehouse.getPictures().add(fileName);
                    }
                }
            }
        }

        // sektori (JSON -> lista DTO)
        if (dto.getSectorsJson() != null && !dto.getSectorsJson().isBlank()) {
            try {
                List<WarehouseSectorDTO> sectorDtos =
                        objectMapper.readValue(dto.getSectorsJson(),
                                new TypeReference<List<WarehouseSectorDTO>>() {});
                syncSectors(warehouse, sectorDtos);
            } catch (IOException e) {
                throw new RuntimeException("Invalid sectors JSON", e);
            }
        }
    }

    private void syncSectors(Warehouse warehouse, List<WarehouseSectorDTO> sectorDtos) {
        List<WarehouseSector> newList = new ArrayList<>();

        for (WarehouseSectorDTO sDto : sectorDtos) {
            if (sDto.isToDelete()) {
                continue;
            }
            WarehouseSector sector = null;
            if (sDto.getId() != null) {
                sector = warehouse.getSectors().stream()
                        .filter(s -> s.getId().equals(sDto.getId()))
                        .findFirst()
                        .orElse(new WarehouseSector());
            } else {
                sector = new WarehouseSector();
                sector.setWarehouse(warehouse);
            }
            sector.setName(sDto.getName());
            sector.setDescription(sDto.getDescription());
            newList.add(sector);
        }

        warehouse.getSectors().clear();
        warehouse.getSectors().addAll(newList);
    }

    private GetWarehouseDTO toDto(Warehouse w) {
        GetWarehouseDTO dto = new GetWarehouseDTO();
        dto.setId(w.getId());
        dto.setName(w.getName());
        dto.setAddress(w.getAddress());

        Location loc = w.getLocation();
        dto.setCountry(loc.getCountry());
        dto.setCity(loc.getCity());
        dto.setIsOnline(w.getIsOnline());
        // pretvori slike u URL‑ove (kao kod kompanije)
        List<String> urls = new ArrayList<>();
        if (w.getPictures() != null) {
            for (String fileName : w.getPictures()) {
                urls.add(fileStorageService.getFileUrl(fileName));
            }
        }
        dto.setPictureUrls(urls.isEmpty() ? null : urls);

        List<WarehouseSectorDTO> sectorDtos = new ArrayList<>();
        for (WarehouseSector s : w.getSectors()) {
            WarehouseSectorDTO sDto = new WarehouseSectorDTO();
            sDto.setId(s.getId());
            sDto.setName(s.getName());
            sDto.setLastTemperature(s.getLastTemperature());
            sDto.setDescription(s.getDescription());
            sectorDtos.add(sDto);
        }
        dto.setSectors(sectorDtos);

        return dto;
    }
    /*
    @Scheduled(fixedRate = 10000) // Pokreće se svakih 10 sekundi
    @Override
    @Transactional
    @CacheEvict(value = "warehouses_paged", allEntries = true)
    public void checkWarehouseStatus() {
        List<Warehouse> warehouses = warehouseRepository.findAll();
        // Granica je 60 sekundi od poslednjeg javljanja [cite: 32]
        LocalDateTime threshold = LocalDateTime.now().minusSeconds(60);

        for (Warehouse w : warehouses) {
            // Ako postoji zabeležen heartbeat i on je stariji od 60s
            if (w.getLastHeartbeat() != null && w.getLastHeartbeat().isBefore(threshold)) {
                if (w.getIsOnline()) {
                    w.setIsOnline(false);
                    warehouseRepository.save(w);
                    System.out.println("Magacin " + w.getName() + " je sada OFFLINE.");
                }
            }
        }
    }*/
    @Scheduled(fixedRate = 10000)
    @Override
    @Transactional
    public void checkWarehouseStatus() {
        List<Warehouse> warehouses = warehouseRepository.findAll();
        LocalDateTime threshold = LocalDateTime.now().minusSeconds(60);
        boolean changed = false;

        for (Warehouse w : warehouses) {
            if (w.getLastHeartbeat() != null && w.getLastHeartbeat().isBefore(threshold)) {
                if (w.getIsOnline()) {
                    w.setIsOnline(false);
                    warehouseRepository.save(w);
                    changed = true; // Zastavica da se nešto promenilo
                    System.out.println("Magacin " + w.getName() + " je sada OFFLINE.");
                }
            }
        }

        // SAMO ako se status promenio, obriši keš liste
        if (changed) {
            self.evictWarehousesCache();
        }
    }

    // Pomoćna metoda za ciljano brisanje
    @CacheEvict(value = "warehouses_paged", allEntries = true)
    public void evictWarehousesCache() {
        // Prazna metoda, služi samo da okine anotaciju
    }
}
