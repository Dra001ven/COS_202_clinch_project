package com.elizade.cbt.service;

import com.elizade.cbt.dao.AttendanceDAO;
import com.elizade.cbt.models.Attendance;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ExcelExportService {

    private final AttendanceDAO attendanceDAO;

    @Value("${app.output.dir:output/}")
    private String outputDir;

    public ExcelExportService(AttendanceDAO attendanceDAO) {
        this.attendanceDAO = attendanceDAO;
    }

    // Generate Excel file and return its path
    public String generateExcel(String examId, String courseCode, String courseTitle, String examDate) throws IOException {

        List<Attendance> records = attendanceDAO.getAttendanceByExam(examId);
        AttendanceDAO.AttendanceSummary summary = attendanceDAO.getSummary(examId);

        XSSFWorkbook workbook = new XSSFWorkbook();

        // Styles
        XSSFCellStyle headerStyle = workbook.createCellStyle();
        XSSFFont headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 11);
        headerFont.setColor(IndexedColors.WHITE.getIndex());
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(new XSSFColor(new byte[]{(byte)45,(byte)10,(byte)10}, null));
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);

        XSSFCellStyle titleStyle = workbook.createCellStyle();
        XSSFFont titleFont = workbook.createFont();
        titleFont.setBold(true);
        titleFont.setFontHeightInPoints((short) 14);
        titleStyle.setFont(titleFont);
        titleStyle.setAlignment(HorizontalAlignment.CENTER);

        XSSFCellStyle submittedStyle = workbook.createCellStyle();
        submittedStyle.setFillForegroundColor(new XSSFColor(new byte[]{(byte)13,(byte)51,(byte)32}, null));
        submittedStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        XSSFFont greenFont = workbook.createFont();
        greenFont.setColor(new XSSFColor(new byte[]{(byte)39,(byte)174,(byte)96}, null));
        greenFont.setBold(true);
        submittedStyle.setFont(greenFont);

        XSSFCellStyle absentStyle = workbook.createCellStyle();
        absentStyle.setFillForegroundColor(new XSSFColor(new byte[]{(byte)61,(byte)13,(byte)13}, null));
        absentStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        XSSFFont redFont = workbook.createFont();
        redFont.setColor(new XSSFColor(new byte[]{(byte)192,(byte)57,(byte)43}, null));
        redFont.setBold(true);
        absentStyle.setFont(redFont);

        XSSFCellStyle coStyle = workbook.createCellStyle();
        coStyle.setFillForegroundColor(new XSSFColor(new byte[]{(byte)30,(byte)10,(byte)46}, null));
        coStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        XSSFFont coFont = workbook.createFont();
        coFont.setColor(new XSSFColor(new byte[]{(byte)155,(byte)89,(byte)182}, null));
        coStyle.setFont(coFont);

        XSSFCellStyle normalStyle = workbook.createCellStyle();
        normalStyle.setBorderBottom(BorderStyle.THIN);
        normalStyle.setBorderLeft(BorderStyle.THIN);
        normalStyle.setBorderRight(BorderStyle.THIN);

        XSSFCellStyle summaryLabelStyle = workbook.createCellStyle();
        XSSFFont boldFont = workbook.createFont();
        boldFont.setBold(true);
        summaryLabelStyle.setFont(boldFont);

        // SHEET 1: Attendance
        XSSFSheet sheet = workbook.createSheet("Attendance");
        sheet.setColumnWidth(0, 4 * 256);   // #
        sheet.setColumnWidth(1, 18 * 256);  // Mat No
        sheet.setColumnWidth(2, 28 * 256);  // Full Name
        sheet.setColumnWidth(3, 8 * 256);   // Dept
        sheet.setColumnWidth(4, 8 * 256);   // Level
        sheet.setColumnWidth(5, 12 * 256);  // Type
        sheet.setColumnWidth(6, 14 * 256);  // Status
        sheet.setColumnWidth(7, 20 * 256);  // Start Time
        sheet.setColumnWidth(8, 20 * 256);  // Submit Time
        sheet.setColumnWidth(9, 18 * 256);  // Email

        int rowNum = 0;

        // Title rows
        Row titleRow = sheet.createRow(rowNum++);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("ELIZADE UNIVERSITY CBT ATTENDANCE REPORT");
        titleCell.setCellStyle(titleStyle);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 9));

        Row subTitleRow = sheet.createRow(rowNum++);
        Cell subTitleCell = subTitleRow.createCell(0);
        subTitleCell.setCellValue(courseCode + " " + courseTitle + " | " + examDate + " | Session: 2025/2026");
        sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 9));

        rowNum++; // blank row

        // Column headers
        Row headerRow = sheet.createRow(rowNum++);
        String[] headers = {"#","Mat No","Full Name","Dept","Level","Type","Status","Start Time","Submit Time","Email"};
        for (int i = 0; i < headers.length; i++) {
            Cell c = headerRow.createCell(i);
            c.setCellValue(headers[i]);
            c.setCellStyle(headerStyle);
        }

        // Data rows
        int idx = 1;
        for (Attendance a : records) {
            Row row = sheet.createRow(rowNum++);

            boolean isCO = a.isCarryover();
            boolean submitted = "Submitted".equals(a.getStatus());
            boolean absent    = "Absent".equals(a.getStatus());

            row.createCell(0).setCellValue(idx++);
            row.createCell(1).setCellValue(a.getMatNo());
            row.createCell(2).setCellValue(a.getFullName());
            row.createCell(3).setCellValue(a.getDeptCode());
            row.createCell(4).setCellValue(a.getLevel());
            row.createCell(5).setCellValue(isCO ? "CO (" + a.getCoFrom() + ")" : "Regular");
            Cell statusCell = row.createCell(6);
            statusCell.setCellValue(a.getStatus());
            if (submitted) statusCell.setCellStyle(submittedStyle);
            else if (absent) statusCell.setCellStyle(absentStyle);
            row.createCell(7).setCellValue(a.getStartTime()  != null ? a.getStartTime()  : "N/A");
            row.createCell(8).setCellValue(a.getSubmitTime() != null ? a.getSubmitTime() : "N/A");
            row.createCell(9).setCellValue(a.getEmail());

            // Highlight CO rows
            if (isCO) {
                for (int c = 0; c < 5; c++) {
                    if (row.getCell(c) != null) row.getCell(c).setCellStyle(coStyle);
                }
            }
        }

        // SHEET 2: Summary
        XSSFSheet summarySheet = workbook.createSheet("Summary");
        summarySheet.setColumnWidth(0, 30 * 256);
        summarySheet.setColumnWidth(1, 15 * 256);

        int sr = 0;
        summarySheet.createRow(sr++).createCell(0).setCellValue("EXAM ATTENDANCE SUMMARY");
        sr++; // blank

        String[][] summaryData = {
            {"Course Code",        courseCode},
            {"Course Title",       courseTitle},
            {"Exam Date",          examDate},
            {"Session",            "2025/2026"},
            {"Semester",           "Second"},
            {"",""},
            {"Total Registered",   String.valueOf(summary.total)},
            {"Regular Students",   String.valueOf(summary.regular)},
            {"Carryover (CO)",     String.valueOf(summary.coCount)},
            {"",""},
            {"Submitted",          String.valueOf(summary.submitted)},
            {"In Progress",        String.valueOf(summary.started)},
            {"Absent",             String.valueOf(summary.absent)},
            {"",""},
            {"Submission Rate",    Math.round((double) summary.submitted / summary.total * 100) + "%"},
            {"Generated",          LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm"))}
        };

        for (String[] row : summaryData) {
            Row r = summarySheet.createRow(sr++);
            Cell label = r.createCell(0);
            Cell value = r.createCell(1);
            label.setCellValue(row[0]);
            value.setCellValue(row[1]);
            if (!row[0].isEmpty()) label.setCellStyle(summaryLabelStyle);
        }

        // Save file
        new File(outputDir).mkdirs();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String filename  = outputDir + courseCode + "_attendance_" + timestamp + ".xlsx";

        try (FileOutputStream fos = new FileOutputStream(filename)) {
            workbook.write(fos);
        }
        workbook.close();

        return filename;
    }
}
