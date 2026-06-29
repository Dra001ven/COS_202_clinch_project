package com.elizade.cbt.dao;

import com.elizade.cbt.models.Attendance;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class AttendanceDAO {

    private final JdbcTemplate jdbc;

    public AttendanceDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Row Mapper
    private final RowMapper<Attendance> mapper = (rs, rowNum) -> {
        Attendance a = new Attendance();
        a.setMatNo(rs.getString("mat_no"));
        a.setFullName(rs.getString("full_name"));
        a.setDeptCode(rs.getString("dept_code"));
        a.setLevel(rs.getInt("level"));
        a.setEmail(rs.getString("email"));
        a.setExamId(rs.getString("exam_id"));
        a.setCourseCode(rs.getString("course_code"));
        a.setStatus(rs.getString("status"));
        a.setStartTime(rs.getString("start_time"));
        a.setSubmitTime(rs.getString("submit_time"));
        a.setCarryover(rs.getInt("is_carryover") == 1);
        a.setCoFrom(rs.getString("co_from"));
        a.setActualLevel(rs.getInt("level")); // same as level in roster
        return a;
    };

    // Get full attendance sheet for an exam
    // Uses LEFT JOIN (not JOIN) for students and course_registrations so a
    // student is never silently dropped from the table just because a
    // registration row is missing or incomplete. Every row present in
    // attendance for this examId will always appear here.
    public List<Attendance> getAttendanceByExam(String examId) {
        String sql = """
            SELECT
                a.mat_no,
                COALESCE(s.full_name, '(unknown student)') AS full_name,
                COALESCE(s.dept_code, '')  AS dept_code,
                COALESCE(s.level, 0)       AS level,
                COALESCE(s.email, '')      AS email,
                a.exam_id, a.course_code, a.status, a.start_time, a.submit_time,
                COALESCE(cr.is_carryover, 0)  AS is_carryover,
                COALESCE(cr.co_from, '')      AS co_from
            FROM attendance a
            LEFT JOIN students s          ON a.mat_no = s.mat_no
            LEFT JOIN course_registrations cr
                ON a.mat_no = cr.mat_no AND a.course_code = cr.course_code
            WHERE a.exam_id = ?
            ORDER BY is_carryover ASC, dept_code, level, full_name
            """;
        return jdbc.query(sql, mapper, examId);
    }

    // Mark student as Started
    public int markStarted(String examId, String matNo) {
        String sql = """
            UPDATE attendance
            SET status = 'Started',
                start_time = datetime('now','localtime')
            WHERE exam_id = ? AND mat_no = ? AND status = 'Absent'
            """;
        return jdbc.update(sql, examId, matNo);
    }

    // Mark student as Submitted
    public int markSubmitted(String examId, String matNo) {
        String sql = """
            UPDATE attendance
            SET status = 'Submitted',
                submit_time = datetime('now','localtime')
            WHERE exam_id = ? AND mat_no = ?
              AND status IN ('Started','Absent')
            """;
        return jdbc.update(sql, examId, matNo);
    }

    // Get summary stats for an exam
    // Uses LEFT JOIN on course_registrations so the total always equals the
    // actual number of attendance rows for this exam, even if a
    // registration record is missing for one of them.
    public AttendanceSummary getSummary(String examId) {
        String sql = """
            SELECT
                COUNT(*) AS total,
                SUM(CASE WHEN a.status = 'Submitted' THEN 1 ELSE 0 END) AS submitted,
                SUM(CASE WHEN a.status = 'Started'   THEN 1 ELSE 0 END) AS started,
                SUM(CASE WHEN a.status = 'Absent'    THEN 1 ELSE 0 END) AS absent,
                SUM(COALESCE(cr.is_carryover, 0)) AS co_count
            FROM attendance a
            LEFT JOIN course_registrations cr
                ON a.mat_no = cr.mat_no AND a.course_code = cr.course_code
            WHERE a.exam_id = ?
            """;
        return jdbc.queryForObject(sql, (rs, rn) -> {
            AttendanceSummary s = new AttendanceSummary();
            s.total     = rs.getInt("total");
            s.submitted = rs.getInt("submitted");
            s.started   = rs.getInt("started");
            s.absent    = rs.getInt("absent");
            s.coCount   = rs.getInt("co_count");
            s.regular   = s.total - s.coCount;
            return s;
        }, examId);
    }

    // Reset every attendance row (all exams) back to Absent with no
    // start_time or submit_time. Used both on backend startup and by the
    // manual Reset button, so every fresh load starts from a clean slate.
    public int resetAllToAbsent() {
        String sql = """
            UPDATE attendance
            SET status = 'Absent', start_time = NULL, submit_time = NULL
            """;
        return jdbc.update(sql);
    }

    // Inner class for summary response
    public static class AttendanceSummary {
        public int total, submitted, started, absent, coCount, regular;
    }
}
