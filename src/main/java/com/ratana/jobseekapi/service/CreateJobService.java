package com.ratana.jobseekapi.service;

import com.ratana.jobseekapi.dto.job.JobDTO;

public interface CreateJobService {

    /**
     * Business owner creates a new job posting.
     * @param request job details from the form
     * @return the created job as a response DTO
     */
    JobDTO.JobResponse createJob(JobDTO.CreateJobRequest request);
}