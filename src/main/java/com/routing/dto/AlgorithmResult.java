package com.routing.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlgorithmResult {
    private String algorithmName;
    private String startNode;
    private String endNode;
    private List<AlgorithmStep> steps;
    private Map<String, Integer> finalDistances;
    private Map<String, String> finalPrevious;
    private List<String> shortestPath;
    private int pathCost;
    private long executionTimeMs;
}
