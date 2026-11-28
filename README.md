# Taibah Plan Advisor — Smart Study Plan & Equivalency System

An interactive Java & JavaFX academic advising desktop application built for **CS113 (Object-Oriented Programming)** at **Taibah University — College of Computer Science and Engineering (CCSE)**.

## Key Features
- **Complete B.Sc. Computer Science Curriculum:** Covers all 47 courses (152 credit hours across 10 levels) with real-time prerequisite validation (`Completed`, `Available`, `Locked`).
- **Smart Next-Term Scheduler:** Recommends conflict-free semester schedules up to 12, 15, or 18 credit hours.
- **Course Equivalency Evaluator:** Automates credit transfer evaluation between CCSE majors with GPA and credit-hour validation.
- **Student Profile & GPA Simulator:** Live simulation mode to test different academic levels, transfer tracks, and custom GPAs.
- **Report Persistence:** Exports and loads structured advising reports to/from local `.txt` files, paired with Dark/Light mode support.

## Architecture & OOP Concepts (`com.taibah.advisor`)
- **`model`:** `Evaluatable` (Interface), `Course` (Abstract), `CoreCourse`, `ElectiveCourse`, `AcademicPlan`, `CourseEquivalency`, `StudentRecord`, `TranscriptSummary`, and `PlanAdvisorException`.
- **`persistence`:** `PlanStorageManager` (File I/O).
- **`ui`:** `PlanAdvisorApp` (JavaFX GUI).
