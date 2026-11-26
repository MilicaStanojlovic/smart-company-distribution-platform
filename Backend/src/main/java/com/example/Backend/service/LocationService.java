package com.example.Backend.service;

import com.example.Backend.domain.Location;
import com.example.Backend.dto.location.LocationDTO;
import com.example.Backend.repository.LocationRepository;
import com.example.Backend.service.interfaces.ILocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class LocationService implements ILocationService {

    @Autowired
    private LocationRepository locationRepository;

    @Override
    @Cacheable("locations")
    public List<LocationDTO> getAllLocations() {
        List<Location> locations = locationRepository.findAll();
        List<LocationDTO> dtos = new ArrayList<>();

        for (Location loc : locations) {
            LocationDTO dto = new LocationDTO();
            dto.setId(loc.getId());
            dto.setCountry(loc.getCountry());
            dto.setCity(loc.getCity());
            dto.setLatitude(loc.getLatitude());
            dto.setLongitude(loc.getLongitude());
            dtos.add(dto);
        }
        return dtos;
    }
}
