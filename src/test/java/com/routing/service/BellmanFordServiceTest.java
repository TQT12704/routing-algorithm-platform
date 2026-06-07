package com.routing.service;

import com.routing.dto.AlgorithmResult;
import com.routing.model.Edge;
import com.routing.model.Graph;
import com.routing.model.Node;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class BellmanFordServiceTest {

    private BellmanFordService bellmanFordService;
    private Graph testGraph;

    @BeforeEach
    void setUp() {
        bellmanFordService = new BellmanFordService();
        
        List<Node> nodes = Arrays.asList(
            new Node("A", 0, 0),
            new Node("B", 1, 1),
            new Node("C", 2, 2)
        );
        
        List<Edge> edges = Arrays.asList(
            new Edge("A", "B", 4),
            new Edge("A", "C", 2),
            new Edge("B", "C", 1)
        );
        
        testGraph = new Graph(nodes, edges);
    }

    @Test
    void testBellmanFordExecution() {
        AlgorithmResult result = bellmanFordService.execute(testGraph, "A", "C");
        
        assertNotNull(result);
        assertEquals("Bellman-Ford", result.getAlgorithmName());
        assertEquals("A", result.getStartNode());
        assertEquals("C", result.getEndNode());
        assertNotNull(result.getSteps());
        assertTrue(result.getSteps().size() > 0);
    }

    @Test
    void testShortestPathCalculation() {
        AlgorithmResult result = bellmanFordService.execute(testGraph, "A", "C");
        
        assertEquals(2, result.getPathCost());
        assertNotNull(result.getShortestPath());
        assertTrue(result.getShortestPath().contains("A"));
        assertTrue(result.getShortestPath().contains("C"));
    }

    @Test
    void testStepsGeneration() {
        AlgorithmResult result = bellmanFordService.execute(testGraph, "A", "B");
        
        assertTrue(result.getSteps().size() > 0);
        assertNotNull(result.getSteps().get(0).getDescription());
        assertNotNull(result.getSteps().get(0).getDistances());
    }
}
