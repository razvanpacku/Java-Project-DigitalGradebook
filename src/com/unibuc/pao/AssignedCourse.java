package com.unibuc.pao;

public class AssignedCourse {
    private final Group group;
    private final Course course;

    private final Teacher teacher;
    private String info;

    public AssignedCourse(Group group, Course course, Teacher teacher) {
        this.group = group;
        this.course = course;
        this.teacher = teacher;
        this.info = "";
    }

    public AssignedCourse(Group group, Course course, Teacher teacher, String info) {
        this.group = group;
        this.course = course;
        this.teacher = teacher;
        this.info = info;
    }

    public Group getGroup() {
        return group;
    }

    public Course getCourse() {
        return course;
    }

    public Teacher getTeacher() {
        return teacher;
    }

    public String getInfo() {
        return info;
    }
    public void setInfo(String info, User requester) throws InvalidUserException {
        if(teacher.getId() != requester.getId() && requester.getRole() == Role.ADMIN){
            throw new InvalidUserException("Missing privileges");
        }
        this.info = info;
    }
}
