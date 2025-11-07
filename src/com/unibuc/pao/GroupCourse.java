package com.unibuc.pao;

import com.unibuc.pao.DAO.GradeDAO;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

public class GroupCourse implements HasPrimaryKey {
    private final int id;

    static private Database db;

    private final Group group;
    private final Course course;
    //private Map<Student, Grade> grades;

    public GroupCourse(int id, Group group, Course course) {
        this.id = id;
        this.course = course;
        this.group = group;
        //this.grades = null;
    }

    @Override
    public int getId() {
        return id;
    }

    public Group getGroup() {
        return group;
    }

    public Course getCourse() {
        return course;
    }

    /*
    public Grade getGrade(Student student) {
        return grades.get(student);
    }

    public Map<Student, Grade> getGrades() {
        if (grades == null) {
            loadGrades();
        }
        return grades;
    }

    private void loadGrades() {
        grades = new HashMap<>();
        List<Grade> existingGrades = GradeDAO.getGradesByGroupCourse(id);

        for (Grade grade : existingGrades) {
            grades.put(grade.getStudent(), grade);
        }

        Vector<User> students = db.getStudentsGroup(group);
        for (User u : students) {
            Student student = (Student) u;
            if (!grades.containsKey(student)) {
                GradeDAO.createGrade(this, student);

                Grade newGrade = new Grade(GradeDAO.getLastGradeID(), this, student);
                grades.put(student, newGrade);
            }
        }
    }

    public void refreshGrades() {
        grades = null;
        }

     */
    public static void connectDatabase(Database database) {
        db = database;
    }
}
