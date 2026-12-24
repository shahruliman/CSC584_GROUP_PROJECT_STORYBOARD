package com.uconnect.bean;

import java.sql.Timestamp;

public class Student implements java.io.Serializable {

    private int studentId;
    private String studentNo;
    private String fullName;
    private String email;
    private String passwordHash;
    private String program;
    private String phone;
    private Timestamp createdAt;

    public Student() { }

    public int getStudentId() {
        return studentId;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getProgram() {
        return program;
    }

    public String getPhone() {
        return phone;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setProgram(String program) {
        this.program = program;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

}
