package com.example.Backend.rabbit;

import com.example.Backend.dto.vehicle.TelemetryDTO;
import com.example.Backend.service.SimulationService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class VehicleTelemetryListener {

    private final SimulationService simulationService;

    public VehicleTelemetryListener(
            SimulationService simulationService) {
        this.simulationService = simulationService;
    }

    @RabbitListener(queues = "vehicle.telemetry")
    public void receiveTelemetry(TelemetryDTO dto) {

        System.out.println("Rabbit vehicle telemetry");

        simulationService.processTelemetry(dto);
    }
}