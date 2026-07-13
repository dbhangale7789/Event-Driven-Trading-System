package com.trading.simulator.controller;

import com.trading.simulator.dto.request.CreateSimulationRequest;
import com.trading.simulator.dto.response.SimulationResponse;
import com.trading.simulator.dto.response.SimulationSnapshotResponse;
import com.trading.simulator.exception.SimulationNotFoundException;
import com.trading.simulator.service.SimulationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Simulation API")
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

    @GetMapping("/{simulationId}/snapshot")
    public ResponseEntity<SimulationSnapshotResponse> getSimulationSnapshot(@PathVariable UUID simulationId) {
        SimulationSnapshotResponse response = simulationService.getSimulationSnapshot(simulationId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<SimulationResponse> createSimulation(
            @Valid
            @RequestBody CreateSimulationRequest request
    ) {
        SimulationResponse response = simulationService.createSimulation(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/{simulationId}/start")
    public ResponseEntity<Void> startSimulation(@PathVariable UUID simulationId) {
        boolean started = simulationService.startSimulation(simulationId);

        if (!started) {
            throw new SimulationNotFoundException(simulationId);
        }

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{simulationId}/stop")
    public ResponseEntity<Void> stopSimulation(@PathVariable UUID simulationId) {
        boolean stopped = simulationService.stopSimulation(simulationId);

        if (!stopped) {
            throw new SimulationNotFoundException(simulationId);
        }

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{simulationId}")
    public ResponseEntity<Void> deleteSimulation(@PathVariable UUID simulationId) {
        boolean deleted = simulationService.deleteSimulation(simulationId);

        if (!deleted) {
            throw new SimulationNotFoundException(simulationId);
        }

        return ResponseEntity.noContent().build();
    }
}
