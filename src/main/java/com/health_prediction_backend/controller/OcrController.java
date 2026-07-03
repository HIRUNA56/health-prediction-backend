package com.health_prediction_backend.controller;

import com.health_prediction_backend.entity.OcrReport;
import com.health_prediction_backend.service.OcrService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController
@RequestMapping("/api/ocr")
@CrossOrigin(origins = "*")
public class OcrController {

    @Autowired
    private OcrService ocrService;

    // 1. UPLOAD ENDPOINT WITH FILE VALIDATION
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadMedicalReport(@RequestParam("file") MultipartFile file) {

        // Check if empty
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("File is empty");
        }

        // Check if it is a valid image type
        String contentType = file.getContentType();
        if (contentType == null || !(contentType.equals("image/jpeg") || contentType.equals("image/png"))) {
            return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                    .body("Only JPEG and PNG files are allowed");
        }

        try {
            OcrReport savedLog = ocrService.processReportUpload(file);
            return ResponseEntity.ok(savedLog);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error processing file: " + e.getMessage());
        }
    }

    // 2. MISSING HISTORY ENDPOINT ADDED HERE
    @GetMapping("/history")
    public ResponseEntity<List<OcrReport>> getOcrHistory() {
        return ResponseEntity.ok(ocrService.getAllOcrHistory());
    }
}