package com.example.Backend.rabbit;
import com.example.Backend.dto.factory.FactoryProductionDTO;
import com.example.Backend.service.SimulationService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class FactoryProductionListener {
    private final SimulationService simulationService;

    public FactoryProductionListener(SimulationService simulationService) {
        this.simulationService = simulationService;
    }

    @RabbitListener(queues = "factory.production")
    public void receiveProduction(FactoryProductionDTO dto) {

        System.out.println("Rabbit received factory production");

        simulationService.processProduction(dto);
    }

}
