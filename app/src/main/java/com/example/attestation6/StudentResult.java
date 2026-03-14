package com.example.attestation6;


import java.util.Locale;

public class StudentResult {
    private String name;
    private String subject;
    private int grade;

    public StudentResult(String name, String subject, int grade) {
        this.name = name;
        this.subject = subject;
        this.grade = grade;
    }

    public String getName() { return name; }
    public String getSubject() { return subject; }
    public int getGrade() { return grade; }

    public void setName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            this.name = name.trim();
        }
    }

    public void setSubject(String subject) {
        if (subject != null && !subject.trim().isEmpty()) {
            this.subject = subject.trim();
        }
    }

    public void setGrade(int grade) {
        if (grade >= 2 && grade <= 5) {
            this.grade = grade;
        }
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s\n%s\nGrade: %d", name, subject, grade);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        StudentResult that = (StudentResult) obj;
        return name.equalsIgnoreCase(that.name) &&
                subject.equalsIgnoreCase(that.subject);
    }
}