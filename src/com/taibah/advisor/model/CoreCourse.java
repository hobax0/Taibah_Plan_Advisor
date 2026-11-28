package com.taibah.advisor.model;

public class CoreCourse extends Course {
    private String departmentTrack;
    private boolean hasLabComponent;

    public CoreCourse() {
        super();
        this.departmentTrack = "Computer Science Core";
        this.hasLabComponent = true;
    }

    public CoreCourse(String courseCode, String courseName, int creditHours, int level,
                      String prerequisiteCode, String departmentTrack, boolean hasLabComponent) {
        super(courseCode, courseName, creditHours, level, prerequisiteCode);
        setDepartmentTrack(departmentTrack);
        this.hasLabComponent = hasLabComponent;
    }

    public String getDepartmentTrack() {
        return departmentTrack;
    }

    public void setDepartmentTrack(String departmentTrack) {
        this.departmentTrack = (departmentTrack == null || departmentTrack.trim().isEmpty())
                ? "Computer Science Core" : departmentTrack.trim();
    }

    public boolean isHasLabComponent() {
        return hasLabComponent;
    }

    public void setHasLabComponent(boolean hasLabComponent) {
        this.hasLabComponent = hasLabComponent;
    }

    @Override
    String toStorageRecord() {
        return "CORE|" + super.toStorageRecord() + "|" + departmentTrack + "|" + hasLabComponent;
    }

    @Override
    public String getCourseCategory() {
        return "Mandatory Core (" + departmentTrack + (hasLabComponent ? " + Lab)" : ")");
    }

    @Override
    public double calculateWeightedPoints() {
        return getCreditHours() * (hasLabComponent ? 1.15 : 1.0);
    }
}
