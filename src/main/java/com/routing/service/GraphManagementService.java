package com.routing.service;

import com.routing.model.Edge;
import com.routing.model.Graph;
import com.routing.model.Node;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class GraphManagementService {

    /**
     * Thêm cạnh mới vào đồ thị
     */
    public Graph addEdge(Graph graph, String from, String to, int weight) {
        // Validate nodes exist
        boolean fromExists = graph.getNodes().stream().anyMatch(n -> n.getId().equals(from));
        boolean toExists = graph.getNodes().stream().anyMatch(n -> n.getId().equals(to));

        if (!fromExists || !toExists) {
            throw new IllegalArgumentException("Node không tồn tại trong đồ thị");
        }

        // Check if edge already exists
        boolean edgeExists = graph.getEdges().stream()
                .anyMatch(e -> (e.getFrom().equals(from) && e.getTo().equals(to)) ||
                        (e.getFrom().equals(to) && e.getTo().equals(from)));

        List<Edge> newEdges = new ArrayList<>(graph.getEdges());

        if (edgeExists) {
            // Update existing edge
            for (int i = 0; i < newEdges.size(); i++) {
                Edge e = newEdges.get(i);
                if ((e.getFrom().equals(from) && e.getTo().equals(to)) ||
                        (e.getFrom().equals(to) && e.getTo().equals(from))) {
                    newEdges.set(i, new Edge(from, to, weight));
                    break;
                }
            }
        } else {
            // Add new edge
            newEdges.add(new Edge(from, to, weight));
        }

        return new Graph(graph.getNodes(), newEdges);
    }

    /**
     * Xóa cạnh khỏi đồ thị
     */
    public Graph removeEdge(Graph graph, String from, String to) {
        List<Edge> newEdges = new ArrayList<>();

        for (Edge edge : graph.getEdges()) {
            boolean isTargetEdge = (edge.getFrom().equals(from) && edge.getTo().equals(to)) ||
                    (edge.getFrom().equals(to) && edge.getTo().equals(from));

            if (!isTargetEdge) {
                newEdges.add(edge);
            }
        }

        if (newEdges.size() == graph.getEdges().size()) {
            throw new IllegalArgumentException("Cạnh không tồn tại trong đồ thị");
        }

        return new Graph(graph.getNodes(), newEdges);
    }

    /**
     * Thêm node mới vào đồ thị
     */
    public Graph addNode(Graph graph, String nodeId, double x, double y) {
        // Check if node already exists
        boolean nodeExists = graph.getNodes().stream()
                .anyMatch(n -> n.getId().equals(nodeId));

        if (nodeExists) {
            throw new IllegalArgumentException("Node đã tồn tại trong đồ thị");
        }

        List<Node> newNodes = new ArrayList<>(graph.getNodes());
        newNodes.add(new Node(nodeId, x, y));

        return new Graph(newNodes, graph.getEdges());
    }

    /**
     * Tạo node ID tự động (A-Z)
     */
    public String generateNodeId(Graph graph) {
        Set<String> existingIds = new HashSet<>();
        graph.getNodes().forEach(n -> existingIds.add(n.getId()));

        for (char c = 'A'; c <= 'Z'; c++) {
            String id = String.valueOf(c);
            if (!existingIds.contains(id)) {
                return id;
            }
        }

        throw new IllegalStateException("Đã đạt giới hạn 26 nodes");
    }

    /**
     * Validate đồ thị
     */
    public boolean validateGraph(Graph graph) {
        if (graph.getNodes() == null || graph.getNodes().isEmpty()) {
            return false;
        }

        if (graph.getEdges() == null) {
            return false;
        }

        // Check all edges have valid nodes
        Set<String> nodeIds = new HashSet<>();
        graph.getNodes().forEach(n -> nodeIds.add(n.getId()));

        for (Edge edge : graph.getEdges()) {
            if (!nodeIds.contains(edge.getFrom()) || !nodeIds.contains(edge.getTo())) {
                return false;
            }
        }

        return true;
    }

    /**
     * Load đồ thị mẫu
     */
    public Graph loadTemplate(String templateName) {
        switch (templateName.toLowerCase()) {
            case "simple":
                return createSimpleGraph();
            case "complex":
                return createComplexGraph();
            case "negative":
                return createNegativeGraph();
            case "complete":
                return createCompleteGraph();
            default:
                throw new IllegalArgumentException("Template không tồn tại: " + templateName);
        }
    }

    private Graph createSimpleGraph() {
        List<Node> nodes = Arrays.asList(
                new Node("A", 100, 200),
                new Node("B", 250, 100),
                new Node("C", 250, 300),
                new Node("D", 450, 100),
                new Node("E", 450, 300),
                new Node("F", 600, 200)
        );

        List<Edge> edges = Arrays.asList(
                new Edge("A", "B", 4),
                new Edge("A", "C", 2),
                new Edge("B", "C", 1),
                new Edge("B", "D", 5),
                new Edge("C", "D", 8),
                new Edge("C", "E", 10),
                new Edge("D", "E", 2),
                new Edge("D", "F", 6),
                new Edge("E", "F", 3)
        );

        return new Graph(nodes, edges);
    }

    private Graph createComplexGraph() {
        List<Node> nodes = Arrays.asList(
                new Node("A", 100, 150),
                new Node("B", 200, 80),
                new Node("C", 200, 220),
                new Node("D", 300, 50),
                new Node("E", 300, 150),
                new Node("F", 300, 250),
                new Node("G", 450, 80),
                new Node("H", 450, 220),
                new Node("I", 550, 120),
                new Node("J", 550, 180)
        );

        List<Edge> edges = Arrays.asList(
                new Edge("A", "B", 3),
                new Edge("A", "C", 5),
                new Edge("B", "D", 2),
                new Edge("B", "E", 4),
                new Edge("C", "E", 3),
                new Edge("C", "F", 2),
                new Edge("D", "G", 5),
                new Edge("E", "G", 4),
                new Edge("E", "H", 6),
                new Edge("F", "H", 3),
                new Edge("G", "I", 2),
                new Edge("H", "J", 2),
                new Edge("I", "J", 1)
        );

        return new Graph(nodes, edges);
    }

    private Graph createNegativeGraph() {
        List<Node> nodes = Arrays.asList(
                new Node("A", 100, 200),
                new Node("B", 250, 100),
                new Node("C", 250, 300),
                new Node("D", 450, 100),
                new Node("E", 450, 300),
                new Node("F", 600, 200)
        );

        List<Edge> edges = Arrays.asList(
                new Edge("A", "B", 5),
                new Edge("A", "C", 3),
                new Edge("B", "D", -2),
                new Edge("C", "D", 4),
                new Edge("C", "E", 6),
                new Edge("D", "E", -3),
                new Edge("D", "F", 7),
                new Edge("E", "F", 2)
        );

        return new Graph(nodes, edges);
    }

    private Graph createCompleteGraph() {
        List<Node> nodes = Arrays.asList(
                new Node("A", 200, 100),
                new Node("B", 400, 100),
                new Node("C", 500, 250),
                new Node("D", 300, 350),
                new Node("E", 100, 250)
        );

        List<Edge> edges = Arrays.asList(
                new Edge("A", "B", 3),
                new Edge("A", "C", 5),
                new Edge("A", "D", 4),
                new Edge("A", "E", 2),
                new Edge("B", "C", 2),
                new Edge("B", "D", 6),
                new Edge("B", "E", 7),
                new Edge("C", "D", 3),
                new Edge("C", "E", 8),
                new Edge("D", "E", 4)
        );

        return new Graph(nodes, edges);
    }
}
