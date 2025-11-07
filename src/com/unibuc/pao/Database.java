package com.unibuc.pao;

import com.unibuc.pao.DAO.*;

import java.sql.Connection;
import java.util.Arrays;
import java.util.Optional;
import java.util.Vector;
import java.util.stream.Collectors;

public class Database {
    /// these are public as they will soon be replaced with an actual database and so that I don't have to write wrapper database functions for each collection here.
    /*
    public Vector<Course> courses;
    public final Vector<Group> groups;
    public Vector<User> users;
    public Vector<AssignedCourse> assignedCourses;
    public Vector<GroupCourse> groupCourses;
    public Vector<PermanentGrade> permanentGrades;
     */

    /// temp data before real database is added
    /*
    {
        GroupCourse.connectDatabase(this);

        courses = new Vector<>(Arrays.asList(
                new Course(1, 2, "Programarea avansata pe obiecte in Java"),
                new Course(2, 2, "Generic Course 1"),
                new Course(3, 1, "Generic Course 2")
        ));

        groups = new Vector<>(Arrays.asList(
                    new Group(1, 131),
                    new Group(2, 132),
                    new Group(3, 141),
                    new Group(4, 142),
                    new Group(5, 232),
                    new Group(6, 332)
        ));

        users = new Vector<>(Arrays.asList(
                    new Student(1,null, "pacurariu.razvanMihai@info.ro", "123456", "Razvan Mihai", "Pacurariu", getGroup(232), 2023),
                    new Student(2,null, "someone.else@info.ro", "123456", "Else", "Someone", getGroup(232), 2023),
                    new Student(3,null, "different.year@info.ro", "123456", "Year", "Different", getGroup(141), 2024),
                    new Student(4,null, "different.group@info.ro", "123456", "Group", "Different", getGroup(131), 2024),
                    new Teacher(5,null, "radu.boriga@info.ro", "123456", "Radu", "Boriga"),
                    new Teacher(6,null, "prof1@info.ro", "123456", "Prof", "One"),
                    new Teacher(7,null, "prof2@info.ro", "123456", "Prof", "Two"),
                    new Teacher(8,null, "prof3@info.ro", "123456", "Prof", "Three"),
                    new Teacher(9,null, "prof4@info.ro", "123456", "Prof", "Four"),
                    new Admin(10,"admin", "admin@info.ro", "Admin01pa55", "Mihaita", "Dragan")
        ));

        assignedCourses = new Vector<>(Arrays.asList(
                new AssignedCourse(getGroup(232), getCourse("Programarea avansata pe obiecte in Java"),(Teacher) getUser("radu.boriga@info.ro")),
                new AssignedCourse(getGroup(232), getCourse("Generic Course 1"), (Teacher) getUser("prof1@info.ro")),
                new AssignedCourse(getGroup(141), getCourse("Generic Course 2"), (Teacher) getUser("prof2@info.ro")),
                new AssignedCourse(getGroup(131), getCourse("Generic Course 2"), (Teacher) getUser("prof3@info.ro"))
        ));


        groupCourses = new Vector<>(Arrays.asList(
                new GroupCourse(1, getGroup(232), getCourse("Programarea avansata pe obiecte in Java")),
                new GroupCourse(2, getGroup(232), getCourse("Generic Course 1")),
                new GroupCourse(3, getGroup(141), getCourse("Generic Course 2")),
                new GroupCourse(4, getGroup(131), getCourse("Generic Course 2")),
                new GroupCourse(5, getGroup(132), getCourse("Generic Course 2"))
        ));


        //getStudentGrade((Student)getUser("pacurariu.razvanMihai@info.ro"), getCourse("Programarea avansata pe obiecte in Java")).setGrade(10);

        permanentGrades = new Vector<>(Arrays.asList(
                new PermanentGrade(1,(Student)getUser("pacurariu.razvanMihai@info.ro"), getCourse("Generic Course 2"), 10),
                new PermanentGrade(2, (Student)getUser("someone.else@info.ro"), getCourse("Generic Course 2"), 9)
        ));


    }
     */
    public int createUser(String email, String password, String firstName, String lastName, Role role, Group group, int joinYear){
        return UserDAO.createUser(email, password, firstName, lastName, role, group, joinYear);
    }

    public boolean updateUser(User user) {
        return UserDAO.updateUser(user);
    }

    public User getUser(String email){
        Optional<User> user = UserDAO.getUserByEmail(email);
        if(user.isPresent()){
            return user.get();
        }
        return null;
    }

    public boolean isEmailTaken(String email) {
        return UserDAO.isEmailTaken(email);
    }

    public boolean isUsernameTaken(String username) {
        return UserDAO.isUsernameTaken(username);
    }

    public Group getGroup(int groupNum) {
        return GroupDAO.getGroupByNum(groupNum);
    }

    public Course getCourse(String courseTitle) {
        return CourseDAO.getCourseByTitle(courseTitle);
    }

    public AssignedCourse getAssignedCourse(Group group, Course course, Teacher teacher) {
        return AssignedCourseDAO.getAssignedCourse(group, course, teacher);
    }

    public AssignedCourse getAssignedCourse(Group group, Course course) {
        return AssignedCourseDAO.getAssignedCourse(group, course);
    }

