package com.example.Backend.service;

import com.example.Backend.domain.Location;
import com.example.Backend.domain.Vehicle;
import com.example.Backend.domain.VehicleMake;
import com.example.Backend.domain.VehicleModel;
import com.example.Backend.domain.enums.VehicleStatus;
import com.example.Backend.dto.common.RestPageImpl;
import com.example.Backend.dto.vehicle.GetVehicleDTO;
import com.example.Backend.dto.vehicle.UpdateVehicleDTO;
import com.example.Backend.dto.vehicle.VehicleRequestDTO;
import com.example.Backend.repository.LocationRepository;
import com.example.Backend.domain.Location;
import com.example.Backend.repository.VehicleMakeRepository;
import com.example.Backend.repository.VehicleModelRepository;
import com.example.Backend.repository.VehicleRepository;
import com.example.Backend.service.interfaces.IFileStorageService;
import com.example.Backend.service.interfaces.IVehicleService;
import org.springframework.cache.annotation.Caching;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VehicleService implements IVehicleService {

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private VehicleModelRepository vehicleModelRepository;

    @Autowired
    private VehicleMakeRepository vehicleMakeRepository;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private IFileStorageService fileStorageService;

    @Autowired
    @Lazy
    private VehicleService self;

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "vehicles", key = "#id")
    public GetVehicleDTO getVehicleById(Long id) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Vehicle not found"));

        GetVehicleDTO getVehicleDTO = new GetVehicleDTO();

        getVehicleDTO.setId(vehicle.getId());
        getVehicleDTO.setVehicleStatus(vehicle.getVehicleStatus());
        getVehicleDTO.setCurrentLatitude(vehicle.getCurrentLatitude());
        getVehicleDTO.setCurrentLongitude(vehicle.getCurrentLongitude());
        getVehicleDTO.setMaxWeight(vehicle.getMaxWeight());
        getVehicleDTO.setLicensePlate(vehicle.getLicensePlate());
        getVehicleDTO.setModel(vehicle.getModel());
        getVehicleDTO.setLastHeartbeat(vehicle.getLastHeartbeat());
        getVehicleDTO.setIsOnline(vehicle.getIsOnline());
        getVehicleDTO.setStatusNote(vehicle.getStatusNote());

        if (vehicle.getPictures() != null && !vehicle.getPictures().isEmpty()) {
            List<String> urls = vehicle.getPictures().stream()
                    .filter(fileName -> isImageFile(fileName))
                    .map(fileStorageService::getFileUrl)
                    .collect(Collectors.toList());
            getVehicleDTO.setPictures(urls);
        } else {
            getVehicleDTO.setPictures(null);
        }

        return getVehicleDTO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @Caching(evict = {
            @CacheEvict(value = "vehicles", key = "#id"),
            @CacheEvict(value = "vehiclesFirstPages", allEntries = true)
    })
    public GetVehicleDTO updateVehicle(Long id, UpdateVehicleDTO dto) throws IOException {

        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Vehicle not found"));

        if (dto.getLicensePlate() != null && !dto.getLicensePlate().isEmpty()) {
            vehicle.setLicensePlate(dto.getLicensePlate());
        }
        if (dto.getMaxWeight() != null) {
            vehicle.setMaxWeight(dto.getMaxWeight());
        }

        if (dto.getModelId() != null) {
            VehicleModel model = vehicleModelRepository.findById(dto.getModelId())
                    .orElseThrow(() -> new EntityNotFoundException("Model not found"));
            vehicle.setModel(model);
        }

        List<String> finalPictureList = new ArrayList<>();

        if (dto.getRetainedImages() != null) {
            for (String url : dto.getRetainedImages()) {
                String fileName = extractFileNameFromUrl(url);
                if (fileName != null) {
                    finalPictureList.add(fileName);
                }
            }
        }

        if (dto.getImages() != null) {
            for (MultipartFile file : dto.getImages()) {
                if (!file.isEmpty()) {
                    String fileName = fileStorageService.storeFile(file);
                    finalPictureList.add(fileName);
                }
            }
        }

        vehicle.setPictures(finalPictureList);

        Vehicle savedVehicle = vehicleRepository.save(vehicle);

        return mapToDTO(savedVehicle);
    }

    private String extractFileNameFromUrl(String url) {
        if (url == null || url.isEmpty()) return null;

        int lastSlashIndex = url.lastIndexOf('/');
        if (lastSlashIndex != -1 && lastSlashIndex < url.length() - 1) {
            return url.substring(lastSlashIndex + 1);
        }
        return url;
    }

    private GetVehicleDTO mapToDTO(Vehicle vehicle) {
        GetVehicleDTO dto = new GetVehicleDTO();

        dto.setId(vehicle.getId());
        dto.setLicensePlate(vehicle.getLicensePlate());
        dto.setModel(vehicle.getModel());
        dto.setMaxWeight(vehicle.getMaxWeight());

        dto.setCurrentLatitude(vehicle.getCurrentLatitude());
        dto.setCurrentLongitude(vehicle.getCurrentLongitude());
        dto.setLastHeartbeat(vehicle.getLastHeartbeat());
        dto.setVehicleStatus(vehicle.getVehicleStatus());
        dto.setIsOnline(vehicle.getIsOnline());
        dto.setStatusNote(vehicle.getStatusNote());

        if (vehicle.getPictures() != null && !vehicle.getPictures().isEmpty()) {
            List<String> urls = vehicle.getPictures().stream()
                    .map(fileName -> fileStorageService.getFileUrl(fileName))
                    .collect(Collectors.toList());
            dto.setPictures(urls);
        } else {
            dto.setPictures(new ArrayList<>());
        }

        return dto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = {"vehicles", "vehiclesFirstPages"}, allEntries = true)
    public Vehicle createVehicle(VehicleRequestDTO dto) throws IOException {
        Vehicle vehicle = new Vehicle();

        vehicle.setLicensePlate(dto.getLicensePlate());
        vehicle.setMaxWeight(dto.getMaxWeight());

        VehicleModel model = vehicleModelRepository.findById(dto.getModelId())
                .orElseThrow(() -> new RuntimeException("Model not found"));
        vehicle.setModel(model);

        List<String> storedAgencyPictureNames = new ArrayList<>();
        if (dto.getImages() != null && dto.getImages().length > 0) {
            for (MultipartFile file : dto.getImages()) {
                String fileName = fileStorageService.storeFile(file);
                storedAgencyPictureNames.add(fileName);
            }
            vehicle.setPictures(storedAgencyPictureNames);
        }

        vehicle.setVehicleStatus(VehicleStatus.AVAILABLE);
        vehicle.setIsOnline(false);

        Location randomLoc = locationRepository.findRandomLocation();
        if (randomLoc != null) {
            vehicle.setCurrentLatitude(randomLoc.getLatitude());
            vehicle.setCurrentLongitude(randomLoc.getLongitude());
        } else {
            vehicle.setCurrentLatitude(44.7866);
            vehicle.setCurrentLongitude(20.4489);
        }

        return vehicleRepository.save(vehicle);
    }
