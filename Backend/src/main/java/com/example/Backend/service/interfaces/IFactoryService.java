package com.example.Backend.service.interfaces;

import com.example.Backend.domain.Factory;
import com.example.Backend.dto.factory.FactoryOptionDTO;
import com.example.Backend.dto.factory.FactoryRequestDTO;
import com.example.Backend.dto.factory.FactoryResponseDTO;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Set;

public interface IFactoryService {
    Set<Factory> getByIds(Set<Long> id);
    List<FactoryOptionDTO> searchFactories(String query, int limit);
    FactoryResponseDTO create(FactoryRequestDTO dto);
    FactoryResponseDTO getById(Long id);
    Page<FactoryResponseDTO> getFactories(int page, int size, String search);
    FactoryResponseDTO update(Long id, FactoryRequestDTO dto);
    void delete(Long id);
}
