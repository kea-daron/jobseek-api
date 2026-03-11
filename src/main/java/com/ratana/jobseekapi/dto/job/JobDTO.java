package com.ratana.jobseekapi.dto.job;

import com.ratana.jobseekapi.model.Job;

import java.time.LocalDateTime;

// ══════════════════════════════════════════════════════
//  REQUEST  – sent by business owner to create a job
// ══════════════════════════════════════════════════════
public class JobDTO {

    public static class CreateJobRequest {
        private String companyName;
        private String companyLogo;      // filename string e.g. "logo.png"
        private String jobTitle;
        private String jobLocation;
        private Job.CompanySize companySize;
        private Double salaryMin;
        private Double salaryMax;
        private String industry;
        private Job.JobType jobType;
        private String businessAdvantages;
        private String jobDescription;

        // Getters & Setters
        public String getCompanyName() { return companyName; }
        public void setCompanyName(String companyName) { this.companyName = companyName; }
        public String getCompanyLogo() { return companyLogo; }
        public void setCompanyLogo(String companyLogo) { this.companyLogo = companyLogo; }
        public String getJobTitle() { return jobTitle; }
        public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
        public String getJobLocation() { return jobLocation; }
        public void setJobLocation(String jobLocation) { this.jobLocation = jobLocation; }
        public Job.CompanySize getCompanySize() { return companySize; }
        public void setCompanySize(Job.CompanySize companySize) { this.companySize = companySize; }
        public Double getSalaryMin() { return salaryMin; }
        public void setSalaryMin(Double salaryMin) { this.salaryMin = salaryMin; }
        public Double getSalaryMax() { return salaryMax; }
        public void setSalaryMax(Double salaryMax) { this.salaryMax = salaryMax; }
        public String getIndustry() { return industry; }
        public void setIndustry(String industry) { this.industry = industry; }
        public Job.JobType getJobType() { return jobType; }
        public void setJobType(Job.JobType jobType) { this.jobType = jobType; }
        public String getBusinessAdvantages() { return businessAdvantages; }
        public void setBusinessAdvantages(String businessAdvantages) { this.businessAdvantages = businessAdvantages; }
        public String getJobDescription() { return jobDescription; }
        public void setJobDescription(String jobDescription) { this.jobDescription = jobDescription; }
    }

    // ══════════════════════════════════════════════════════
    //  RESPONSE – returned to jobseeker when viewing jobs
    // ══════════════════════════════════════════════════════
    public static class JobResponse {
        private Long id;
        private String companyName;
        private String companyLogo;
        private String companyLogoUrl;   // full URL: /api/images/{filename}
        private String jobTitle;
        private String jobLocation;
        private Job.CompanySize companySize;
        private Double salaryMin;
        private Double salaryMax;
        private String salaryDisplay;    // e.g. "$3 - $5 per hour"
        private String industry;
        private Job.JobType jobType;
        private String businessAdvantages;
        private String jobDescription;
        private Job.JobStatus status;
        private LocalDateTime createdAt;
        private String postedAgo;        // e.g. "2 days ago"

        // ── Static factory ──────────────────────────
        public static JobResponse from(Job job) {
            JobResponse r = new JobResponse();
            r.id = job.getId();
            r.companyName = job.getCompanyName();
            r.companyLogo = job.getCompanyLogo();
            r.companyLogoUrl = job.getCompanyLogo() != null
                    ? "/api/images/" + job.getCompanyLogo()
                    : null;
            r.jobTitle = job.getJobTitle();
            r.jobLocation = job.getJobLocation();
            r.companySize = job.getCompanySize();
            r.salaryMin = job.getSalaryMin();
            r.salaryMax = job.getSalaryMax();
            r.salaryDisplay = formatSalary(job.getSalaryMin(), job.getSalaryMax());
            r.industry = job.getIndustry();
            r.jobType = job.getJobType();
            r.businessAdvantages = job.getBusinessAdvantages();
            r.jobDescription = job.getJobDescription();
            r.status = job.getStatus();
            r.createdAt = job.getCreatedAt();
            r.postedAgo = timeAgo(job.getCreatedAt());
            return r;
        }

        private static String formatSalary(Double min, Double max) {
            if (min == null && max == null) return "Negotiable";
            if (min == null) return "$" + max.intValue() + " per hour";
            if (max == null) return "$" + min.intValue() + " per hour";
            return "$" + min.intValue() + " - $" + max.intValue() + " per hour";
        }

        private static String timeAgo(LocalDateTime dateTime) {
            if (dateTime == null) return "";
            long days = java.time.temporal.ChronoUnit.DAYS.between(dateTime, LocalDateTime.now());
            if (days == 0) return "Today";
            if (days == 1) return "1 day ago";
            return days + " days ago";
        }

        // Getters
        public Long getId() { return id; }
        public String getCompanyName() { return companyName; }
        public String getCompanyLogo() { return companyLogo; }
        public String getCompanyLogoUrl() { return companyLogoUrl; }
        public String getJobTitle() { return jobTitle; }
        public String getJobLocation() { return jobLocation; }
        public Job.CompanySize getCompanySize() { return companySize; }
        public Double getSalaryMin() { return salaryMin; }
        public Double getSalaryMax() { return salaryMax; }
        public String getSalaryDisplay() { return salaryDisplay; }
        public String getIndustry() { return industry; }
        public Job.JobType getJobType() { return jobType; }
        public String getBusinessAdvantages() { return businessAdvantages; }
        public String getJobDescription() { return jobDescription; }
        public Job.JobStatus getStatus() { return status; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public String getPostedAgo() { return postedAgo; }
    }
}