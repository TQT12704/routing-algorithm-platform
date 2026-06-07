package com.routing.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Graph {
    private List<Node> nodes;
    private List<Edge> edges;
    private Map<String, Map<String, Integer>> adjacencyList;
    
    public Graph(List<Node> nodes, List<Edge> edges) {
        this.nodes = nodes;
        this.edges = edges;
        this.adjacencyList = new HashMap<>();
        buildAdjacencyList();
    }
    
    private void buildAdjacencyList() {
        // Khởi tạo danh sách kề cho tất cả các node
        for (Node node : nodes) {
            adjacencyList.put(node.getId(), new HashMap<>());
        }
        
        // Thêm các cạnh vào danh sách kề
        for (Edge edge : edges) {
            adjacencyList.get(edge.getFrom()).put(edge.getTo(), edge.getWeight());
        }
    }
    
    public Set<String> getNeighbors(String nodeId) {
        return adjacencyList.getOrDefault(nodeId, new HashMap<>()).keySet();
    }
    
    public Integer getWeight(String from, String to) {
        return adjacencyList.getOrDefault(from, new HashMap<>()).get(to);
    }
}
