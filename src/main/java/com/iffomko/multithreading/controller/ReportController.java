package com.iffomko.multithreading.controller;

import com.iffomko.multithreading.domain.Report;
import com.iffomko.multithreading.domain.ReportStatus;
import com.iffomko.multithreading.services.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    @Autowired
    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Long>> createReport() {
        Long reportId = reportService.createReport();
        CompletableFuture<Void> future = reportService.generateReportAsync(reportId);

        Map<String, Long> response = new HashMap<>();
        response.put("reportId", reportId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getReport(@PathVariable Long id) {
        Report report = reportService.getReportById(id);

        if (report == null) {
            return ResponseEntity.notFound().build();
        }

        if (report.getStatus() == ReportStatus.CREATED) {
            Map<String, String> response = new HashMap<>();
            response.put("status", "Отчет еще формируется");
            return ResponseEntity.ok(response);
        }

        if (report.getStatus() == ReportStatus.ERROR) {
            Map<String, String> response = new HashMap<>();
            response.put("status", "При формировании отчета произошла ошибка");
            return ResponseEntity.ok(response);
        }

        return ResponseEntity.ok()
                .header("Content-Type", "text/html; charset=UTF-8")
                .body(report.getContent());
    }
}
