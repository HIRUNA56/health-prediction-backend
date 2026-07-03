package com.health_prediction_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PredictionResponse {
    private String diseaseType;
    private String outcome;     // e.g., "High Risk" or "Low Risk"
    private double confidence;  // e.g., 89.5 %
    private String message;
}
