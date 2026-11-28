package com.taibah.advisor.model;

public abstract class Course implements Evaluatable {
    private String courseCode;
    private String courseName;
    private int creditHours;
    private int level;
    private String prerequisiteCode;

    public Course() {
        prerequisiteCode = "NONE";
        level = 1;
    }

    public Course(String courseCode, String courseName, int creditHours, int level, String prerequisiteCode) {
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.creditHours = creditHours;
        this.level = level;
        this.prerequisiteCode = prerequisiteCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public void setCreditHours(int creditHours) {
        this.creditHours = creditHours;
    }

    public void setLevel(int level) {
        this.level = level;
    }
    
    public void setPrerequisiteCode(String prerequisiteCode) {
        this.prerequisiteCode = prerequisiteCode;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getCourseName() {
        return courseName;
    }

    public int getCreditHours() {
        return creditHours;
    }

    public int getLevel() {
        return level;
    }

    public String getPrerequisiteCode() {
        return prerequisiteCode;
    }

    protected boolean hasPrerequisite() {
        return prerequisiteCode != null && !prerequisiteCode.equalsIgnoreCase("NONE");
    }

    protected String formatCourseHeader() {
        return String.format("%-10s %-30s %-15s %-10s %-20s", "Course Code", "Course Name", "Credit Hours", "Level", "Prerequisite");
    }

    String toStorageRecord() {
        return courseCode + "|" + courseName + "|" + creditHours + "|" + level + "|" + prerequisiteCode;
    }

    public abstract String getCourseCategory();

    public double calculateWeightedPoints(double bonusMultiplier) {
        return calculateWeightedPoints() * bonusMultiplier;
    }

    @Override
    public boolean isEligible(StudentRecord student) {
        if (student == null || student.hasCompletedCourse(this.courseCode)) {
            return false;
        }
        if (!hasPrerequisite()) {
            return true;
        }
        return student.hasCompletedCourse(this.prerequisiteCode);
    }

    @Override
    public String getEvaluationSummary() {
        String prereqText = hasPrerequisite() ? ("Requires: " + prerequisiteCode) : "No Prerequisite";
        return "[" + courseCode + "] " + courseName + " (" + creditHours + " Cr | Level " + level + ") - "
                + getCourseCategory() + " (" + prereqText + ")";
    }

    @Override
    public String toString() {
        return courseCode + " - " + courseName + " (" + creditHours + " hrs)";
    }

}
