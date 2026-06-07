package com.routing.service;

import com.routing.dto.AlgorithmResult;
import com.routing.dto.AlgorithmStep;
import com.routing.model.Edge;
import com.routing.model.Graph;
import com.routing.model.Node;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class DijkstraService {

    public AlgorithmResult execute(Graph graph, String startNode, String endNode) {
        long startTime = System.currentTimeMillis();

        List<AlgorithmStep> steps = new ArrayList<>();
        Map<String, Integer> distances = new HashMap<>();
        Map<String, String> previous = new HashMap<>();
        Set<String> visited = new HashSet<>();
        PriorityQueue<NodeDistance> priorityQueue = new PriorityQueue<>(
                Comparator.comparingInt(nd -> nd.distance)
        );

        // Initialize
        for (Node node : graph.getNodes()) {
            distances.put(node.getId(), Integer.MAX_VALUE);
            previous.put(node.getId(), null);
        }
        distances.put(startNode, 0);
        priorityQueue.offer(new NodeDistance(startNode, 0));

        int stepNumber = 0;

        // Step 0: Initialization
        steps.add(createStep(
                stepNumber++,
                "Khởi tạo: dist[" + startNode + "] = 0, dist[others] = ∞",
                distances,
                previous,
                visited,
                startNode,
                priorityQueue,
                null
        ));

        // Main algorithm
        while (!priorityQueue.isEmpty()) {
            NodeDistance current = priorityQueue.poll();
            String currentNode = current.node;

            // Skip if already visited
            if (visited.contains(currentNode)) {
                continue;
            }

            // Mark as visited
            visited.add(currentNode);

            // Step: Visit current node
            steps.add(createStep(
                    stepNumber++,
                    "Thăm node " + currentNode + " với khoảng cách " + distances.get(currentNode),
                    distances,
                    previous,
                    visited,
                    currentNode,
                    priorityQueue,
                    null
            ));

            // If we reached the end node, we can stop (optional optimization)
            if (currentNode.equals(endNode)) {
                steps.add(createStep(
                        stepNumber++,
                        "Đã đến đích " + endNode + "!",
                        distances,
                        previous,
                        visited,
                        currentNode,
                        priorityQueue,
                        null
                ));
                break;
            }

            // Relax edges
            List<Edge> neighbors = getNeighbors(graph, currentNode);

            for (Edge edge : neighbors) {
                String neighbor = edge.getTo().equals(currentNode) ? edge.getFrom() : edge.getTo();

                if (visited.contains(neighbor)) {
                    continue;
                }

                int newDistance = distances.get(currentNode) + edge.getWeight();

                if (newDistance < distances.get(neighbor)) {
                    distances.put(neighbor, newDistance);
                    previous.put(neighbor, currentNode);
                    priorityQueue.offer(new NodeDistance(neighbor, newDistance));

                    // Step: Update distance
                    steps.add(createStep(
                            stepNumber++,
                            "Cập nhật dist[" + neighbor + "] = " + newDistance + " qua " + currentNode,
                            distances,
                            previous,
                            visited,
                            neighbor,
                            priorityQueue,
                            currentNode + "->" + neighbor
                    ));
                }
            }
        }

        // Build shortest path
        List<String> shortestPath = new ArrayList<>();
        Integer finalCost = distances.get(endNode);

        if (finalCost != null && finalCost != Integer.MAX_VALUE) {
            String current = endNode;
            while (current != null) {
                shortestPath.add(0, current);
                current = previous.get(current);
            }

            // Final step
            steps.add(createStep(
                    stepNumber++,
                    "Hoàn thành! Đường đi: " + String.join(" → ", shortestPath) + " (Chi phí: " + finalCost + ")",
                    distances,
                    previous,
                    visited,
                    null,
                    priorityQueue,
                    null
            ));
        } else {
            finalCost = Integer.MAX_VALUE;
            steps.add(createStep(
                    stepNumber++,
                    "Không tìm thấy đường đi từ " + startNode + " đến " + endNode,
                    distances,
                    previous,
                    visited,
                    null,
                    priorityQueue,
                    null
            ));
        }

        long endTime = System.currentTimeMillis();

        return AlgorithmResult.builder()
                .algorithmName("Dijkstra")
                .startNode(startNode)
                .endNode(endNode)
                .steps(steps)
                .finalDistances(distances)
                .finalPrevious(previous)
                .shortestPath(shortestPath)
                .pathCost(finalCost)
                .executionTimeMs(endTime - startTime)
                .build();
    }

    private AlgorithmStep createStep(
            int stepNumber,
            String description,
            Map<String, Integer> distances,
            Map<String, String> previous,
            Set<String> visited,
            String currentNode,
            PriorityQueue<NodeDistance> pq,
            String edgeProcessing
    ) {
        Map<String, String> status = new HashMap<>();

        for (String node : distances.keySet()) {
            if (visited.contains(node)) {
                status.put(node, "visited");
            } else if (node.equals(currentNode)) {
                status.put(node, "processing");
            } else {
                status.put(node, "unvisited");
            }
        }

        // Priority queue representation
        List<String> pqList = new ArrayList<>();
        PriorityQueue<NodeDistance> pqCopy = new PriorityQueue<>(pq);
        while (!pqCopy.isEmpty()) {
            NodeDistance nd = pqCopy.poll();
            if (!visited.contains(nd.node)) {
                pqList.add("(" + nd.node + ", " + nd.distance + ")");
            }
        }

        return AlgorithmStep.builder()
                .stepNumber(stepNumber)
                .description(description)
                .distances(new HashMap<>(distances))
                .previous(new HashMap<>(previous))
                .status(status)
                .priorityQueue(pqList)
                .edgeProcessing(edgeProcessing)
                .build();
    }

    private List<Edge> getNeighbors(Graph graph, String nodeId) {
        List<Edge> neighbors = new ArrayList<>();

        for (Edge edge : graph.getEdges()) {
            if (edge.getFrom().equals(nodeId) || edge.getTo().equals(nodeId)) {
                neighbors.add(edge);
            }
        }

        return neighbors;
    }

    // Helper class for priority queue
    private static class NodeDistance {
        String node;
        int distance;

        NodeDistance(String node, int distance) {
            this.node = node;
            this.distance = distance;
        }
    }
}
