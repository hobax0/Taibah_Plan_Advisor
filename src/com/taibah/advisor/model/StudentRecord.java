package com.taibah.advisor.model;

import java.util.ArrayList;
import java.util.List;

public class StudentRecord {
    private String studentId;
    private String studentName;
    private String majorName;
    private int currentLevel;
    private boolean transferStudent;
    private List<String> completedCourseCodes;
    private List<String> completionLogs;
    private TranscriptSummary transcriptSummary; // Composition

    public StudentRecord() {
        this.studentId = "4510000";
        this.studentName = "Taibah CS Student";
        this.majorName = "Computer Science (CS)";
        this.currentLevel = 3;
        this.transferStudent = false;
        this.completedCourseCodes = new ArrayList<>();
        this.completionLogs = new ArrayList<>();
        this.transcriptSummary = new TranscriptSummary();
    }

    public StudentRecord(String studentId, String studentName, String majorName,
                         int currentLevel, boolean transferStudent) {
        setStudentId(studentId);
        setStudentName(studentName);
        setMajorName(majorName);
        setCurrentLevel(currentLevel);
        this.transferStudent = transferStudent;
        this.completedCourseCodes = new ArrayList<>();
        this.completionLogs = new ArrayList<>();
        this.transcriptSummary = new TranscriptSummary();
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        if (studentId == null || !studentId.trim().matches("^\\d{7,9}$")) {
            throw new IllegalArgumentException("Taibah University Student ID must be 7 to 9 digits.");
        }
        this.studentId = studentId.trim();
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        if (studentName == null || studentName.trim().isEmpty()) {
            throw new IllegalArgumentException("Student name cannot be empty.");
        }
        this.studentName = studentName.trim();
    }

    public String getMajorName() {
        return majorName;
    }

    public void setMajorName(String majorName) {
        this.majorName = majorName;
    }

    public int getCurrentLevel() {
        return currentLevel;
    }

    public void setCurrentLevel(int currentLevel) {
        if (currentLevel < 1 || currentLevel > 10) {
            throw new IllegalArgumentException("Level must be between 1 and 10.");
        }
        this.currentLevel = currentLevel;
    }

    public boolean isTransferStudent() {
        return transferStudent;
    }

    public void setTransferStudent(boolean transferStudent) {
        this.transferStudent = transferStudent;
    }

    public List<String> getCompletedCourseCodes() {
        return new ArrayList<>(completedCourseCodes);
    }

    public List<String> getCompletionLogs() {
        return new ArrayList<>(completionLogs);
    }

    public int getCompletedHours() {
        return transcriptSummary.getCompletedCreditHours();
    }

    public double getGPA() {
        return transcriptSummary.calculateGPA();
    }

    public int getEquatedCount() {
        return transcriptSummary.getEquatedCoursesCount();
    }

    public boolean hasCompletedCourse(String courseCode) {
        if (courseCode == null) {
            return false;
        }
        String target = courseCode.trim().toUpperCase();
        for (int i = 0; i < completedCourseCodes.size(); i++) {
            if (completedCourseCodes.get(i).equalsIgnoreCase(target)) {
                return true;
            }
        }
        return false;
    }

    public void addCompletedCourse(Course course, double gradePoints, boolean isEquated, String note)
            throws PlanAdvisorException {
        if (course == null) {
            throw new PlanAdvisorException("Invalid course selected.");
        }
        if (gradePoints < 1.0 || gradePoints > 5.0) {
            throw new PlanAdvisorException("Grade points must be between 1.00 (D) and 5.00 (A+).");
        }
        if (hasCompletedCourse(course.getCourseCode())) {
            throw new PlanAdvisorException("Course " + course.getCourseCode() + " is already recorded in the student's transcript.");
        }

        completedCourseCodes.add(course.getCourseCode());
        transcriptSummary.recordCourseCompletion(course.getCreditHours(), gradePoints, isEquated);
        String tag = isEquated ? "[EQUATED]" : "[COMPLETED]";
        completionLogs.add(tag + " " + course.getCourseCode() + " - " + course.getCourseName() +
                " (" + course.getCreditHours() + " hrs | Grade: " + String.format("%.2f", gradePoints) + ") " + note);
    }

    @Override
    public String toString() {
        return studentName + " (" + studentId + ") | " + transcriptSummary.toString();
    }

    public void setCustomGPA(double gpa) {
        if (gpa < 0.0 || gpa > 5.0) {
            throw new IllegalArgumentException("GPA must be between 0.00 and 5.00.");
        }
        transcriptSummary.setCustomGPA(gpa);
    }
}
