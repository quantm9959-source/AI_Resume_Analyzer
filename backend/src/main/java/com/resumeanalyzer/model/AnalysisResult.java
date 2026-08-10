package com.resumeanalyzer.model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "analysis_results")
public class AnalysisResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private User user;

    private String fileName;
    private String candidateName;
    private String candidateEmail;
    private String mobileNumber;
    private String predictedField;
    private String candidateLevel;
    private int resumeScore;
    private int noOfPages;

    @Column(columnDefinition = "json")
    private String skillsJson;
    @Column(columnDefinition = "json")
    private String recommendedSkillsJson;
    @Column(columnDefinition = "json")
    private String recommendedCoursesJson;
    @Column(columnDefinition = "json")
    private String scoreBreakdownJson;

    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getCandidateName() { return candidateName; }
    public void setCandidateName(String candidateName) { this.candidateName = candidateName; }
    public String getCandidateEmail() { return candidateEmail; }
    public void setCandidateEmail(String candidateEmail) { this.candidateEmail = candidateEmail; }
    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }
    public String getPredictedField() { return predictedField; }
    public void setPredictedField(String predictedField) { this.predictedField = predictedField; }
    public String getCandidateLevel() { return candidateLevel; }
    public void setCandidateLevel(String candidateLevel) { this.candidateLevel = candidateLevel; }
    public int getResumeScore() { return resumeScore; }
    public void setResumeScore(int resumeScore) { this.resumeScore = resumeScore; }
    public int getNoOfPages() { return noOfPages; }
    public void setNoOfPages(int noOfPages) { this.noOfPages = noOfPages; }
    public String getSkillsJson() { return skillsJson; }
    public void setSkillsJson(String skillsJson) { this.skillsJson = skillsJson; }
    public String getRecommendedSkillsJson() { return recommendedSkillsJson; }
    public void setRecommendedSkillsJson(String recommendedSkillsJson) { this.recommendedSkillsJson = recommendedSkillsJson; }
    public String getRecommendedCoursesJson() { return recommendedCoursesJson; }
    public void setRecommendedCoursesJson(String recommendedCoursesJson) { this.recommendedCoursesJson = recommendedCoursesJson; }
    public String getScoreBreakdownJson() { return scoreBreakdownJson; }
    public void setScoreBreakdownJson(String scoreBreakdownJson) { this.scoreBreakdownJson = scoreBreakdownJson; }
    public Instant getCreatedAt() { return createdAt; }
}

