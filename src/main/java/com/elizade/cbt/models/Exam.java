package com.elizade.cbt.models;

public class Exam {
    private String examId;
    private String courseCode;
    private String courseTitle;
    private String examDate;
    private String startTime;
    private int    durationMin;
    private String venue;
    private String createdBy;
    private String lecturerName;
    private int    totalRegistered;
    private int    totalCO;

    public Exam() {}

    public String getExamId()               { return examId; }
    public void   setExamId(String v)       { this.examId = v; }

    public String getCourseCode()           { return courseCode; }
    public void   setCourseCode(String v)   { this.courseCode = v; }

    public String getCourseTitle()          { return courseTitle; }
    public void   setCourseTitle(String v)  { this.courseTitle = v; }

    public String getExamDate()             { return examDate; }
    public void   setExamDate(String v)     { this.examDate = v; }

    public String getStartTime()            { return startTime; }
    public void   setStartTime(String v)    { this.startTime = v; }

    public int    getDurationMin()          { return durationMin; }
    public void   setDurationMin(int v)     { this.durationMin = v; }

    public String getVenue()                { return venue; }
    public void   setVenue(String v)        { this.venue = v; }

    public String getCreatedBy()            { return createdBy; }
    public void   setCreatedBy(String v)    { this.createdBy = v; }

    public String getLecturerName()         { return lecturerName; }
    public void   setLecturerName(String v) { this.lecturerName = v; }

    public int    getTotalRegistered()      { return totalRegistered; }
    public void   setTotalRegistered(int v) { this.totalRegistered = v; }

    public int    getTotalCO()              { return totalCO; }
    public void   setTotalCO(int v)         { this.totalCO = v; }
}
