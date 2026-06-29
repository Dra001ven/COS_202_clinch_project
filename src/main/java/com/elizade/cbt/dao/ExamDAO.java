package com.elizade.cbt.dao;

import com.elizade.cbt.models.Exam;
import com.elizade.cbt.models.Lecturer;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ExamDAO {

    private final JdbcTemplate jdbc;

    public ExamDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Get all exams with course title + lecturer name
    // Uses LEFT JOIN for lecturers so an exam never silently disappears
    // from the list just because created_by doesn't match a staff_id.
    public List<Exam> getAllExams() {
        String sql = """
            SELECT
                e.exam_id, e.course_code, c.course_title,
                e.exam_date, e.start_time, e.duration_min, e.venue,
                e.created_by, COALESCE(l.full_name, '(unassigned)') AS lecturer_name,
                COUNT(a.mat_no) AS total_registered,
                SUM(cr.is_carryover) AS total_co
            FROM exams e
            JOIN courses c         ON e.course_code = c.course_code
            LEFT JOIN lecturers l  ON e.created_by  = l.staff_id
            LEFT JOIN attendance a ON e.exam_id = a.exam_id
            LEFT JOIN course_registrations cr
                ON a.mat_no = cr.mat_no AND a.course_code = cr.course_code
            GROUP BY e.exam_id
            ORDER BY e.exam_date
            """;
        return jdbc.query(sql, (rs, rn) -> {
            Exam ex = new Exam();
            ex.setExamId(rs.getString("exam_id"));
            ex.setCourseCode(rs.getString("course_code"));
            ex.setCourseTitle(rs.getString("course_title"));
            ex.setExamDate(rs.getString("exam_date"));
            ex.setStartTime(rs.getString("start_time"));
            ex.setDurationMin(rs.getInt("duration_min"));
            ex.setVenue(rs.getString("venue"));
            ex.setCreatedBy(rs.getString("created_by"));
            ex.setLecturerName(rs.getString("lecturer_name"));
            ex.setTotalRegistered(rs.getInt("total_registered"));
            ex.setTotalCO(rs.getInt("total_co"));
            return ex;
        });
    }

    // Search lecturers by name
    public List<Lecturer> searchLecturers(String query) {
        String sql = """
            SELECT staff_id, full_name, dept_code, email
            FROM lecturers
            WHERE LOWER(full_name) LIKE LOWER(?)
            ORDER BY full_name
            """;
        return jdbc.query(sql, (rs, rn) -> {
            Lecturer l = new Lecturer();
            l.setStaffId(rs.getString("staff_id"));
            l.setFullName(rs.getString("full_name"));
            l.setDeptCode(rs.getString("dept_code"));
            l.setEmail(rs.getString("email"));
            return l;
        }, "%" + query + "%");
    }

    // Get all lecturers
    public List<Lecturer> getAllLecturers() {
        String sql = "SELECT staff_id, full_name, dept_code, email FROM lecturers ORDER BY full_name";
        return jdbc.query(sql, (rs, rn) -> {
            Lecturer l = new Lecturer();
            l.setStaffId(rs.getString("staff_id"));
            l.setFullName(rs.getString("full_name"));
            l.setDeptCode(rs.getString("dept_code"));
            l.setEmail(rs.getString("email"));
            return l;
        });
    }
}
