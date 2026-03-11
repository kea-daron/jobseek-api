package com.ratana.jobseekapi.controller;

import com.ratana.jobseekapi.dto.job.JobDTO;
import com.ratana.jobseekapi.model.Job;
import com.ratana.jobseekapi.service.GetJobService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/jobs")
@SecurityRequirement(name = "bearerAuth")
public class GetJobController {

    private final GetJobService getJobService;

    public GetJobController(GetJobService getJobService) {
        this.getJobService = getJobService;
    }

    /**
     * GET /api/jobs
     * Jobseeker home feed – all active jobs (newest first).
     * Optional filter: ?type=FULL_TIME
     * Optional search: ?search=iOS Developer
     *
     * Response:
     * {
     *   "success": true,
     *   "total": 3,
     *   "data": [ { id, companyName, companyLogoUrl, jobTitle, jobLocation,
     *               salaryDisplay, jobType, postedAgo, ... }, ... ]
     * }
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getJobs(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Job.JobType type) {

        List<JobDTO.JobResponse> jobs;

        if (search != null && !search.isBlank()) {
            jobs = getJobService.searchJobs(search);
        } else if (type != null) {
            jobs = getJobService.getJobsByType(type);
        } else {
            jobs = getJobService.getAllActiveJobs();
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("total", jobs.size());
        response.put("data", jobs);

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/jobs/{id}
     * Single job detail page.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getJobById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            JobDTO.JobResponse job = getJobService.getJobById(id);
            response.put("success", true);
            response.put("data", job);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(404).body(response);
        }
    }
}