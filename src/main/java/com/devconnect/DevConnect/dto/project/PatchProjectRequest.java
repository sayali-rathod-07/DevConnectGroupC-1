package com.devconnect.DevConnect.dto.project;

import java.util.List;

/**
 * Partial update contract for Project.
 * Null-handling policy: Omitted fields (and explicit nulls) are ignored so existing values remain unchanged.
 * Pass an empty list [] for skills to clear existing skills.
 */
public class PatchProjectRequest {

    private String projectTitle;
    private String projectDescription;
    private Long ownerId;
    private List<String> skills;
    private String gitHubUrl;

    public PatchProjectRequest() {}

    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }

    public String getProjectDescription() { return projectDescription; }
    public void setProjectDescription(String projectDescription) { this.projectDescription = projectDescription; }

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }

    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }

    public String getGitHubUrl() { return gitHubUrl; }
    public void setGitHubUrl(String gitHubUrl) { this.gitHubUrl = gitHubUrl; }
}