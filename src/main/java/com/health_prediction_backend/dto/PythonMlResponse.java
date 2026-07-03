package com.health_prediction_backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class PythonMlResponse
{

    // Maps to whatever prediction string Python returns (e.g., "High Risk", or extracted OCR text)
    @JsonProperty("prediction_outcome")
    private String predictionOutcome;

    // Maps to the probability/confidence score from the ML model (e.g., 0.92)
    @JsonProperty("probability")
    private Double probability;
}