package com.ratana.jobseekapi.service;


import com.ratana.jobseekapi.dto.job.JobDTO;
import com.ratana.jobseekapi.model.Job;

import java.util.List;

public interface GetJobService {

    /** All active jobs – jobseeker home feed */
    List<JobDTO.JobResponse> getAllActiveJobs();

    /** Single job detail */
    JobDTO.JobResponse getJobById(Long id);

    /** Filter by job type (FULL_TIME, REMOTE …) */
    List<JobDTO.JobResponse> getJobsByType(Job.JobType jobType);

    /** Search by position title or company name */
    List<JobDTO.JobResponse> searchJobs(String keyword);
}