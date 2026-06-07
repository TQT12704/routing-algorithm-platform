package com.routing.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.routing.dto.GraphRequest;
import com.routing.model.Edge;
import com.routing.model.Node;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AlgorithmControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testHealthEndpoint() throws Exception {
        mockMvc.perform(get("/api/algorithm/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("Routing Algorithm Platform is running!"));
    }

    @Test
    void testExecuteBellmanFord() throws Exception {
        GraphRequest request = new GraphRequest();
        request.setNodes(Arrays.asList(
            new Node("A", 0, 0),
            new Node("B", 1, 1),
            new Node("C", 2, 2)
        ));
        request.setEdges(Arrays.asList(
            new Edge("A", "B", 4),
            new Edge("A", "C", 2)
        ));
        request.setStartNode("A");
        request.setEndNode("C");
        request.setAlgorithm("bellman-ford");

        mockMvc.perform(post("/api/algorithm/execute")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.algorithmName").value("Bellman-Ford"))
                .andExpect(jsonPath("$.startNode").value("A"))
                .andExpect(jsonPath("$.endNode").value("C"));
    }

    @Test
    void testExecuteFloydWarshall() throws Exception {
        GraphRequest request = new GraphRequest();
        request.setNodes(Arrays.asList(
            new Node("A", 0, 0),
            new Node("B", 1, 1)
        ));
        request.setEdges(Arrays.asList(
            new Edge("A", "B", 5)
        ));
        request.setStartNode("A");
        request.setEndNode("B");
        request.setAlgorithm("floyd-warshall");

        mockMvc.perform(post("/api/algorithm/execute")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.algorithmName").value("Floyd-Warshall"));
    }
}
