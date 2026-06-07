package com.routing.controller;

import com.routing.dto.AlgorithmResult;
import com.routing.dto.GraphRequest;
import com.routing.model.Graph;
import com.routing.service.BellmanFordService;
import com.routing.service.DijkstraService;
import com.routing.service.FloydWarshallService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/algorithm")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class AlgorithmController {
    private DijkstraService dijkstraService;
    private final BellmanFordService bellmanFordService;
    private final FloydWarshallService floydWarshallService;

    @PostMapping("/execute")
    public ResponseEntity<AlgorithmResult> executeAlgorithm(@RequestBody GraphRequest request) {
        Graph graph = new Graph(request.getNodes(), request.getEdges());
        AlgorithmResult result;

        switch (request.getAlgorithm().toLowerCase()) {
            case "bellman-ford":
                result = bellmanFordService.execute(graph, request.getStartNode(), request.getEndNode());
                break;
            case "floyd-warshall":
                result = floydWarshallService.execute(graph, request.getStartNode(), request.getEndNode());
                break;
            case "dijkstra":
                result = dijkstraService.execute(graph, request.getStartNode(), request.getEndNode());
                break;
            default:
                return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Routing Algorithm Platform is running!");
    }
}
