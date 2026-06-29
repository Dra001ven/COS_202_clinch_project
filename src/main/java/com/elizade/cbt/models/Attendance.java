package com.elizade.cbt.models;

public class Attendance {
    private String matNo;
    private String fullName;
    private String deptCode;
    private int    level;
    private String email;
    private String examId;
    private String courseCode;
    private String status;       // Absent | Started | Submitted
    private String startTime;
    private String submitTime;
    private boolean isCarryover;
    private String  coFrom;
    private int     actualLevel;

    public Attendance() {}

    // Getters & Setters
    public String getMatNo()              { return matNo; }
    public void   setMatNo(String v)      { this.matNo = v; }

    public String getFullName()           { return fullName; }
    public void   setFullName(String v)   { this.fullName = v; }

    public String getDeptCode()           { return deptCode; }
    public void   setDeptCode(String v)   { this.deptCode = v; }

    public int    getLevel()              { return level; }
    public void   setLevel(int v)         { this.level = v; }

    public String getEmail()              { return email; }
    public void   setEmail(String v)      { this.email = v; }

    public String getExamId()             { return examId; }
    public void   setExamId(String v)     { this.examId = v; }

    public String getCourseCode()         { return courseCode; }
    public void   setCourseCode(String v) { this.courseCode = v; }

    public String getStatus()             { return status; }
    public void   setStatus(String v)     { this.status = v; }

    public String getStartTime()          { return startTime; }
    public void   setStartTime(String v)  { this.startTime = v; }

    public String getSubmitTime()         { return submitTime; }
    public void   setSubmitTime(String v) { this.submitTime = v; }

    public boolean isCarryover()          { return isCarryover; }
    public void    setCarryover(boolean v){ this.isCarryover = v; }

    public String getCoFrom()             { return coFrom; }
    public void   setCoFrom(String v)     { this.coFrom = v; }

    public int    getActualLevel()        { return actualLevel; }
    public void   setActualLevel(int v)   { this.actualLevel = v; }
}
