package com.example.Backend.rabbit;

import com.example.Backend.dto.warehouse.WarehouseSectorTelemetryDTO;
import com.example.Backend.service.SimulationService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class WarehouseTelemetryListener {
    @Autowired
    private SimulationService simulationService;

    @RabbitListener(queues = "warehouse.telemetry")
    public void receiveWarehouseTelemetry(WarehouseSectorTelemetryDTO dto) {

        System.out.println("Rabbit received warehouse telemetry");

        simulationService.processWarehouseTelemetry(dto);
    }
}