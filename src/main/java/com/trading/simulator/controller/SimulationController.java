package com.trading.simulator.controller;

import com.trading.simulator.dto.request.CreateSimulationRequest;
import com.trading.simulator.dto.response.SimulationResponse;
import com.trading.simulator.service.SimulationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/simulations")
public class SimulationController
{
    private final SimulationService simulationService;

    public SimulationController(SimulationService simulationService) {
        this.simulationService = simulationService;
    }

    @GetMapping
    public ResponseEntity<List<SimulationResponse>> getSimulations() {
        List<SimulationResponse> response = simulationService.getSimulations();
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/{simulationId}")
    public ResponseEntity<SimulationResponse> getSimulation(@PathVariable UUID simulationId) {
        SimulationResponse response = simulationService.getSimulation(simulationId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<SimulationResponse> createSimulation(
            @Valid
            @RequestBody CreateSimulationRequest request
    )
    {
        SimulationResponse response = simulationService.createSimulation(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
