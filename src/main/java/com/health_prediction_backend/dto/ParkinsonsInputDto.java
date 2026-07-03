package com.health_prediction_backend.dto;

import lombok.Data;

@Data
public class ParkinsonsInputDto {
    private Double mdvpFo;      // Average vocal fundamental frequency
    private Double mdvpFhi;     // Maximum vocal fundamental frequency
    private Double mdvpFlo;     // Minimum vocal fundamental frequency
    private Double jitterPer;   // MDVP jitter percentage (frequency variation)
    private Double jitterAbs;   // MDVP absolute jitter
    private Double shimmer;     // MDVP shimmer (amplitude variation)
    private Double hnr;         // Harmonics-to-noise ratio
    private Double status;      // Target value (used during training, optional here)

    @Override
    public String toString() {
        return String.format("Fo(Hz): %.1f, Fhi(Hz): %.1f, Flo(Hz): %.1f, Jitter(%%): %.4f, Shimmer: %.4f",
                mdvpFo, mdvpFhi, mdvpFlo, jitterPer, shimmer);
    }
}