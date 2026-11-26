package com.example.Backend.mapper;

import com.example.Backend.domain.Factory;
import com.example.Backend.domain.Location;
import com.example.Backend.dto.factory.FactoryRequestDTO;
import com.example.Backend.dto.factory.FactoryResponseDTO;
import com.example.Backend.dto.location.LocationDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface FactoryMapper {

    @Mapping(target = "id", ignore = true)
    Factory toEntity(FactoryRequestDTO dto);

    @Mapping(target = "location", source = "location")
    @Mapping(target = "isOnline", source = "isOnline")
    FactoryResponseDTO toDto(Factory factory);

    LocationDTO toDto(Location location);



}
