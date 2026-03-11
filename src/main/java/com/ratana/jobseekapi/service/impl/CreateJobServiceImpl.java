package com.ratana.jobseekapi.service.impl;

import com.ratana.jobseekapi.dto.job.JobDTO;
import com.ratana.jobseekapi.model.Job;
import com.ratana.jobseekapi.repository.JobRepository;
import com.ratana.jobseekapi.service.CreateJobService;
import org.springframework.stereotype.Service;

@Service
public class CreateJobServiceImpl implements CreateJobService {

    private final JobRepository jobRepository;

    public CreateJobServiceImpl(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    @Override
    public JobDTO.JobResponse createJob(JobDTO.CreateJobRequest request) {

        // Map request → entity
        Job job = new Job();
        job.setCompanyName(request.getCompanyName());
        job.setCompanyLogo(request.getCompanyLogo());   // just the filename string e.g. "logo.png"
        job.setJobTitle(request.getJobTitle());
        job.setJobLocation(request.getJobLocation());
        job.setCompanySize(request.getCompanySize());
        job.setSalaryMin(request.getSalaryMin());
        job.setSalaryMax(request.getSalaryMax());
        job.setIndustry(request.getIndustry());
        job.setJobType(request.getJobType());
        job.setBusinessAdvantages(request.getBusinessAdvantages());
        job.setJobDescription(request.getJobDescription());
        // status defaults to ACTIVE via @PrePersist

        Job saved = jobRepository.save(job);

        // Return as response DTO (jobseeker-friendly view)
        return JobDTO.JobResponse.from(saved);
    }
}