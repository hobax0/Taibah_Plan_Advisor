package com.taibah.advisor.model;

public class ElectiveCourse extends Course {
    private String electiveGroup;
    private int minimumLevelRequired;

    public ElectiveCourse() {
        super();
        this.electiveGroup = "Major Elective";
        this.minimumLevelRequired = 5;
    }

    public ElectiveCourse(String courseCode, String courseName, int creditHours, int level,
                          String prerequisiteCode, String electiveGroup, int minimumLevelRequired) {
        super(courseCode, courseName, creditHours, level, prerequisiteCode);
        setElectiveGroup(electiveGroup);
        setMinimumLevelRequired(minimumLevelRequired);
    }

    public String getElectiveGroup() {
        return electiveGroup;
    }

    public void setElectiveGroup(String electiveGroup) {
        this.electiveGroup = (electiveGroup == null || electiveGroup.trim().isEmpty())
                ? "Major Elective" : electiveGroup.trim();
    }

    public int getMinimumLevelRequired() {
        return minimumLevelRequired;
    }

    public void setMinimumLevelRequired(int minimumLevelRequired) {
        this.minimumLevelRequired = Math.max(1, minimumLevelRequired);
    }

    @Override
    String toStorageRecord() {
        return "ELECTIVE|" + super.toStorageRecord() + "|" + electiveGroup + "|" + minimumLevelRequired;
    }

    @Override
    public boolean isEligible(StudentRecord student) {
        if (!super.isEligible(student)) {
            return false;
        }
        return student.getCurrentLevel() >= minimumLevelRequired;
    }

    @Override
    public String getCourseCategory() {
        return "Elective [" + electiveGroup + " - Min Level " + minimumLevelRequired + "]";
    }

    @Override
    public double calculateWeightedPoints() {
        return getCreditHours() * 0.90;
    }
}
