package com.linkedinjobbot;

public class FilterData {
    private String keyword;
    private String location;
    private String experienceLevel;
    private String jobType;
    private String companyName;
    private String remoteType;

    public String getKeyword() { return keyword; }
    public String getLocation() { return location; }
    public String getExperienceLevel() { return experienceLevel; }
    public String getJobType() { return jobType; }
    public String getCompanyName() { return companyName; }
    public String getRemoteType() { return remoteType; }

    public void setKeyword(String keyword) { this.keyword = keyword; }
    public void setLocation(String location) { this.location = location; }
    public void setExperienceLevel(String experienceLevel) { this.experienceLevel = experienceLevel; }
    public void setJobType(String jobType) { this.jobType = jobType; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public void setRemoteType(String remoteType) { this.remoteType = remoteType; }
}
