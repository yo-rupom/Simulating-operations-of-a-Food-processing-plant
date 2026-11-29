package com.example.dummytest1.ashfak.hr;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Employee performance evaluation record stored in performance.bin.
 */
public class PerformanceRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private String recordId;
    private String employeeId;
    private String employeeName;
    private String department;
    private String period;
    private int qualityScore;
    private int productivityScore;
    private double attendanceScore;
    private int teamworkScore;
    private int safetyScore;
    private int disciplineScore;
    private double overallScore;
    private String grade;
    private String strengths;
    private String improvement;
    private boolean recommendTraining;
    private String evaluatorId;
    private LocalDate recordedDate;

    public PerformanceRecord(String recordId, String employeeId, String employeeName, String department,
                             String period, int qualityScore, int productivityScore, double attendanceScore,
                             int teamworkScore, int safetyScore, int disciplineScore,
                             double overallScore, String grade, String strengths, String improvement,
                             boolean recommendTraining, String evaluatorId, LocalDate recordedDate) {
        this.recordId = recordId;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.department = department;
        this.period = period;
        this.qualityScore = qualityScore;
        this.productivityScore = productivityScore;
        this.attendanceScore = attendanceScore;
        this.teamworkScore = teamworkScore;
        this.safetyScore = safetyScore;
        this.disciplineScore = disciplineScore;
        this.overallScore = overallScore;
        this.grade = grade;
        this.strengths = strengths;
        this.improvement = improvement;
        this.recommendTraining = recommendTraining;
        this.evaluatorId = evaluatorId;
        this.recordedDate = recordedDate;
    }

    public static double calculateOverall(int quality, int productivity, double attendance,
                                          int teamwork, int safety, int discipline) {
        double score = (0.30 * quality)
                + (0.25 * productivity)
                + (0.20 * attendance)
                + (0.10 * teamwork)
                + (0.10 * safety)
                + (0.05 * discipline);
        return Math.round(score * 100.0) / 100.0;
    }

    public static String calculateGrade(double overallScore) {
        if (overallScore >= 4.5) {
            return "Outstanding";
        } else if (overallScore >= 3.5) {
            return "Good";
        } else if (overallScore >= 2.5) {
            return "Satisfactory";
        }
        return "Needs Improvement";
    }

    public String getRecordId() {
        return recordId;
    }

    public void setRecordId(String recordId) {
        this.recordId = recordId;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public int getQualityScore() {
        return qualityScore;
    }

    public void setQualityScore(int qualityScore) {
        this.qualityScore = qualityScore;
    }

    public int getProductivityScore() {
        return productivityScore;
    }

    public void setProductivityScore(int productivityScore) {
        this.productivityScore = productivityScore;
    }

    public double getAttendanceScore() {
        return attendanceScore;
    }

    public void setAttendanceScore(double attendanceScore) {
        this.attendanceScore = attendanceScore;
    }

    public int getTeamworkScore() {
        return teamworkScore;
    }

    public void setTeamworkScore(int teamworkScore) {
        this.teamworkScore = teamworkScore;
    }

    public int getSafetyScore() {
        return safetyScore;
    }

    public void setSafetyScore(int safetyScore) {
        this.safetyScore = safetyScore;
    }

    public int getDisciplineScore() {
        return disciplineScore;
    }

    public void setDisciplineScore(int disciplineScore) {
        this.disciplineScore = disciplineScore;
    }

    public double getOverallScore() {
        return overallScore;
    }

    public void setOverallScore(double overallScore) {
        this.overallScore = overallScore;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getStrengths() {
        return strengths;
    }

    public void setStrengths(String strengths) {
        this.strengths = strengths;
    }

    public String getImprovement() {
        return improvement;
    }

    public void setImprovement(String improvement) {
        this.improvement = improvement;
    }

    public boolean isRecommendTraining() {
        return recommendTraining;
    }

    public void setRecommendTraining(boolean recommendTraining) {
        this.recommendTraining = recommendTraining;
    }

    public String getEvaluatorId() {
        return evaluatorId;
    }

    public void setEvaluatorId(String evaluatorId) {
        this.evaluatorId = evaluatorId;
    }

    public LocalDate getRecordedDate() {
        return recordedDate;
    }

    public void setRecordedDate(LocalDate recordedDate) {
        this.recordedDate = recordedDate;
    }
}
