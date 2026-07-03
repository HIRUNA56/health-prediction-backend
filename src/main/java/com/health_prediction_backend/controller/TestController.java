package com.health_prediction_backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
public class TestController {

    // This maps an HTTP GET request to http://localhost:8080/api/test/ping
    @GetMapping("/ping")
    public ResponseEntity<Map<String, String>> pingCheck() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("message", "Spring Boot Backend is running smoothly!");

        return ResponseEntity.ok(response);
    }
}
