package com.example.Backend.controller;

import com.example.Backend.domain.Location;
import com.example.Backend.dto.location.LocationDTO;
import com.example.Backend.service.LocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/locations")
@CrossOrigin(origins = "*")
public class LocationController {

    @Autowired
    private LocationService locationService;

    @GetMapping(produces = "application/json")
    public List<LocationDTO> getLocations() {
        return locationService.getAllLocations();
    }
}