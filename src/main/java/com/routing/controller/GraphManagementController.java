package com.routing.controller;

import com.routing.dto.GraphRequest;
import com.routing.model.Graph;
import com.routing.service.GraphManagementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@RestController
@RequestMapping("/api/graph")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class GraphManagementController {

    private final GraphManagementService graphManagementService;

    /**
     * Thêm hoặc cập nhật cạnh
     * POST /api/graph/edge
     */
    @PostMapping("/edge")
    public ResponseEntity<Map<String, Object>> addOrUpdateEdge(@RequestBody Map<String, Object> request) {
        try {
            Graph currentGraph = extractGraphFromRequest(request);
            String from = (String) request.get("from");
            String to = (String) request.get("to");
            int weight = (int) request.get("weight");

            Graph updatedGraph = graphManagementService.addEdge(currentGraph, from, to, weight);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Đã thêm/cập nhật cạnh " + from + "-" + to);
            response.put("graph", updatedGraph);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * Xóa cạnh
     * DELETE /api/graph/edge
     */
    @DeleteMapping("/edge")
    public ResponseEntity<Map<String, Object>> removeEdge(@RequestBody Map<String, Object> request) {
        try {
            Graph currentGraph = extractGraphFromRequest(request);
            String from = (String) request.get("from");
            String to = (String) request.get("to");

            Graph updatedGraph = graphManagementService.removeEdge(currentGraph, from, to);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Đã xóa cạnh " + from + "-" + to);
            response.put("graph", updatedGraph);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * Thêm node ngẫu nhiên
     * POST /api/graph/node/random
     */
    @PostMapping("/node/random")
    public ResponseEntity<Map<String, Object>> addRandomNode(@RequestBody Map<String, Object> request) {
        try {
            Graph currentGraph = extractGraphFromRequest(request);

            // Generate new node ID
            String nodeId = graphManagementService.generateNodeId(currentGraph);

            // Random position
            Random random = new Random();
            double x = 100 + random.nextDouble() * 500;
            double y = 100 + random.nextDouble() * 200;

            Graph updatedGraph = graphManagementService.addNode(currentGraph, nodeId, x, y);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Đã thêm node " + nodeId);
            response.put("graph", updatedGraph);
            response.put("newNodeId", nodeId);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * Load template đồ thị
     * GET /api/graph/template/{name}
     */
    @GetMapping("/template/{name}")
    public ResponseEntity<Map<String, Object>> loadTemplate(@PathVariable String name) {
        try {
            Graph templateGraph = graphManagementService.loadTemplate(name);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Đã load template " + name);
            response.put("graph", templateGraph);
            response.put("templateName", name);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * Validate đồ thị
     * POST /api/graph/validate
     */
    @PostMapping("/validate")
    public ResponseEntity<Map<String, Object>> validateGraph(@RequestBody GraphRequest request) {
        try {
            Graph graph = new Graph(request.getNodes(), request.getEdges());
            boolean isValid = graphManagementService.validateGraph(graph);

            Map<String, Object> response = new HashMap<>();
            response.put("valid", isValid);
            response.put("nodeCount", graph.getNodes().size());
            response.put("edgeCount", graph.getEdges().size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "valid", false,
                    "error", e.getMessage()
            ));
        }
    }

    /**
     * Danh sách templates có sẵn
     * GET /api/graph/templates
     */
    @GetMapping("/templates")
    public ResponseEntity<Map<String, Object>> listTemplates() {
        Map<String, Object> response = new HashMap<>();
        response.put("templates", new String[]{
                "simple",
                "complex",
                "negative",
                "complete"
        });
        response.put("descriptions", Map.of(
                "simple", "Đồ thị đơn giản (6 nodes)",
                "complex", "Đồ thị phức tạp (10 nodes)",
                "negative", "Đồ thị có trọng số âm",
                "complete", "Đồ thị đầy đủ (5 nodes)"
        ));

        return ResponseEntity.ok(response);
    }

    /**
     * Helper method to extract Graph from request
     */
    private Graph extractGraphFromRequest(Map<String, Object> request) {
        GraphRequest graphRequest = new GraphRequest();
        // You'll need to properly parse the nodes and edges from the request map
        // This is a simplified version
        return new Graph(graphRequest.getNodes(), graphRequest.getEdges());
    }
}
