package com.ratana.jobseekapi.service.impl;

import com.ratana.jobseekapi.dto.job.JobDTO;
import com.ratana.jobseekapi.model.Job;
import com.ratana.jobseekapi.repository.JobRepository;
import com.ratana.jobseekapi.service.GetJobService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class GetJobServiceImpl implements GetJobService {

    private final JobRepository jobRepository;

    public GetJobServiceImpl(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    @Override
    public List<JobDTO.JobResponse> getAllActiveJobs() {
        return jobRepository
                .findByStatusOrderByCreatedAtDesc(Job.JobStatus.ACTIVE)
                .stream()
                .map(JobDTO.JobResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    public JobDTO.JobResponse getJobById(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found with id: " + id));
        return JobDTO.JobResponse.from(job);
    }

    @Override
    public List<JobDTO.JobResponse> getJobsByType(Job.JobType jobType) {
        return jobRepository
                .findByStatusAndJobTypeOrderByCreatedAtDesc(Job.JobStatus.ACTIVE, jobType)
                .stream()
                .map(JobDTO.JobResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    public List<JobDTO.JobResponse> searchJobs(String keyword) {
        return jobRepository
                .findByStatusAndJobTitleContainingIgnoreCaseOrStatusAndCompanyNameContainingIgnoreCaseOrderByCreatedAtDesc(
                        Job.JobStatus.ACTIVE, keyword,
                        Job.JobStatus.ACTIVE, keyword
                )
                .stream()
                .map(JobDTO.JobResponse::from)
                .collect(Collectors.toList());
    }
}