package com.health_prediction_backend.controller;

import com.health_prediction_backend.dto.*;
import com.health_prediction_backend.entity.Prediction;
import com.health_prediction_backend.service.PredictionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/predict")
public class PredictionController {
    @Autowired
    private PredictionService predictionService;

    @PostMapping("/diabetes")
    public ResponseEntity<PredictionResponse> predictDiabetes(@RequestBody DiabetesInputDto inputData) {
        return ResponseEntity.ok(predictionService.processDiabetesPrediction(inputData));
    }

    @PostMapping("/heart")
    public ResponseEntity<PredictionResponse> predictHeart(@RequestBody HeartInputDto inputData) {
        return ResponseEntity.ok(predictionService.processHeartPrediction(inputData));
    }

    @PostMapping("/breast-cancer")
    public ResponseEntity<PredictionResponse> predictBreastCancer(@RequestBody BreastCancerInputDto inputData) {
        return ResponseEntity.ok(predictionService.processBreastCancerPrediction(inputData));
    }

    @PostMapping("/parkinsons")
    public ResponseEntity<PredictionResponse> predictParkinsons(@RequestBody ParkinsonsInputDto inputData) {
        return ResponseEntity.ok(predictionService.processParkinsonsPrediction(inputData));
    }

    @GetMapping("/history")
    public ResponseEntity<List<Prediction>> getHistoryLog() {

        // Call the service method that fetches everything
        List<Prediction> historyList = predictionService.getAllPredictionHistory();

        // Return the list with a 200 OK status code
        return ResponseEntity.ok(historyList);
    }

}
