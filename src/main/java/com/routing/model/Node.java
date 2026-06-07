package com.routing.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Node {
    private String id;
    private double x;
    private double y;
    
    public Node(String id) {
        this.id = id;
    }
}
