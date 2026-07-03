package com.health_prediction_backend.repository;

import com.health_prediction_backend.entity.OcrReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OcrReportRepository extends JpaRepository<OcrReport, Long> {

}
