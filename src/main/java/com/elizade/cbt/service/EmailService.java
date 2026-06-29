package com.elizade.cbt.service;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // Send attendance Excel to lecturer
    public void sendAttendanceReport(
            String toEmail,
            String lecturerName,
            String courseCode,
            String courseTitle,
            String examDate,
            int submitted,
            int total,
            int coCount,
            String excelFilePath
    ) throws MessagingException {

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setTo(toEmail);
        helper.setSubject("CBT Attendance Report " + courseCode + " | " + examDate);

        // Email body (HTML)
        int absent = total - submitted;
        int pct    = total > 0 ? Math.round((float) submitted / total * 100) : 0;
        String generated = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm"));

        String body = """
            <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; background: #f9f9f9; border-radius: 10px; overflow: hidden; border: 1px solid #ddd;">
                <div style="background: #2D0A0A; padding: 24px; text-align: center;">
                    <h1 style="color: #F5A623; margin: 0; font-size: 20px;">Elizade University</h1>
                    <p style="color: #A08070; margin: 6px 0 0; font-size: 13px;">CBT Attendance System</p>
                </div>
                <div style="padding: 24px;">
                    <p style="color: #333;">Dear <strong>%s</strong>,</p>
                    <p style="color: #555; font-size: 14px;">Please find attached the CBT attendance report for:</p>

                    <div style="background: #fff; border: 1px solid #ddd; border-radius: 8px; padding: 16px; margin: 16px 0;">
                        <table style="width: 100%%; border-collapse: collapse;">
                            <tr><td style="padding: 6px 0; color: #888; font-size: 13px;">Course</td><td style="font-weight: bold; color: #333;">%s %s</td></tr>
                            <tr><td style="padding: 6px 0; color: #888; font-size: 13px;">Exam Date</td><td style="font-weight: bold; color: #333;">%s</td></tr>
                            <tr><td style="padding: 6px 0; color: #888; font-size: 13px;">Session</td><td style="font-weight: bold; color: #333;">2025/2026 Second Semester</td></tr>
                        </table>
                    </div>

                    <div style="display: flex; gap: 10px; margin: 16px 0;">
                        <div style="flex: 1; background: #0D3320; border-radius: 8px; padding: 14px; text-align: center;">
                            <div style="color: #27AE60; font-size: 28px; font-weight: bold;">%d</div>
                            <div style="color: #aaa; font-size: 12px; margin-top: 4px;">Submitted</div>
                        </div>
                        <div style="flex: 1; background: #3D0D0D; border-radius: 8px; padding: 14px; text-align: center;">
                            <div style="color: #C0392B; font-size: 28px; font-weight: bold;">%d</div>
                            <div style="color: #aaa; font-size: 12px; margin-top: 4px;">Absent</div>
                        </div>
                        <div style="flex: 1; background: #1E0A2E; border-radius: 8px; padding: 14px; text-align: center;">
                            <div style="color: #9B59B6; font-size: 28px; font-weight: bold;">%d</div>
                            <div style="color: #aaa; font-size: 12px; margin-top: 4px;">Carryover (CO)</div>
                        </div>
                        <div style="flex: 1; background: #2D2000; border-radius: 8px; padding: 14px; text-align: center;">
                            <div style="color: #F5A623; font-size: 28px; font-weight: bold;">%d%%</div>
                            <div style="color: #aaa; font-size: 12px; margin-top: 4px;">Submission Rate</div>
                        </div>
                    </div>

                    <p style="color: #555; font-size: 13px;">The full attendance sheet is attached as an Excel file (.xlsx). It contains two sheets: <strong>Attendance</strong> (full list) and <strong>Summary</strong>.</p>
                    <p style="color: #888; font-size: 12px; margin-top: 20px; border-top: 1px solid #eee; padding-top: 12px;">Generated: %s | Elizade University ICT Department</p>
                </div>
            </div>
            """.formatted(
                lecturerName, courseCode, courseTitle, examDate,
                submitted, absent, coCount, pct, generated
        );

        helper.setText(body, true);

        // Attach the Excel file
        File attachment = new File(excelFilePath);
        if (attachment.exists()) {
            helper.addAttachment(attachment.getName(), attachment);
        }

        mailSender.send(message);
    }
}
