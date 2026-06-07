package com.routing.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Map;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlgorithmStep {
    private int stepNumber;
    private String description;
    private Map<String, Integer> distances;
    private Map<String, String> previous;
    private Map<String, String> status; // "processing", "visited", "unvisited"
    private String currentNode;
    private List<String> priorityQueue;
    private String edgeProcessing; // format: "A->B"
}
