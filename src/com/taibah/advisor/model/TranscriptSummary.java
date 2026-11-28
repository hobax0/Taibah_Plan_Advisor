package com.taibah.advisor.model;

public class TranscriptSummary {
    private int completedCreditHours;
    private double totalQualityPoints;
    private int equatedCoursesCount;
    private double manualGPA = -1.0;

    public TranscriptSummary() {
        this.completedCreditHours = 0;
        this.totalQualityPoints = 0.0;
        this.equatedCoursesCount = 0;
    }

    public TranscriptSummary(int completedCreditHours, double totalQualityPoints, int equatedCoursesCount) {
        this.completedCreditHours = completedCreditHours;
        this.totalQualityPoints = totalQualityPoints;
        this.equatedCoursesCount = equatedCoursesCount;
    }

    public int getCompletedCreditHours() {
        return completedCreditHours;
    }

    public double getTotalQualityPoints() {
        return totalQualityPoints;
    }

    public int getEquatedCoursesCount() {
        return equatedCoursesCount;
    }

    void setCustomGPA(double gpa) {
        if (this.completedCreditHours > 0) {
            this.totalQualityPoints = gpa * this.completedCreditHours;
            this.manualGPA = -1.0;
        } else {
            this.manualGPA = gpa;
        }
    }

    void recordCourseCompletion(int credits, double gradePoints, boolean isEquated) {
        if (this.completedCreditHours == 0 && this.manualGPA >= 0) {
            this.manualGPA = -1.0;
        }
        this.completedCreditHours += credits;
        this.totalQualityPoints += (credits * gradePoints);
        if (isEquated) {
            this.equatedCoursesCount++;
        }
    }

    public double calculateGPA() {
        if (completedCreditHours == 0) {
            return manualGPA >= 0 ? manualGPA : 0.0;
        }
        return totalQualityPoints / completedCreditHours;
    }

    @Override
    public String toString() {
        return String.format("Completed: %d hrs | GPA: %.2f / 5.00 | Equated: %d",
                completedCreditHours, calculateGPA(), equatedCoursesCount);
    }
}
