package com.health_prediction_backend.dto;

import lombok.Data;

@Data
public class HeartInputDto {
    private Integer age;
    private Integer sex;           // 1 = male, 0 = female
    private Integer cp;            // Chest pain type (0-3)
    private Integer trestbps;      // Resting blood pressure
    private Integer chol;          // Serum cholesterol in mg/dl
    private Integer fbs;           // Fasting blood sugar > 120 mg/dl (1 = true, 0 = false)
    private Integer restecg;       // Resting electrocardiographic results (0-2)
    private Integer thalach;       // Maximum heart rate achieved
    private Integer exang;         // Exercise induced angina (1 = yes, 0 = no)
    private Double oldpeak;        // ST depression induced by exercise relative to rest
    private Integer slope;         // The slope of the peak exercise ST segment (0-2)
    private Integer ca;            // Number of major vessels colored by flourosopy (0-3)
    private Integer thal;          // Thalassemia disorder type (0-3)

    @Override
    public String toString() {
        return String.format("Age: %d, Sex: %d, ChestPain: %d, RestBPS: %d, Chol: %d, MaxHR: %d",
                age, sex, cp, trestbps, chol, thalach);
    }
}