package com.routing.service;

import com.routing.dto.AlgorithmResult;
import com.routing.dto.AlgorithmStep;
import com.routing.model.Graph;
import com.routing.model.Node;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class FloydWarshallService {
    
    public AlgorithmResult execute(Graph graph, String startNode, String endNode) {
        long startTime = System.currentTimeMillis();
        
        List<AlgorithmStep> steps = new ArrayList<>();
        List<Node> nodes = graph.getNodes();
        int n = nodes.size();
        
        // Map node ID to index
        Map<String, Integer> nodeIndex = new HashMap<>();
        Map<Integer, String> indexNode = new HashMap<>();
        for (int i = 0; i < n; i++) {
            nodeIndex.put(nodes.get(i).getId(), i);
            indexNode.put(i, nodes.get(i).getId());
        }
        
        // Khởi tạo ma trận khoảng cách và previous
        int[][] dist = new int[n][n];
        Integer[][] prev = new Integer[n][n];
        
        // Khởi tạo giá trị ban đầu
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i == j) {
                    dist[i][j] = 0;
                } else {
                    dist[i][j] = Integer.MAX_VALUE / 2; // Tránh overflow
                }
                prev[i][j] = null;
            }
        }
        
        // Thêm các cạnh có sẵn
        for (var edge : graph.getEdges()) {
            int from = nodeIndex.get(edge.getFrom());
            int to = nodeIndex.get(edge.getTo());
            dist[from][to] = edge.getWeight();
            prev[from][to] = from;
        }
        
        // Bước 0: Khởi tạo
        steps.add(AlgorithmStep.builder()
                .stepNumber(0)
                .description("Khởi tạo ma trận khoảng cách với các cạnh trực tiếp")
                .distances(convertToDistanceMap(dist, indexNode, nodeIndex.get(startNode)))
                .previous(convertToPreviousMap(prev, indexNode, nodeIndex.get(startNode)))
                .status(createInitialStatus(nodes))
                .build());
        
        // Thuật toán Floyd-Warshall chính
        for (int k = 0; k < n; k++) {
            String viaNode = indexNode.get(k);
            
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    if (dist[i][k] + dist[k][j] < dist[i][j]) {
                        dist[i][j] = dist[i][k] + dist[k][j];
                        prev[i][j] = prev[k][j];
                        
                        String fromNode = indexNode.get(i);
                        String toNode = indexNode.get(j);
                        
                        steps.add(AlgorithmStep.builder()
                                .stepNumber(steps.size())
                                .description(String.format("Qua đỉnh %s: dist[%s][%s] = min(%d, %d + %d) = %d",
                                        viaNode, fromNode, toNode, 
                                        dist[i][j] + dist[i][k] - dist[k][j], 
                                        dist[i][k], dist[k][j], dist[i][j]))
                                .distances(convertToDistanceMap(dist, indexNode, nodeIndex.get(startNode)))
                                .previous(convertToPreviousMap(prev, indexNode, nodeIndex.get(startNode)))
                                .status(createStatus(nodes, viaNode))
                                .currentNode(viaNode)
                                .build());
                    }
                }
            }
        }
        
        // Tìm đường đi ngắn nhất từ start đến end
        int startIdx = nodeIndex.get(startNode);
        int endIdx = nodeIndex.get(endNode);
        
        List<String> shortestPath = reconstructPath(prev, startIdx, endIdx, indexNode);
        int pathCost = dist[startIdx][endIdx];
        
        long executionTime = System.currentTimeMillis() - startTime;
        
        return AlgorithmResult.builder()
                .algorithmName("Floyd-Warshall")
                .startNode(startNode)
                .endNode(endNode)
                .steps(steps)
                .finalDistances(convertToDistanceMap(dist, indexNode, startIdx))
                .finalPrevious(convertToPreviousMap(prev, indexNode, startIdx))
                .shortestPath(shortestPath)
                .pathCost(pathCost == Integer.MAX_VALUE / 2 ? Integer.MAX_VALUE : pathCost)
                .executionTimeMs(executionTime)
                .build();
    }
    
    private Map<String, Integer> convertToDistanceMap(int[][] dist, Map<Integer, String> indexNode, int startIdx) {
        Map<String, Integer> result = new HashMap<>();
        for (int i = 0; i < dist.length; i++) {
            String nodeId = indexNode.get(i);
            int distance = dist[startIdx][i];
            result.put(nodeId, distance == Integer.MAX_VALUE / 2 ? Integer.MAX_VALUE : distance);
        }
        return result;
    }
    
    private Map<String, String> convertToPreviousMap(Integer[][] prev, Map<Integer, String> indexNode, int startIdx) {
        Map<String, String> result = new HashMap<>();
        for (int i = 0; i < prev.length; i++) {
            String nodeId = indexNode.get(i);
            if (prev[startIdx][i] != null) {
                result.put(nodeId, indexNode.get(prev[startIdx][i]));
            } else {
                result.put(nodeId, null);
            }
        }
        return result;
    }
    
    private Map<String, String> createInitialStatus(List<Node> nodes) {
        Map<String, String> status = new HashMap<>();
        for (Node node : nodes) {
            status.put(node.getId(), "unvisited");
        }
        return status;
    }
    
    private Map<String, String> createStatus(List<Node> nodes, String currentNode) {
        Map<String, String> status = new HashMap<>();
        for (Node node : nodes) {
            if (node.getId().equals(currentNode)) {
                status.put(node.getId(), "processing");
            } else {
                status.put(node.getId(), "visited");
            }
        }
        return status;
    }
    
    private List<String> reconstructPath(Integer[][] prev, int start, int end, Map<Integer, String> indexNode) {
        if (prev[start][end] == null) {
            return new ArrayList<>();
        }
        
        List<String> path = new ArrayList<>();
        int current = end;
        
        while (current != start) {
            path.add(0, indexNode.get(current));
            if (prev[start][current] == null) {
                return new ArrayList<>();
            }
            current = prev[start][current];
        }
        
        path.add(0, indexNode.get(start));
        return path;
    }
}
