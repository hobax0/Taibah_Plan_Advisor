package com.taibah.advisor.model;

public interface Evaluatable {
    String getEvaluationSummary();
    boolean isEligible(StudentRecord student);
    double calculateWeightedPoints();

}
