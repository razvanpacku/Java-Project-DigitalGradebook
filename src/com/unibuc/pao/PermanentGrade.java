package com.unibuc.pao;

public class PermanentGrade implements HasPrimaryKey{
    private int id;

    private final Student student;
    private final Course course;
    private final int grade;

    public PermanentGrade(int id, Student student, Course course, int grade) {
        this.id = id;
        this.student = student;
        this.course = course;
        this.grade = grade;
    }

    @Override
    public int getId() {
        return id;
    }

    public Student getStudent() {
        return student;
    }

    public Course getCourse() {
        return course;
    }

    public int getGrade() {
        return grade;
    }
}