//
//    @Override
//    @Transactional(readOnly = true)
//    @Cacheable(
//            value = "vehiclesFirstPages",
//            key = "#pageable.pageNumber",
//            condition = "#pageable.pageNumber <= 1 and (#query == null or #query.isBlank())"
//    )
//    public Page<GetVehicleDTO> searchVehicles(String query, Pageable pageable) {
//        Page<Vehicle> vehiclePage;
//
//        if (query == null || query.isBlank()) {
//            vehiclePage = vehicleRepository.findAll(pageable);
//        } else {
//            vehiclePage = vehicleRepository.searchByQuery(query, pageable);
//        }
//        return vehiclePage.map(this::mapToDTO);
//    }

//    @Override
//    @Transactional(readOnly = true)
//    public Page<GetVehicleDTO> searchVehicles(String query, Pageable pageable) {
//        if (query != null && !query.isBlank()) {
//            return vehicleRepository.searchByQuery(query, pageable).map(this::mapToDTO);
//        }
//
//        return getAllVehiclesPaged(pageable);
//    }
//
//    @Cacheable(
//            value = "vehicles_paged",
//            key = "'page_' + #pageable.pageNumber + '_size_' + #pageable.pageSize",
//            condition = "#pageable.pageNumber <= 1"
//    )
//    public Page<GetVehicleDTO> getAllVehiclesPaged(Pageable pageable) {
//        return vehicleRepository.findAll(pageable).map(this::mapToDTO);
//    }

    @Override
    @Transactional(readOnly = true)
    public Page<GetVehicleDTO> searchVehicles(String query, Pageable pageable) {
        if (query != null && !query.isBlank()) {
            return vehicleRepository.searchByQuery(query, pageable).map(this::mapToDTO);
        }

        return self.getAllVehiclesPaged(pageable);
    }

    @Cacheable(
            value = "vehicles_paged",
            key = "'page_' + #pageable.pageNumber + '_size_' + #pageable.pageSize",
            condition = "#pageable.pageNumber <= 1"
    )
    public Page<GetVehicleDTO> getAllVehiclesPaged(Pageable pageable) {
        Page<Vehicle> vehiclePage = vehicleRepository.findAll(pageable);

        List<GetVehicleDTO> dtos = vehiclePage.getContent().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());

        return new RestPageImpl<>(dtos, pageable, vehiclePage.getTotalElements());
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "vehicles", key = "#id"),
            @CacheEvict(value = "vehiclesFirstPages", allEntries = true)
    })
    public void deleteVehicle(Long id) {
        vehicleRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable("vehicleMakes")
    public List<VehicleMake> getAllMakes() {
        return vehicleMakeRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "vehicleModels", key = "#makeId")
    public List<VehicleModel> getModelsByMake(Long makeId) {
        return vehicleModelRepository.findAllByMakeId(makeId);
    }

    private boolean isImageFile(String fileName) {
        if (fileName == null) return false;
        String lowerName = fileName.toLowerCase();
        return lowerName.endsWith(".jpg") ||
                lowerName.endsWith(".jpeg") ||
                lowerName.endsWith(".png") ||
                lowerName.endsWith(".webp");
    }

    @Scheduled(fixedRate = 30000) // Provera na svakih 30 sekundi
    @Override
    @Transactional
    @CacheEvict(value = {"vehicles", "vehiclesFirstPages"}, allEntries = true)
    public void checkVehicleStatus() {

        LocalDateTime threshold = LocalDateTime.now().minusSeconds(60);
        List<Vehicle> vehicles = vehicleRepository.findByIsOnlineTrue();

        for (Vehicle v : vehicles) {

            if (v.getLastHeartbeat() != null && v.getLastHeartbeat().isBefore(threshold)) {

                if (Boolean.TRUE.equals(v.getIsOnline())) {
                    v.setIsOnline(false);
                    vehicleRepository.save(v);
                }
            }
        }
    }
}