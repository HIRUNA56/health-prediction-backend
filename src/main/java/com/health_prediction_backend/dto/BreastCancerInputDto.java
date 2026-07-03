package com.health_prediction_backend.dto;

import lombok.Data;

@Data
public class BreastCancerInputDto {
    private Double radiusMean;
    private Double textureMean;
    private Double perimeterMean;
    private Double areaMean;
    private Double smoothnessMean;
    private Double compactnessMean;
    private Double concavityMean;
    private Double concavePointsMean;
    private Double symmetryMean;
    private Double fractalDimensionMean;

    @Override
    public String toString() {
        return String.format("Radius: %.2f, Texture: %.2f, Perimeter: %.2f, Area: %.2f, Smoothness: %.2f",
                radiusMean, textureMean, perimeterMean, areaMean, smoothnessMean);
    }
}