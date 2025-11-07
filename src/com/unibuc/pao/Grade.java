package com.unibuc.pao;

import java.sql.Time;

public class Grade implements HasPrimaryKey {
    private int id;

    private final GroupCourse groupCourse;
    private final Student student;

    private int grade;
    private Time time;

    public Grade(int id, GroupCourse groupCourse, Student student) {
        this.id = id;
        this.groupCourse = groupCourse;
        this.student = student;

        ///-1 means the student hasn't been graded yet
        grade = -1;
        time = null;
    }

    public Grade(int id, GroupCourse groupCourse, Student student, int grade, Time time) {
        this.id = id;
        this.groupCourse = groupCourse;
        this.student = student;
        this.grade = grade;
        this.time = time;
    }

    @Override
    public int getId() {
        return id;
    }

    public GroupCourse getGroupCourse() {
        return groupCourse;
    }

    public Student getStudent() {
        return student;
    }

    public Time getTime() {
        return time;
    }

    public int getGrade() {
        return grade;
    }
    public String getGradeString() {
        if(grade == -1) {
            return "unassigned";
        }
        else{
            return Integer.toString(grade);
        }
    }

    public void setGrade(int grade) {
        this.grade = grade;
        this.time = new Time(System.currentTimeMillis());
    }
}
