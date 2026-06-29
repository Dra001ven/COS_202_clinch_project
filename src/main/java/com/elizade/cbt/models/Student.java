package com.elizade.cbt.models;

public class Student {
    private String matNo;
    private String fullName;
    private String deptCode;
    private int level;
    private String email;
    private String phone;

    public Student() {}

    public Student(String matNo, String fullName, String deptCode, int level, String email, String phone) {
        this.matNo = matNo;
        this.fullName = fullName;
        this.deptCode = deptCode;
        this.level = level;
        this.email = email;
        this.phone = phone;
    }

    public String getMatNo()            { return matNo; }
    public void setMatNo(String v)      { this.matNo = v; }
    public String getFullName()         { return fullName; }
    public void setFullName(String v)   { this.fullName = v; }
    public String getDeptCode()         { return deptCode; }
    public void setDeptCode(String v)   { this.deptCode = v; }
    public int getLevel()               { return level; }
    public void setLevel(int v)         { this.level = v; }
    public String getEmail()            { return email; }
    public void setEmail(String v)      { this.email = v; }
    public String getPhone()            { return phone; }
    public void setPhone(String v)      { this.phone = v; }
}
