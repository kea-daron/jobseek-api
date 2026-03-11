package com.ratana.jobseekapi.repository;

import com.ratana.jobseekapi.model.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    // All active jobs (jobseeker feed)
    List<Job> findByStatusOrderByCreatedAtDesc(Job.JobStatus status);

    // Filter by job type
    List<Job> findByStatusAndJobTypeOrderByCreatedAtDesc(Job.JobStatus status, Job.JobType jobType);

    // Search by title or company
    List<Job> findByStatusAndJobTitleContainingIgnoreCaseOrStatusAndCompanyNameContainingIgnoreCaseOrderByCreatedAtDesc(
            Job.JobStatus status1, String title,
            Job.JobStatus status2, String company
    );
}
