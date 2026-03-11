package com.ratana.jobseekapi.model;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "jobs")
@Getter
@Setter
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    private String companyName;
    private String companyLogo;       // e.g. "logo.png" (stored filename from image upload)
    private String jobTitle;
    private String jobLocation;

    @Enumerated(EnumType.STRING)
    private CompanySize companySize;

    private Double salaryMin;
    private Double salaryMax;         // salary range

    private String industry;

    @Enumerated(EnumType.STRING)
    private JobType jobType;          // FULL_TIME, PART_TIME, REMOTE, INTERNSHIP, FREELANCE

    private String businessAdvantages;

    @Column(length = 5000)
    private String jobDescription;

    @Enumerated(EnumType.STRING)
    private JobStatus status;         // ACTIVE, CLOSED

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        status = JobStatus.ACTIVE;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ── Enums ──────────────────────────────────────────────
    public enum JobType {
        FULL_TIME, PART_TIME, REMOTE, INTERNSHIP, FREELANCE
    }

    public enum CompanySize {
        SMALL, MEDIUM, LARGE, ENTERPRISE
    }

    public enum JobStatus {
        ACTIVE, CLOSED
    }

}