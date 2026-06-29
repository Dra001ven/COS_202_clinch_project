package com.elizade.cbt.models;

public class Lecturer {
    private String staffId;
    private String fullName;
    private String deptCode;
    private String email;

    public Lecturer() {}

    public String getStaffId()          { return staffId; }
    public void   setStaffId(String v)  { this.staffId = v; }

    public String getFullName()         { return fullName; }
    public void   setFullName(String v) { this.fullName = v; }

    public String getDeptCode()         { return deptCode; }
    public void   setDeptCode(String v) { this.deptCode = v; }

    public String getEmail()            { return email; }
    public void   setEmail(String v)    { this.email = v; }
}
