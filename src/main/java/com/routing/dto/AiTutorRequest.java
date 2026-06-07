package com.routing.dto;

import lombok.Data;

@Data
public class AiTutorRequest {
    private AlgorithmResult algorithmResult;
    private String userQuestion;
}
