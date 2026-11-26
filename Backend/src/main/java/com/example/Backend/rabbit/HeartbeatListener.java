package com.example.Backend.rabbit;

import com.example.Backend.dto.heartbeat.HeartbeatDTO;
import com.example.Backend.service.SimulationService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class HeartbeatListener {

    private final SimulationService simulationService;

    public HeartbeatListener(SimulationService simulationService) {
        this.simulationService = simulationService;
    }

    @RabbitListener(queues = "heartbeat")
    public void receiveHeartbeat(HeartbeatDTO dto) {

        System.out.println("Rabbit received heartbeat");

        simulationService.processHeartbeat(dto);
    }
}