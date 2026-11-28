package com.taibah.advisor.model;

import java.util.ArrayList;
import java.util.List;

public class AcademicPlan implements Evaluatable {
    private String planTitle;
    private int totalRequiredCredits;
    private List<Course> courses;
    private List<CourseEquivalency> equivalencies;

    public AcademicPlan() {
        this("Taibah University - B.Sc. in Computer Science (CCSE)", 152);
    }

    public AcademicPlan(String planTitle, int totalRequiredCredits) {
        this.planTitle = planTitle;
        this.totalRequiredCredits = totalRequiredCredits;
        this.courses = new ArrayList<>();
        this.equivalencies = new ArrayList<>();
        seedTaibahCSPlan();
    }

    public String getPlanTitle() {
        return planTitle;
    }

    public int getTotalRequiredCredits() {
        return totalRequiredCredits;
    }

    public List<Course> getCourses() {
        return courses;
    }

    public List<CourseEquivalency> getEquivalencies() {
        return equivalencies;
    }

    public void addCourse(Course course) {
        if (course != null && findCourseByCode(course.getCourseCode()) == null) {
            courses.add(course);
        }
    }

    public void addEquivalency(CourseEquivalency eq) {
        if (eq != null) {
            equivalencies.add(eq);
        }
    }

    public Course findCourseByCode(String code) {
        if (code == null) {
            return null;
        }
        for (int i = 0; i < courses.size(); i++) {
            if (courses.get(i).getCourseCode().equalsIgnoreCase(code.trim())) {
                return courses.get(i);
            }
        }
        return null;
    }

    // Overloaded method 1
    public List<Course> recommendCourses(StudentRecord student) {
        List<Course> recommended = new ArrayList<>();
        for (int i = 0; i < courses.size(); i++) {
            Course c = courses.get(i);
            if (c.isEligible(student)) {
                recommended.add(c);
            }
        }
        return recommended;
    }

    // Overloaded method 2
    public List<Course> recommendCourses(StudentRecord student, int maxSemesterCredits) {
        List<Course> allEligible = recommendCourses(student);
        List<Course> semesterLoad = new ArrayList<>();
        int accumulatedCredits = 0;

        for (int i = 0; i < allEligible.size(); i++) {
            Course c = allEligible.get(i);
            if (accumulatedCredits + c.getCreditHours() <= maxSemesterCredits) {
                semesterLoad.add(c);
                accumulatedCredits += c.getCreditHours();
            }
        }
        return semesterLoad;
    }

    public Course applyCourseEquivalency(StudentRecord student, CourseEquivalency eq, double earnedGradePoints)
            throws PlanAdvisorException {
        if (student == null || eq == null) {
            throw new PlanAdvisorException("Please select a valid equivalency rule.");
        }
        if (!eq.canEquate(earnedGradePoints)) {
            throw new PlanAdvisorException("Equivalency Rejected: Minimum required grade is " +
                    eq.getMinimumGradePoints() + " (C) and sufficient credit hours.");
        }
        Course target = eq.getTargetCourse();
        student.addCompletedCourse(
                target,
                earnedGradePoints,
                true,
                "<- Equated from " + eq.getSourceCourseCode() + " (" + eq.getSourceMajor() + ")"
        );
        return target;
    }

