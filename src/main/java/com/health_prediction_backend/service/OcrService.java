package com.health_prediction_backend.service;

import com.health_prediction_backend.dto.*;
import com.health_prediction_backend.entity.OcrReport;
import com.health_prediction_backend.repository.OcrReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.List;

@Service
public class OcrService {

    @Autowired
    private OcrReportRepository ocrReportRepository;

    @Autowired
    private PredictionService predictionService; // BRIDGING LINK: Injected to trigger downstream predictions

    @Autowired
    private RestTemplate restTemplate;

    @Value("${microservice.ml.url}")
    private String pythonBaseUrl;

    public OcrReport processReportUpload(MultipartFile file) {
        String targetUrl = pythonBaseUrl + "/ocr/extract";
        String originalName = file.getOriginalFilename();
        String extractedResultText = "";

        try {
            // 1. Construct multi-part body headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            // 2. Wrap the incoming Spring MultipartFile into an exchangeable resource stream
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", file.getResource());

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            System.out.println("Streaming multi-part file binary payload to Python OCR engine...");

            // 3. Fire binary data across the port pipeline directly to Python FastAPI
            PythonMlResponse pythonResponse = restTemplate.postForObject(targetUrl, requestEntity, PythonMlResponse.class);
            extractedResultText = pythonResponse.getPredictionOutcome();

            // 4. Trigger Automatic Parsing if network communication succeeds
            if (extractedResultText != null && !extractedResultText.contains("[ERROR]")) {
                parseAndTriggerPrediction(extractedResultText);
            }

        } catch (Exception e) {
            System.err.println("OCR Network transmission failed: " + e.getMessage());
            // Safe fallback mocking text block so you can test your code offline!
            extractedResultText = "[ERROR] Live connection down. Falling back to Diabetes mock text sample:\nGlucose Level: 145 mg/dL\nBlood Pressure: 85";

            // Trigger parser on our offline string to prove the logic functions
            parseAndTriggerPrediction(extractedResultText);
        }

        // 5. Save audit log record to H2 database
        OcrReport reportLog = new OcrReport();
        reportLog.setFileName(originalName);
        reportLog.setExtractedText(extractedResultText);
        return ocrReportRepository.save(reportLog);
    }

    // --- AUTOMATIC MULTI-DISEASE REGEX PARSER AND ROUTER ---
    private void parseAndTriggerPrediction(String text) {
        try {
            System.out.println("Analyzing report keywords for dynamic routing...");

            // PROFILE 1: DIABETES ROUTE
            if (text.contains("Glucose") || text.contains("Insulin")) {
                System.out.println("Matched Document Signature: DIABETES");
                int glucose = parseMetric(text, "Glucose\\s*(?:Level)?:?\\s*(\\d+)");
                int bp = parseMetric(text, "Blood\\s*Pressure:?\\s*(\\d+)");

                DiabetesInputDto dto = new DiabetesInputDto();
                dto.setGlucose(glucose > 0 ? glucose : 120);
                dto.setBloodPressure(bp > 0 ? bp : 80);
                dto.setInsulin(0);
                dto.setBmi(24.4);
                dto.setAge(40);

                predictionService.processDiabetesPrediction(dto);
            }

            // PROFILE 2: HEART DISEASE ROUTE
            else if (text.contains("Cholesterol") || text.contains("Heart Rate") || text.contains("Thalach")) {
                System.out.println("Matched Document Signature: HEART CLINICAL");
                int chol = parseMetric(text, "Cholesterol:?\\s*(\\d+)");
                int maxHr = parseMetric(text, "(?:Max|Maximum)\\s*Heart\\s*Rate:?\\s*(\\d+)");

                HeartInputDto dto = new HeartInputDto();
                dto.setAge(50);
                dto.setSex(1);
                dto.setCp(1);
                dto.setTrestbps(130);
                dto.setChol(chol > 0 ? chol : 200);
                dto.setFbs(0);
                dto.setRestecg(0);
                dto.setThalach(maxHr > 0 ? maxHr : 140);
                dto.setExang(0);
                dto.setOldpeak(1.0);
                dto.setSlope(1);
                dto.setCa(0);
                dto.setThal(2);

                predictionService.processHeartPrediction(dto);
            }

            // PROFILE 3: BREAST CANCER ROUTE
            else if (text.contains("Radius") || text.contains("Cell") || text.contains("Perimeter")) {
                System.out.println("Matched Document Signature: BREAST CANCER");
                double radius = parseDecimalMetric(text, "Radius\\s*(?:Mean)?:?\\s*(\\d+\\.?\\d*)");

                BreastCancerInputDto dto = new BreastCancerInputDto();
                dto.setRadiusMean(radius > 0 ? radius : 14.0);
                dto.setTextureMean(20.0);
                dto.setPerimeterMean(90.0);
                dto.setAreaMean(550.0);
                dto.setSmoothnessMean(0.1);
                dto.setCompactnessMean(0.12);
                dto.setConcavityMean(0.08);
                dto.setConcavePointsMean(0.05);
                dto.setSymmetryMean(0.18);
                dto.setFractalDimensionMean(0.06);

                predictionService.processBreastCancerPrediction(dto);
            }

            // PROFILE 4: PARKINSONS ROUTE
            else if (text.contains("Jitter") || text.contains("Shimmer") || text.contains("Vocal")) {
                System.out.println("Matched Document Signature: PARKINSONS");
                double jitter = parseDecimalMetric(text, "Jitter\\s*(?:Per|Percentage)?:?\\s*(\\d+\\.?\\d*)");

                ParkinsonsInputDto dto = new ParkinsonsInputDto();
                dto.setMdvpFo(150.0);
                dto.setMdvpFhi(180.0);
                dto.setMdvpFlo(120.0);
                dto.setJitterPer(jitter > 0 ? jitter : 0.004);
                dto.setJitterAbs(0.00003);
                dto.setShimmer(0.02);
                dto.setHnr(22.0);
                dto.setStatus(0.0);

                predictionService.processParkinsonsPrediction(dto);
            }
            else {
                System.out.println("Document structural layout unknown. Skipping automated extraction routing.");
            }

        } catch (Exception e) {
            System.err.println("Text pipeline routing execution error: " + e.getMessage());
        }
    }

    // --- MATCHING HELPER UTILITIES ---
    private int parseMetric(String text, String regexPattern) {
        Pattern pattern = Pattern.compile(regexPattern, Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return 0;
    }

    private double parseDecimalMetric(String text, String regexPattern) {
        Pattern pattern = Pattern.compile(regexPattern, Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            return Double.parseDouble(matcher.group(1));
        }
        return 0.0;
    }

    public List<OcrReport> getAllOcrHistory() {
        return ocrReportRepository.findAll();
    }
}