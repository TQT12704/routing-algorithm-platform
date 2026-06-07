package com.routing.service;

import com.routing.dto.AlgorithmResult;
import com.routing.dto.AlgorithmStep;
import com.routing.model.Edge;
import com.routing.model.Graph;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class BellmanFordService {
    
    public AlgorithmResult execute(Graph graph, String startNode, String endNode) {
        long startTime = System.currentTimeMillis();
        
        List<AlgorithmStep> steps = new ArrayList<>();
        Map<String, Integer> distances = new HashMap<>();
        Map<String, String> previous = new HashMap<>();
        Map<String, String> status = new HashMap<>();
        
        // Khởi tạo
        for (var node : graph.getNodes()) {
            distances.put(node.getId(), Integer.MAX_VALUE);
            previous.put(node.getId(), null);
            status.put(node.getId(), "unvisited");
        }
        distances.put(startNode, 0);
        
        // Bước 0: Khởi tạo
        steps.add(AlgorithmStep.builder()
                .stepNumber(0)
                .description("Khởi tạo: dist[" + startNode + "] = 0, dist[others] = ∞")
                .distances(new HashMap<>(distances))
                .previous(new HashMap<>(previous))
                .status(new HashMap<>(status))
                .currentNode(startNode)
                .build());
        
        int n = graph.getNodes().size();
        
        // Lặp n-1 lần
        for (int i = 0; i < n - 1; i++) {
            boolean updated = false;
            
            for (Edge edge : graph.getEdges()) {
                String u = edge.getFrom();
                String v = edge.getTo();
                int weight = edge.getWeight();
                
                if (distances.get(u) != Integer.MAX_VALUE && 
                    distances.get(u) + weight < distances.get(v)) {
                    
                    distances.put(v, distances.get(u) + weight);
                    previous.put(v, u);
                    status.put(v, "processing");
                    updated = true;
                    
                    steps.add(AlgorithmStep.builder()
                            .stepNumber(steps.size())
                            .description(String.format("Iteration %d: Relaxing edge %s→%s (weight=%d). " +
                                    "dist[%s] = dist[%s] + %d = %d", 
                                    i + 1, u, v, weight, v, u, weight, distances.get(v)))
                            .distances(new HashMap<>(distances))
                            .previous(new HashMap<>(previous))
                            .status(new HashMap<>(status))
                            .currentNode(v)
                            .edgeProcessing(u + "->" + v)
                            .build());
                    
                    status.put(v, "visited");
                }
            }
            
            if (!updated) {
                steps.add(AlgorithmStep.builder()
                        .stepNumber(steps.size())
                        .description("Iteration " + (i + 1) + ": Không có cạnh nào được cập nhật. Thuật toán kết thúc sớm.")
                        .distances(new HashMap<>(distances))
                        .previous(new HashMap<>(previous))
                        .status(new HashMap<>(status))
                        .build());
                break;
            }
        }
        
        // Kiểm tra chu trình âm
        for (Edge edge : graph.getEdges()) {
            String u = edge.getFrom();
            String v = edge.getTo();
            int weight = edge.getWeight();
            
            if (distances.get(u) != Integer.MAX_VALUE && 
                distances.get(u) + weight < distances.get(v)) {
                steps.add(AlgorithmStep.builder()
                        .stepNumber(steps.size())
                        .description("⚠️ Phát hiện chu trình âm! Đồ thị chứa chu trình có tổng trọng số âm.")
                        .distances(new HashMap<>(distances))
                        .previous(new HashMap<>(previous))
                        .status(new HashMap<>(status))
                        .edgeProcessing(u + "->" + v)
                        .build());
                break;
            }
        }
        
        // Tìm đường đi ngắn nhất
        List<String> shortestPath = reconstructPath(previous, startNode, endNode);
        int pathCost = distances.getOrDefault(endNode, Integer.MAX_VALUE);
        
        long executionTime = System.currentTimeMillis() - startTime;
        
        return AlgorithmResult.builder()
                .algorithmName("Bellman-Ford")
                .startNode(startNode)
                .endNode(endNode)
                .steps(steps)
                .finalDistances(distances)
                .finalPrevious(previous)
                .shortestPath(shortestPath)
                .pathCost(pathCost)
                .executionTimeMs(executionTime)
                .build();
    }
    
    private List<String> reconstructPath(Map<String, String> previous, String start, String end) {
        List<String> path = new ArrayList<>();
        String current = end;
        
        while (current != null) {
            path.add(0, current);
            if (current.equals(start)) {
                break;
            }
            current = previous.get(current);
        }
        
        return path.size() > 1 ? path : new ArrayList<>();
    }
}
