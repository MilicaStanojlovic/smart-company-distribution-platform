package com.example.Backend.service.interfaces;

import com.example.Backend.domain.Location;
import com.example.Backend.dto.location.LocationDTO;

import java.util.List;

public interface ILocationService {
    List<LocationDTO> getAllLocations();
}
