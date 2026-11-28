package com.taibah.advisor.model;

public class CourseEquivalency {
    private String sourceMajor;
    private String sourceCourseCode;
    private String sourceCourseTitle;
    private int sourceCreditHours;
    private Course targetCourse; // Association
    private double minimumGradePoints;

    public CourseEquivalency() {
        this.sourceMajor = "Computer Science (CS)";
        this.sourceCourseCode = "CS101";
        this.sourceCourseTitle = "Introduction to Programming";
        this.sourceCreditHours = 3;
        this.targetCourse = new CoreCourse();
        this.minimumGradePoints = 2.0;
    }

    public CourseEquivalency(String sourceMajor, String sourceCourseCode, String sourceCourseTitle,
                             int sourceCreditHours, Course targetCourse, double minimumGradePoints) {
        this.sourceMajor = sourceMajor;
        this.sourceCourseCode = sourceCourseCode.trim().toUpperCase();
        this.sourceCourseTitle = sourceCourseTitle.trim();
        this.sourceCreditHours = sourceCreditHours;
        this.targetCourse = targetCourse;
        this.minimumGradePoints = minimumGradePoints;
    }

    public String getSourceMajor() {
        return sourceMajor;
    }

    public String getSourceCourseCode() {
        return sourceCourseCode;
    }

    public String getSourceCourseTitle() {
        return sourceCourseTitle;
    }

    public int getSourceCreditHours() {
        return sourceCreditHours;
    }

    public Course getTargetCourse() {
        return targetCourse;
    }

    public double getMinimumGradePoints() {
        return minimumGradePoints;
    }

    public boolean canEquate(double earnedGradePoints) {
        return sourceCreditHours >= targetCourse.getCreditHours() && earnedGradePoints >= minimumGradePoints;
    }

    @Override
    public String toString() {
        return sourceCourseCode + " (" + sourceCourseTitle + ")  ==>  " +
               targetCourse.getCourseCode() + " (" + targetCourse.getCourseName() + ")";
    }
}
