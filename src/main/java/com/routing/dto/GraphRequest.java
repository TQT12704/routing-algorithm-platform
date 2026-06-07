package com.routing.dto;

import com.routing.model.Edge;
import com.routing.model.Node;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GraphRequest {
    private List<Node> nodes;
    private List<Edge> edges;
    private String startNode;
    private String endNode;
    private String algorithm; // "bellman-ford" or "floyd-warshall"
}
