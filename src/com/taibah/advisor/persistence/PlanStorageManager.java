package com.taibah.advisor.persistence;

import com.taibah.advisor.model.AcademicPlan;
import com.taibah.advisor.model.Course;
import com.taibah.advisor.model.PlanAdvisorException;
import com.taibah.advisor.model.StudentRecord;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class PlanStorageManager {

    public void saveAdvisingReport(StudentRecord student, AcademicPlan plan, String filePath) throws IOException {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IOException("Target file path cannot be empty.");
        }

        File file = new File(filePath);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            if (!parent.mkdirs()) {
                throw new IOException("Failed to create output directory: " + parent.getAbsolutePath());
            }
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("STUDENT_HEADER;" + student.getStudentId() + ";" + student.getStudentName() +
                         ";" + student.getMajorName() + ";" + student.getCurrentLevel() + ";" + student.isTransferStudent());
            writer.newLine();

            List<String> logs = student.getCompletionLogs();
            for (int i = 0; i < logs.size(); i++) {
                writer.write("TRANSCRIPT_LOG;" + logs.get(i));
                writer.newLine();
            }

            List<Course> recommended = plan.recommendCourses(student, 18);
            for (int i = 0; i < recommended.size(); i++) {
                Course c = recommended.get(i);
                writer.write("RECOMMENDED_NEXT;" + c.getCourseCode() + ";" + c.getCourseName() + ";" + c.getCreditHours());
                writer.newLine();
            }
        }
    }

    public StudentRecord loadStudentRecord(String filePath, AcademicPlan plan) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new IOException("Advising file does not exist at: " + file.getAbsolutePath());
        }

        StudentRecord loadedStudent = null;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNum = 0;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(";");
                if (parts[0].equals("STUDENT_HEADER")) {
                    if (parts.length < 6) {
                        throw new IOException("Invalid STUDENT_HEADER format at line " + lineNum);
                    }
                    int level = Integer.parseInt(parts[4]);
                    boolean transfer = Boolean.parseBoolean(parts[5]);
                    loadedStudent = new StudentRecord(parts[1], parts[2], parts[3], level, transfer);
                } else if (parts[0].equals("TRANSCRIPT_LOG") && loadedStudent != null && parts.length >= 2) {
                    String logEntry = parts[1];
                    boolean isEquated = logEntry.startsWith("[EQUATED]");
                    int startIdx = logEntry.indexOf("] ");
                    int endIdx = logEntry.indexOf(" - ");
                    if (startIdx != -1 && endIdx > startIdx) {
                        String code = logEntry.substring(startIdx + 2, endIdx).trim();
                        Course c = plan.findCourseByCode(code);
                        if (c != null) {
                            try {
                                loadedStudent.addCompletedCourse(c, 4.5, isEquated, "(Loaded from file)");
                            } catch (PlanAdvisorException ignored) {
                            }
                        }
                    }
                }
            }
        } catch (NumberFormatException ex) {
            throw new IOException("Corrupted numeric value inside advising file.", ex);
        }

        if (loadedStudent == null) {
            throw new IOException("No valid student header found in file.");
        }
        return loadedStudent;
    }
}
