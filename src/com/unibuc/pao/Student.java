package com.unibuc.pao;

public class Student extends User {
    private Group group;
    private final int joinYear;

    public Student(int id, String username, String email, String password, String firstName, String lastName, Group group, int joinYear) {
        super(id, username, email, password, firstName, lastName, Role.STUDENT);
        this.group = group;
        this.joinYear = joinYear;
    }

    @Override
    public String toString() {
        return super.toString() +
                "\nGroup: " + group +
                "\nJoin Year: " + joinYear;
    }

    public Group getGroup() {
        return group;
    }
    public void setGroup(Group group) {
        this.group = group;
    }
    public int getJoinYear() {
        return joinYear;
    }


}
