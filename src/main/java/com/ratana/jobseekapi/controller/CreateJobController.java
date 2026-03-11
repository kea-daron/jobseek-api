package com.ratana.jobseekapi.controller;

import com.ratana.jobseekapi.dto.job.JobDTO;
import com.ratana.jobseekapi.service.CreateJobService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/business/jobs")
@SecurityRequirement(name = "bearerAuth")
public class CreateJobController {

    private final CreateJobService createJobService;

    public CreateJobController(CreateJobService createJobService) {
        this.createJobService = createJobService;
    }

    /**
     * POST /api/business/jobs
     * Business owner creates a new job posting.
     *
     * Request body example:
     * {
     *   "companyName": "Apple Inc.",
     *   "companyLogo": "apple-logo.png",       ← filename from /api/images/upload
     *   "jobTitle": "iOS Developer",
     *   "jobLocation": "California",
     *   "companySize": "LARGE",
     *   "salaryMin": 3,
     *   "salaryMax": 5,
     *   "industry": "Technology",
     *   "jobType": "FULL_TIME",
     *   "businessAdvantages": "Health insurance, remote options",
     *   "jobDescription": "We are looking for..."
     * }
     */
    @PostMapping
    @PreAuthorize("hasRole('BUSINESS_OWNER')")
    public ResponseEntity<Map<String, Object>> createJob(
            @RequestBody JobDTO.CreateJobRequest request) {

        Map<String, Object> response = new HashMap<>();

        // Basic validation
        if (request.getJobTitle() == null || request.getJobTitle().isBlank()) {
            response.put("success", false);
            response.put("message", "Job title is required.");
            return ResponseEntity.badRequest().body(response);
        }
        if (request.getCompanyName() == null || request.getCompanyName().isBlank()) {
            response.put("success", false);
            response.put("message", "Company name is required.");
            return ResponseEntity.badRequest().body(response);
        }
        if (request.getJobType() == null) {
            response.put("success", false);
            response.put("message", "Job type is required.");
            return ResponseEntity.badRequest().body(response);
        }

        JobDTO.JobResponse created = createJobService.createJob(request);

        response.put("success", true);
        response.put("message", "Job posted successfully.");
        response.put("data", created);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}