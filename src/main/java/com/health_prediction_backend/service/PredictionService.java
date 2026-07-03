package com.health_prediction_backend.service;

import com.health_prediction_backend.dto.*;
import com.health_prediction_backend.entity.Prediction;
import com.health_prediction_backend.repository.PredictionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.List;

@Service
public class PredictionService {

    @Autowired
    private PredictionRepository predictionRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Value("${microservice.ml.url}")
    private String pythonBaseUrl;

    // --- CENTRAL DATABASE RETRIEVAL ---
    public List<Prediction> getAllPredictionHistory() {
        System.out.println("Fetching all records across all diseases...");
        return predictionRepository.findAll();
    }

    // --- DIABETES NETWORK FLOW ---
    public PredictionResponse processDiabetesPrediction(DiabetesInputDto inputData) {
        String url = pythonBaseUrl + "/predict/diabetes";
        return sendNetworkPrediction("DIABETES", url, inputData, inputData.toString());
    }

    // --- HEART DISEASE NETWORK FLOW ---
    public PredictionResponse processHeartPrediction(HeartInputDto inputData) {
        String url = pythonBaseUrl + "/predict/heart";
        return sendNetworkPrediction("HEART", url, inputData, inputData.toString());
    }

    // --- BREAST CANCER NETWORK FLOW ---
    public PredictionResponse processBreastCancerPrediction(BreastCancerInputDto inputData) {
        String url = pythonBaseUrl + "/predict/breast-cancer";
        return sendNetworkPrediction("BREAST_CANCER", url, inputData, inputData.toString());
    }

    // --- PARKINSONS NETWORK FLOW ---
    public PredictionResponse processParkinsonsPrediction(ParkinsonsInputDto inputData) {
        String url = pythonBaseUrl + "/predict/parkinsons";
        return sendNetworkPrediction("PARKINSONS", url, inputData, inputData.toString());
    }

    // --- REUSABLE PRIVATE NETWORK ENGINE ---
    private PredictionResponse sendNetworkPrediction(String diseaseType, String url, Object dtoPayload, String rawInputString) {
        System.out.println("Forwarding " + diseaseType + " feature vector to: " + url);

        Prediction record = new Prediction();
        record.setDiseaseType(diseaseType);
        record.setInputData(rawInputString);

        try {
            // Send POST request directly to Python FastAPI endpoint
            PythonMlResponse mlResult = restTemplate.postForObject(url, dtoPayload, PythonMlResponse.class);

            // Populate live values if online
            record.setResult(mlResult.getPredictionOutcome());
            record.setConfidence(mlResult.getProbability());
            predictionRepository.save(record);

            return new PredictionResponse(diseaseType, mlResult.getPredictionOutcome(), mlResult.getProbability(), "Live model inference processed successfully.");
        } catch (Exception e) {
            System.err.println("Network Error reaching Python service: " + e.getMessage());

            // --- CRITICAL FIX: Save a mock/fallback result so database tracking works offline! ---
            record.setResult("MOCK_POSITIVE_RISK"); // Clear placeholder indicator for offline mode
            record.setConfidence(0.85);             // Standard safe fallback confidence level
            predictionRepository.save(record);      // Persists record to H2 database successfully

            return new PredictionResponse(diseaseType, "SERVICE_OFFLINE (Saved to local history)", 0.85, "Could not establish live contact with the ML microservice on port 8000.");
        }
    }
}