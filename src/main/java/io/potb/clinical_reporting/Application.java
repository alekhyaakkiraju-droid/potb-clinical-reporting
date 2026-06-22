package io.potb.clinical_reporting;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@SpringBootApplication
@RestController
@RequestMapping("/api/v1")
public class Application {

    private final Map<String, Map<String, Object>> reports = new ConcurrentHashMap<>();
    private final Map<String, Map<String, Object>> outcomes = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok", "service", "clinical-reporting");
    }

    @PostMapping("/reports")
    public Map<String, Object> generateReport(@RequestBody Map<String, Object> body) {
        String id = UUID.randomUUID().toString();
        Map<String, Object> report = new HashMap<>(body);
        report.put("id", id);
        report.put("status", "Generated");
        report.put("generatedAt", new Date().toInstant().toString());
        report.put("sections", List.of("Summary", "Genomic Findings", "Recommendations", "References"));
        reports.put(id, report);
        return report;
    }

    @GetMapping("/reports/{id}")
    public Map<String, Object> getReport(@PathVariable String id) {
        return reports.getOrDefault(id, Map.of("error", "not found"));
    }

    @GetMapping("/reports")
    public Collection<Map<String, Object>> listReports(@RequestParam(required = false) String caseId) {
        if (caseId == null) return reports.values();
        return reports.values().stream()
            .filter(r -> caseId.equals(r.get("caseId")))
            .toList();
    }

    @PostMapping("/outcomes")
    public Map<String, Object> recordOutcome(@RequestBody Map<String, Object> body) {
        String id = UUID.randomUUID().toString();
        Map<String, Object> outcome = new HashMap<>(body);
        outcome.put("id", id);
        outcome.put("recordedAt", new Date().toInstant().toString());
        outcomes.put(id, outcome);
        return outcome;
    }

    @GetMapping("/outcomes")
    public Collection<Map<String, Object>> listOutcomes(@RequestParam(required = false) String caseId) {
        if (caseId == null) return outcomes.values();
        return outcomes.values().stream()
            .filter(o -> caseId.equals(o.get("caseId")))
            .toList();
    }
}