    public List<Course> searchCourses(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return new ArrayList<>(courses);
        }
        String query = keyword.trim().toLowerCase();
        List<Course> results = new ArrayList<>();
        for (int i = 0; i < courses.size(); i++) {
            Course c = courses.get(i);
            if (c.getCourseCode().toLowerCase().contains(query) ||
                c.getCourseName().toLowerCase().contains(query) ||
                c.getPrerequisiteCode().toLowerCase().contains(query)) {
                results.add(c);
            }
        }
        return results;
    }

    public String generatePolymorphicPlanReport(StudentRecord student) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== TAIBAH UNIVERSITY CCSE STUDY PLAN EVALUATION ===\n");
        sb.append("Student: ").append(student.toString()).append("\n");
        sb.append("Remaining Graduation Credits: ")
          .append(Math.max(0, totalRequiredCredits - student.getCompletedHours())).append(" hrs\n\n");

        sb.append("--- POLYMORPHIC EVALUATABLE CATALOG ---\n");
        List<Evaluatable> items = new ArrayList<>();
        items.add(this);
        for (int i = 0; i < courses.size(); i++) {
            items.add(courses.get(i));
        }

        for (int i = 0; i < items.size(); i++) {
            Evaluatable item = items.get(i);
            String status = item.isEligible(student) ? "[ELIGIBLE NEXT TERM]" : "[LOCKED / COMPLETED]";
            sb.append("• ").append(item.getEvaluationSummary())
              .append(" | Weight: ").append(String.format("%.2f", item.calculateWeightedPoints()))
              .append(" -> ").append(status).append("\n");
        }
        return sb.toString();
    }

    @Override
    public String getEvaluationSummary() {
        return planTitle + " (" + courses.size() + " Catalog Courses | " + totalRequiredCredits + " Total Credits)";
    }

    @Override
    public boolean isEligible(StudentRecord student) {
        return student != null && student.getCompletedHours() < totalRequiredCredits;
    }

    @Override
    public double calculateWeightedPoints() {
        double sum = 0.0;
        for (int i = 0; i < courses.size(); i++) {
            sum += courses.get(i).calculateWeightedPoints();
        }
        return sum;
    }

    private void seedTaibahCSPlan() {
        Course phys103 = new CoreCourse("PHYS103", "General Physics (1)", 4, 1, "NONE", "Basic Sciences", true);
        Course eng101  = new CoreCourse("ENG101", "English Language Skills (1)", 4, 1, "NONE", "University Requirements", false);
        Course gs101   = new CoreCourse("GS101", "Islamic Studies: Creed & Worship", 2, 1, "NONE", "University Requirements", false);
        Course math105 = new CoreCourse("MATH105", "Calculus (1)", 3, 1, "NONE", "Mathematical Foundations", false);
        Course cs111   = new CoreCourse("CS111", "Programming Fundamentals", 4, 1, "NONE", "Software & Programming", true);

        Course cs112   = new CoreCourse("CS112", "Programming (1)", 4, 2, "CS111", "Software & Programming", true);
        Course gs104   = new CoreCourse("GS104", "Islamic Studies: Islamic Values & Ethics", 2, 2, "NONE", "University Requirements", false);
        Course eng102  = new CoreCourse("ENG102", "English Language Skills (2)", 4, 2, "ENG101", "University Requirements", false);
        Course env101  = new CoreCourse("ENV101", "Introduction to Environmental Sciences", 3, 2, "NONE", "University Requirements", false);
        Course stat103 = new CoreCourse("STAT103", "Principles of Probability & Statistics", 3, 2, "MATH105", "Mathematical Foundations", false);

        Course gs111   = new CoreCourse("GS111", "Arabic Language Skills (1)", 2, 3, "NONE", "University Requirements", false);
        Course engl103 = new CoreCourse("ENGL103", "Writing Skills", 3, 3, "ENG102", "University Requirements", false);
        Course math106 = new CoreCourse("MATH106", "Calculus (2)", 3, 3, "MATH105", "Mathematical Foundations", false);
        Course cs163   = new CoreCourse("CS163", "Discrete Structures", 3, 3, "MATH105", "Mathematical Foundations", false);
        Course cs113   = new CoreCourse("CS113", "Programming (2)", 4, 3, "CS112", "Software & Programming", true);

        Course math243 = new CoreCourse("MATH243", "Linear Algebra (1)", 3, 4, "MATH106", "Mathematical Foundations", false);
        Course gs112   = new CoreCourse("GS112", "Arabic Language Skills (2)", 2, 4, "GS111", "University Requirements", false);
        Course engl104 = new CoreCourse("ENGL104", "Communication Skills", 3, 4, "ENGL103", "University Requirements", false);
        Course coe113  = new CoreCourse("COE113", "Digital Logic Design", 4, 4, "CS163", "Systems & Hardware", true);
        Course cs114   = new CoreCourse("CS114", "Algorithms & Data Structures", 4, 4, "CS113", "Algorithms & Theory", true);

        Course fe1     = new ElectiveCourse("FE1", "Free Elective Course", 2, 5, "NONE", "Free Elective", 5);
        Course gse1    = new ElectiveCourse("GSE1", "University Elective (1)", 2, 5, "NONE", "University General Elective", 3);
        Course engl214 = new CoreCourse("ENGL214", "Technical Writing Skills", 3, 5, "ENGL104", "College Requirements", false);
        Course coe124  = new CoreCourse("COE124", "Computer Organization & Architecture (1)", 4, 5, "COE113", "Systems & Hardware", true);
        Course cs205   = new CoreCourse("CS205", "Theory of Computation", 3, 5, "CS163", "Algorithms & Theory", false);
        Course cs285   = new CoreCourse("CS285", "Software Engineering", 4, 5, "CS114", "Software & Programming", true);

        Course cs226   = new CoreCourse("CS226", "Operating Systems", 4, 6, "COE124", "Systems & Hardware", true);
        Course cs276   = new CoreCourse("CS276", "Database Systems", 4, 6, "CS114", "Data & Information Systems", true);
        Course ai226   = new CoreCourse("AI226", "Intelligent Systems", 4, 6, "CS114", "Artificial Intelligence", true);
        Course is377   = new CoreCourse("IS377", "Innovation & Entrepreneurship in Computing", 2, 6, "CS285", "College Requirements", false);
        Course gse2    = new ElectiveCourse("GSE2", "University Elective (2)", 2, 6, "NONE", "University General Elective", 4);

        Course cs307   = new CoreCourse("CS307", "Compiler Construction", 3, 7, "CS205", "Algorithms & Theory", true);
        Course cs387   = new CoreCourse("CS387", "Web Development", 4, 7, "CS276", "Software & Web Engineering", true);
        Course stat307 = new CoreCourse("STAT307", "Applied Probability & Statistics", 3, 7, "STAT103", "Mathematical Foundations", false);
        Course is275   = new CoreCourse("IS275", "Computing, Professional Ethics & Society", 2, 7, "NONE", "College Requirements", false);
        Course gse3    = new ElectiveCourse("GSE3", "University Elective (3)", 2, 7, "NONE", "University General Elective", 5);
        Course coe236  = new CoreCourse("COE236", "Computer Networks", 4, 7, "CS226", "Networks & Security", true);

        Course cs358   = new CoreCourse("CS358", "Computer Graphics", 4, 8, "MATH243", "Visual & Parallel Computing", true);
        Course cs1     = new ElectiveCourse("CS1", "Program Elective (1)", 3, 8, "NONE", "CS Major Elective", 7);
        Course cs318   = new CoreCourse("CS318", "Mobile Application Development", 4, 8, "CS387", "Software & Web Engineering", true);
        Course cs2     = new ElectiveCourse("CS2", "Program Elective (2)", 3, 8, "NONE", "CS Major Elective", 7);
        Course cs398   = new CoreCourse("CS398", "Graduation Project (1)", 2, 8, "CS285", "Capstone Project", false);

        Course cs3     = new ElectiveCourse("CS3", "Program Elective (3)", 3, 9, "NONE", "CS Major Elective", 8);
        Course cs429   = new CoreCourse("CS429", "Introduction to Parallel Computing", 4, 9, "CS226", "Visual & Parallel Computing", true);
        Course cyb435  = new CoreCourse("CYB435", "Computer Security", 4, 9, "COE236", "Networks & Security", true);
        Course cs499   = new CoreCourse("CS499", "Graduation Project (2)", 3, 9, "CS398", "Capstone Project", false);

        Course cs498   = new CoreCourse("CS498", "Cooperative Training (CO-OP)", 6, 10, "CS398", "Field Training", false);

        Course[] allCourses = {
            phys103, eng101, gs101, math105, cs111,
            cs112, gs104, eng102, env101, stat103,
            gs111, engl103, math106, cs163, cs113,
            math243, gs112, engl104, coe113, cs114,
            fe1, gse1, engl214, coe124, cs205, cs285,
            cs226, cs276, ai226, is377, gse2,
            cs307, cs387, stat307, is275, gse3, coe236,
            cs358, cs1, cs318, cs2, cs398,
            cs3, cs429, cyb435, cs499,
            cs498
        };
        for (Course c : allCourses) {
            addCourse(c);
        }

        
        addEquivalency(new CourseEquivalency("Computer Information Systems (CIS)", "CIS113", "Object-Oriented Programming", 4, cs113, 2.0));
        addEquivalency(new CourseEquivalency("Computer Engineering (COE)", "COE110", "Digital Systems Design", 4, coe113, 2.0));
        addEquivalency(new CourseEquivalency("Computer Information Systems (CIS)", "CIS276", "Database Management Systems", 4, cs276, 2.5));
        addEquivalency(new CourseEquivalency("Computer Engineering (COE)", "COE230", "Data Communications & Networks", 4, coe236, 2.5));
    }
}
