package com.example.Backend.service.interfaces;

import com.example.Backend.domain.Warehouse;
import com.example.Backend.dto.warehouse.GetWarehouseDTO;
import com.example.Backend.dto.warehouse.TemperatureGraphDataDTO;
import com.example.Backend.dto.warehouse.WarehouseCreateUpdateDTO;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IWarehouseService {
    GetWarehouseDTO createWarehouse(WarehouseCreateUpdateDTO dto);
    GetWarehouseDTO updateWarehouse(Long id, WarehouseCreateUpdateDTO dto);
    void deleteWarehouse(Long id);
    GetWarehouseDTO getWarehouse(Long id);
    Page<GetWarehouseDTO> searchWarehouses(String search,
                                          /* String country,
                                           String city,*/
                                           int page,
                                           int size);
    void checkWarehouseStatus();
}
