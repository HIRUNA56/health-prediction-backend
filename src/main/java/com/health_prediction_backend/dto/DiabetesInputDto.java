package com.health_prediction_backend.dto;

import lombok.Data;

@Data
public class DiabetesInputDto {
    private int glucose;
    private int bloodPressure;
    private int insulin;
    private double bmi;
    private int age;

    // This custom toString will help us easily log what data the user sent
    @Override
    public String toString() {
        return "Glucose: " + glucose + ", BP: " + bloodPressure + ", Insulin: " + insulin + ", BMI: " + bmi + ", Age: " + age;
    }
}
