package com.trading.simulator.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.trading.simulator.EventDrivenTradingSystemApplication;
import com.trading.simulator.dto.response.SimulationResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = EventDrivenTradingSystemApplication.class)
@AutoConfigureMockMvc
class SimulationControllerIntegrationTest
{
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCompleteSimulationLifecycle() throws Exception {
        MvcResult createResult = mockMvc
                .perform(
                        post("/simulations")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{}")
                )
                .andExpect(status().isCreated())
                .andReturn();

        String json = createResult
                .getResponse()
                .getContentAsString();

        SimulationResponse response =
                objectMapper.readValue(json, SimulationResponse.class);

        UUID simulationId = response.simulationId();


        // GET simulation
        mockMvc.perform(
                get("/simulations/{simulationId}", simulationId)
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.simulationId").value(simulationId.toString()))
                .andExpect(jsonPath("$.simulationStatus").value("CREATED"));

        // GET all simulations
        mockMvc.perform(
                get("/simulations")
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].simulationId").value(simulationId.toString()));

        // Start simulation
        mockMvc.perform(
                post("/simulations/{simulationId}/start", simulationId)
        )
                .andExpect(status().isNoContent());

        // snapshot
        mockMvc.perform(
                get("/simulations/{simulationId}/snapshot", simulationId)
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.simulationId").value(simulationId.toString()))
                .andExpect(jsonPath("$.simulationStatus").value("RUNNING"));

        // Stop simulation
        mockMvc.perform(
                post("/simulations/{simulationId}/stop", simulationId)
        )
                .andExpect(status().isNoContent());

        // snapshot again
        mockMvc.perform(
                get("/simulations/{simulationId}/snapshot", simulationId)
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.simulationStatus").value("STOPPED"));

        // Delete
        mockMvc.perform(
                delete("/simulations/{simulationId}", simulationId)
        )
                .andExpect(status().isNoContent());

        // Verify delete
        mockMvc.perform(
                get("/simulations/{simulationId}", simulationId)
        )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Simulation Not Found."));
    }

    @Test
    void shouldReturn404WhenSimulationDoesNotExist() throws Exception {
        UUID simulationId = UUID.randomUUID();

        mockMvc.perform(
                get("/simulations/{simulationId}", simulationId)
        )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Simulation Not Found."))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/simulations/" + simulationId.toString()));
    }

    @Test
    void shouldReturn400ForInvalidSimulationId()  throws Exception {
        mockMvc.perform(
                get("/simulations/{simulationId}", "invalid-simulation-id")
        )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Invalid Request"))
                .andExpect(jsonPath("$.message").exists());
    }
}
