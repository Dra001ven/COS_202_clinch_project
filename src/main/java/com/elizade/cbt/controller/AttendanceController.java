package com.elizade.cbt.controller;

import com.elizade.cbt.dao.AttendanceDAO;
import com.elizade.cbt.dao.AttendanceDAO.AttendanceSummary;
import com.elizade.cbt.dao.ExamDAO;
import com.elizade.cbt.models.*;
import com.elizade.cbt.service.EmailService;
import com.elizade.cbt.service.ExcelExportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
public class AttendanceController {

    private final AttendanceDAO  attendanceDAO;
    private final ExamDAO        examDAO;
    private final ExcelExportService excelService;
    private final EmailService   emailService;

    public AttendanceController(AttendanceDAO a, ExamDAO e,
                                ExcelExportService ex, EmailService em) {
        this.attendanceDAO = a;
        this.examDAO       = e;
        this.excelService  = ex;
        this.emailService  = em;
    }

    @GetMapping("/exams")
    public ResponseEntity<List<Exam>> getExams() {
        return ResponseEntity.ok(examDAO.getAllExams());
    }

    @GetMapping("/attendance")
    public ResponseEntity<List<Attendance>> getAttendance(@RequestParam String examId) {
        return ResponseEntity.ok(attendanceDAO.getAttendanceByExam(examId));
    }

    @GetMapping("/attendance/summary")
    public ResponseEntity<AttendanceSummary> getSummary(@RequestParam String examId) {
        return ResponseEntity.ok(attendanceDAO.getSummary(examId));
    }

    @PostMapping("/attendance/start")
    public ResponseEntity<Map<String, Object>> markStarted(
            @RequestBody Map<String, String> body) {
        String examId = body.get("examId");
        String matNo  = body.get("matNo");
        int updated   = attendanceDAO.markStarted(examId, matNo);
        Map<String, Object> res = new HashMap<>();
        res.put("success", updated > 0);
        res.put("matNo",   matNo);
        res.put("status",  "Started");
        res.put("message", updated > 0 ? "Exam started for " + matNo : "Could not update");
        return ResponseEntity.ok(res);
    }

    @PostMapping("/attendance/submit")
    public ResponseEntity<Map<String, Object>> markSubmitted(
            @RequestBody Map<String, String> body) {
        String examId = body.get("examId");
        String matNo  = body.get("matNo");
        int updated   = attendanceDAO.markSubmitted(examId, matNo);
        Map<String, Object> res = new HashMap<>();
        res.put("success", updated > 0);
        res.put("matNo",   matNo);
        res.put("status",  "Submitted");
        res.put("message", updated > 0 ? "Submission recorded for " + matNo : "Could not update");
        return ResponseEntity.ok(res);
    }

    // Resets every exam's attendance back to Absent. Same action the
    // backend already runs automatically on startup, exposed here so it
    // can also be triggered on demand without restarting the server.
    @PostMapping("/attendance/reset")
    public ResponseEntity<Map<String, Object>> resetAttendance() {
        int updated = attendanceDAO.resetAllToAbsent();
        Map<String, Object> res = new HashMap<>();
        res.put("success", true);
        res.put("updated", updated);
        res.put("message", "Reset " + updated + " attendance records back to Absent");
        return ResponseEntity.ok(res);
    }

    @GetMapping("/lecturers")
    public ResponseEntity<List<Lecturer>> getLecturers() {
        return ResponseEntity.ok(examDAO.getAllLecturers());
    }

    @GetMapping("/lecturers/search")
    public ResponseEntity<List<Lecturer>> searchLecturers(@RequestParam String q) {
        return ResponseEntity.ok(examDAO.searchLecturers(q));
    }

    @PostMapping("/export-and-send")
    public ResponseEntity<Map<String, Object>> exportAndSend(
            @RequestBody Map<String, String> body) {
        Map<String, Object> res = new HashMap<>();
        try {
            String examId      = body.get("examId");
            String courseCode  = body.get("courseCode");
            String courseTitle = body.get("courseTitle");
            String examDate    = body.get("examDate");
            String lecEmail    = body.get("lecturerEmail");
            String lecName     = body.get("lecturerName");
            String filePath = excelService.generateExcel(examId, courseCode, courseTitle, examDate);
            AttendanceSummary summary = attendanceDAO.getSummary(examId);
            emailService.sendAttendanceReport(
                lecEmail, lecName, courseCode, courseTitle, examDate,
                summary.submitted, summary.total, summary.coCount, filePath
            );
            res.put("success",   true);
            res.put("message",   "Report sent to " + lecEmail);
            res.put("file",      filePath);
            res.put("submitted", summary.submitted);
            res.put("total",     summary.total);
            return ResponseEntity.ok(res);
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", "Error: " + e.getMessage());
            return ResponseEntity.status(500).body(res);
        }
    }

    @PostMapping("/export-only")
    public ResponseEntity<Map<String, Object>> exportOnly(
            @RequestBody Map<String, String> body) {
        Map<String, Object> res = new HashMap<>();
        try {
            String filePath = excelService.generateExcel(
                body.get("examId"), body.get("courseCode"),
                body.get("courseTitle"), body.get("examDate")
            );
            res.put("success", true);
            res.put("file",    filePath);
            res.put("message", "Excel generated at: " + filePath);
            return ResponseEntity.ok(res);
        } catch (Exception e) {
            res.put("success", false);
            res.put("message", e.getMessage());
            return ResponseEntity.status(500).body(res);
        }
    }
}