    public GroupCourse getGroupCourse(Group group, Course course) {
        return GroupCourseDAO.getGroupCourse(group, course);
    }

    public GroupCourse createGroupCourse(Group group, Course course) {
        if(GroupCourseDAO.createGroupCourse(group, course)){
            return GroupCourseDAO.getGroupCourse(group, course);
        }
        return null;
    }

    public boolean removeGroupCourse(Group group, Course course) {
        return GroupCourseDAO.removeGroupCourse(group, course);
    }

    public Grade getStudentGrade(Student student, Course course) {
        Grade gradeCheck = GradeDAO.getStudentGrade(student, course);
        return gradeCheck;
        /*
        if(gradeCheck == null){
            GroupCourse groupCourse = getGroupCourse(student.getGroup(), course);
            Grade grade = GradeDAO.createGrade(groupCourse, student);
            return grade;
        }
        else return gradeCheck;
        */
    }

    public boolean updateGrade(Grade grade) {
        return GradeDAO.updateGrade(grade);
    }

    public PermanentGrade getOldStudentGrade(Student student, Course course) {
        //return permanentGrades.stream().filter(pg -> pg.getStudent() == student && pg.getCourse()==course).findFirst().orElse(null);
        return PermanentGradeDAO.getOldStudentGrade(student, course);
    }

    public boolean isGradePermanent(Student student, Course course) {
        //return permanentGrades.stream().anyMatch(pg -> pg.getStudent() == student && pg.getCourse()==course);
        return PermanentGradeDAO.isGradePermanent(student, course);
    }
    public Vector<Course> getCoursesTeacher(Teacher teacher, boolean assigned) {
        /*
        if (!assigned) {
            return courses.stream().filter(c -> assignedCourses.stream().noneMatch(ac -> ac.getTeacher() == teacher &&  ac.getCourse() == c) && groupCourses.stream().anyMatch(gc -> gc.getCourse() == c)).collect(Collectors.toCollection(Vector::new));
        }
        else{
            return assignedCourses.stream().filter(ac -> ac.getTeacher() == teacher).map(AssignedCourse::getCourse).collect(Collectors.toCollection(Vector::new));
        }
         */
        return CourseDAO.getCoursesTeacher(teacher, assigned);
    }
    ///for assigned = false, gets groups where teacher doesn't teach at but also no other teaches at (for this course) either (reasoning: group + course is primary key for assignedCourse, each pair of these must have a unique teacher)
    public Vector<Group> getGroupsTeacherCourse(Teacher teacher, Course course, boolean assigned){
        /*
        if (!assigned) {
            return groups.stream().filter(g -> assignedCourses.stream().noneMatch(ac -> ac.getCourse() == course && ac.getGroup() == g  ) && groupCourses.stream().anyMatch(gc -> gc.getCourse() == course && gc.getGroup() == g)).collect(Collectors.toCollection(Vector::new));
        }
        else{
            return assignedCourses.stream().filter(ac -> ac.getTeacher() == teacher && ac.getCourse() == course).map(AssignedCourse::getGroup).collect(Collectors.toCollection(Vector::new));
        }
        */
        return GroupDAO.getGroupsTeacherCourse(teacher, course, assigned);
    }

    public boolean createAssignedCourse(AssignedCourse assignedCourse) {
        return AssignedCourseDAO.createAssignedCourse(assignedCourse);
    }

    public boolean updateAssignedCourse(AssignedCourse assignedCourse) {
        return AssignedCourseDAO.updateAssignedCourse(assignedCourse);
    }

    public boolean removeAssignedCourse(Group group, Course course) {
        AssignedCourse assignedCourse = AssignedCourseDAO.getAssignedCourse(group, course);
        if(assignedCourse != null){
            return AssignedCourseDAO.removeAssignedCourse(assignedCourse);
        }
        return true;
    }

    public boolean removeAssignedCourse(AssignedCourse assignedCourse) {
        return AssignedCourseDAO.removeAssignedCourse(assignedCourse);
    }

    public Vector<Course> getCoursesGroup(Group group, boolean assigned){
        /*
        if (!assigned) {
            return courses.stream().filter(c -> groupCourses.stream().noneMatch(gc -> gc.getGroup() == group && gc.getCourse() == c) && c.getYear() == group.getYear()).collect(Collectors.toCollection(Vector::new));
        }
        else{
            return groupCourses.stream().filter(gc -> gc.getGroup() == group).map(GroupCourse::getCourse).collect(Collectors.toCollection(Vector::new));
        }
        */
        return CourseDAO.getCoursesGroup(group, assigned);
    }

    public Vector<User> getStudentsGroup(Group group){
        return UserDAO.getStudentsGroup(group);
    }

    public boolean createPermanentGrade(Course course, Student student, int grade_value) {
        return PermanentGradeDAO.createPermanentGrade(course, student, grade_value);
    }

    /// gets courses from the current year for a specific student whose grade hasn't been made a permanent grade (and also aren't unassigned)
    public Vector<Course> getPermentableGrades(Student student){
        return CourseDAO.getPermentableGrades(student);
    }

    public Announcement addAnnouncement(String content, User user) {
        return AnnouncementDAO.createAnnouncement(content, user);
    }

    public Vector<Announcement> getAnnouncements() {
        return AnnouncementDAO.getAnnouncements();
    }

}
