package com.unibuc.pao;

import java.util.Scanner;
import java.util.Vector;

public class Service {
    private boolean exitStatus = false;
    Scanner scanner = new Scanner(System.in);

    private final Database db;
    private final UserService userService;
    private final AnnouncementService annonService;
    private final Audit audit;

    public Service(Database database) {
        this.db = database;
        this.userService = new UserService(database);
        this.annonService = new AnnouncementService(database);
        this.audit = Audit.getInstance();
        CommandRouter.connectService(this);
    }

    public void login() {
        boolean ok = false;
        System.out.println("Logging In...");
        do{
            System.out.println("Enter your email: ");
            String email = scanner.nextLine();
            System.out.println("Enter your password: ");
            String password = scanner.nextLine();
            try{
                try{
                    int userId = userService.login(email, password);
                    ok = true;
                    System.out.println("Logged in successfully");
                    audit.log("Login", String.valueOf(userId));
                }
                catch(MissingDataException e){
                    System.out.println("User doesn't exist");
                    throw new Exception();
                }
                catch(InvalidLoginException e){
                    System.out.println("Wrong password");
                    throw new Exception();
                }
            }
            catch(Exception e) {
                System.out.println("try again.");
            }
        }while(!ok);
    }

    private boolean passwordCheck(){
        boolean ok = false;
        do{
            System.out.println("Please enter your current password for confirmation: ");
            String password = scanner.nextLine();
            if(!password.equals(userService.getCurrentUser().getPassword())) {
                System.out.println("Wrong password");
                System.out.println("Try again? (y/n): ");
                String answer = scanner.nextLine();
                switch(answer) {
                    case "y":
                        break;
                    default:
                        return false;
                }
            }
            else {
                ok = true;
            }
        }while(!ok);
        return true;
    }

    private void showAnnouncement() {
        try {
            Announcement announcement = annonService.getMostRecentAnnouncement();
            System.out.println("======ANNOUNCEMENT======");
            System.out.println(announcement.content() + "\n - " + announcement.author().getFirstName() + " " + announcement.author().getLastName());
            System.out.println("========================\n");
            audit.log("Announcement viewed", String.valueOf(announcement.id()));
        }
        catch (Exception ignored) {
        }
    }

    public void viewAccount() {
        System.out.println("\n" + userService.getCurrentUser());
    }

    public void changeUsername() {
        boolean ok = false;
        boolean failed;

        if(!passwordCheck()) return;
        do{
            System.out.println("Please enter your new username: ");
            String username = scanner.nextLine();
            try{
                try {
                    userService.changeUsername(username);
                    ok = true;
                    failed = false;
                }
                catch(InvalidDataFormat e){
                    System.out.println("Username must be between 3 and 32 characters");
                    throw new Exception();
                }
                catch(MissingDataException e){
                    System.out.println("You're not logged in.");
                    ok = true;
                    throw new Exception();
                }
                catch(InvalidLoginException e){
                    System.out.println("That username is already taken (possibly by you).");
                    throw new Exception();
                }
            }
            catch(Exception e){
                System.out.println("try again? (y/n): ");
                String answer = scanner.nextLine();
                switch(answer) {
                    case "y":
                        break;
                    default:
                        ok = true;
                }
                failed = true;
            }
        }while(!ok);
        if(!failed) {
            System.out.println("Username successfully changed to " + userService.getCurrentUser().getUsername());
            audit.log("Username changed", String.valueOf(userService.getCurrentUser().getId()));
        }
    }

    public void changePassword() {
        boolean ok = false;
        boolean failed;

        if(!passwordCheck()) return;
        do{
            System.out.println("Please enter your new password: ");
            String password = scanner.nextLine();
            try{
                try {
                    userService.changePassword(password, userService.getCurrentUser());
                    ok = true;
                    failed = false;
                }
                catch(InvalidDataFormat e){
                    System.out.println("Password must have minimum 8 and maximum 255 characters, at least one uppercase letter, one lowercase letter, one number and one special character:");
                    throw new Exception();
                }
                catch(MissingDataException e){
                    System.out.println("You're not logged in.");
                    ok = true;
                    throw new Exception();
                }
                catch(InvalidUserException e){
                    System.out.println("Missing privileges.");
                    ok = true;
                    throw new Exception();
                }
            }
            catch(Exception e){
                System.out.println("try again? (y/n):");
                String answer = scanner.nextLine();
                switch(answer) {
                    case "y":
                        break;
                    default:
                        ok = true;
                }
                failed = true;
            }
        }while(!ok);
        if(!failed) {
            System.out.println("Password successfully changed.");
            audit.log("Password changed", String.valueOf(userService.getCurrentUser().getId()));
        }
    }

    public void studentInfo(){
        User user = userService.getCurrentUser();
        int year;
        while(true){
            try{
                System.out.println("Please enter year you want to view grades: ");
                String yearString = scanner.nextLine();
                year = Integer.parseInt(yearString);
                break;
            }
            catch(Exception e) {
                System.out.println("Invalid year, try again: ");
            }
        }

        Group group = ((Student)user).getGroup();
        Group searchGroup = db.getGroup(100*year + group.getGroup());
        if(searchGroup == null){
            System.out.println("Group not found.");
            return;
        }
        boolean current = group.equals(searchGroup);

        Vector<Course> courses = db.getCoursesGroup(searchGroup, true);
        if(courses.isEmpty()) {
            System.out.println("You have no courses.");
            return;
        }
        System.out.println("Your courses and grades: ");
        int i = 1;
        if(current){
            for(Course c : courses) {
                Grade grade = db.getStudentGrade((Student) user, c);
                AssignedCourse asc = db.getAssignedCourse(((Student)user).getGroup(), c);
                Teacher teacher = asc.getTeacher();
                System.out.println(i + ". " + c.getTitle() + " | " + grade.getGradeString() + " | " + teacher.getFirstName() + " " + teacher.getLastName());
                i++;
            }
        }
        else{
            for(Course c : courses) {
                PermanentGrade grade = db.getOldStudentGrade((Student) user, c);
                System.out.println(i + ". " + c.getTitle() + " | " + grade.getGrade());
                i++;
            }
        }
        audit.log("Student courses viewed", String.valueOf(user.getId()));
    }

    public void teacherUpdateCourseInfo(){
        boolean ok = false;
        User user = userService.getCurrentUser();
        Course course;
        Group group;

        Vector<Course> coursesToSelect = db.getCoursesTeacher((Teacher) user, true);
        if(coursesToSelect.isEmpty()) {
            System.out.println("No courses updatable.");
            return;
        }
        System.out.println("Your courses: ");
        int i = 1;
        for(Course c : coursesToSelect) {
            System.out.println(i + ". " + c.getTitle());
            i++;
        }
        System.out.println("Please enter course index from above: ");
        int Index;
        do{
            while(true){
                try{
                    String courseString = scanner.nextLine();
                    Index = Integer.parseInt(courseString);
                    Index--;
                    break;
                }
                catch(Exception e) {
                    System.out.println("Invalid course index, try again: ");
                }
            }
        }while(!(0 <= Index && Index < coursesToSelect.size()));
        course = coursesToSelect.get(Index);

        Vector<Group> groupsToSelect = db.getGroupsTeacherCourse((Teacher) user, course, true);
        if(groupsToSelect.isEmpty()) {
            System.out.println("No groups assignable.");
            return;
        }
        i = 1;
        for(Group g : groupsToSelect) {
            System.out.println(i + ". " + g);
            i++;
        }
        System.out.println("Please enter group index from above: ");
        do{
            while(true){
                try{
                    String groupString = scanner.nextLine();
                    Index = Integer.parseInt(groupString);
                    Index--;
                    break;
                }
                catch(Exception e) {
                    System.out.println("Invalid group index, try again: ");
                }
            }
        }while(!(0 <= Index && Index < groupsToSelect.size()));
        group = groupsToSelect.get(Index);

        AssignedCourse asc = db.getAssignedCourse(group, course, (Teacher) user);
        System.out.println("Current course info:\n" + asc.getInfo());
        String info;
        do {
            System.out.println("Please enter new info: ");
            info = scanner.nextLine();
            if(info.isEmpty() || info.length() > 255) {
                System.out.println("Info must be between 1 and 255 characters! Try again: ");
            }
            else{
                ok=true;
            }

        }while(!ok);

        asc.setInfo(info, user);
        db.updateAssignedCourse(asc);
        audit.log("Course info updated", asc.getGroup().getId() + " " + asc.getCourse().getId());
        System.out.println("Course info updated.");
    }

    public void teacherGradeStudent(){
        User user = userService.getCurrentUser();
        Course course;

        Vector<Course> coursesToSelect = db.getCoursesTeacher((Teacher) user, true);
        if(coursesToSelect.isEmpty()) {
            System.out.println("You have no courses.");
            return;
        }
        System.out.println("Your courses: ");
        int i = 1;
        for(Course c : coursesToSelect) {
            System.out.println(i + ". " + c.getTitle());
            i++;
        }
        System.out.println("Please enter course index from above: ");
        int Index;
        do{
            while(true){
                try{
                    String courseString = scanner.nextLine();
                    Index = Integer.parseInt(courseString);
                    Index--;
                    break;
                }
                catch(Exception e) {
                    System.out.println("Invalid course index, try again: ");
                }
            }
        }while(!(0 <= Index && Index < coursesToSelect.size()));
        course = coursesToSelect.get(Index);

        Vector<Group> groupsToSelect = db.getGroupsTeacherCourse((Teacher) user, course, true);
        Vector<User> students = new Vector<>();
        for(Group g : groupsToSelect) {
            students.addAll(db.getStudentsGroup(g));
        }
        System.out.println("Email | Name | Group | Grade");
        i=1;
        for(User u : students) {
            Group group =  ((Student)u).getGroup();
            Grade grade = db.getStudentGrade((Student)u, course);
            System.out.println(i + ". " + u.getEmail() + " | " + u.getFirstName() + " " + u.getLastName() + " | " + group + " | " + grade.getGradeString() + (db.isGradePermanent((Student)u, course) ? " (permanent)" : ""));
            i++;
        }

        System.out.println("Please enter student index from above: ");
        do{
            while(true){
                try{
                    String courseString = scanner.nextLine();
                    Index = Integer.parseInt(courseString);
                    Index--;
                    break;
                }
                catch(Exception e) {
                    System.out.println("Invalid student index, try again: ");
                }
            }
        }while(!(0 <= Index && Index < students.size()));
        Student student = (Student)students.get(Index);

        if(db.isGradePermanent(student, course)) {
            System.out.println("You can't edit this student's grade.");
            return;
        }

        Grade grade = db.getStudentGrade(student, course);

        int newGrade;
        while(true){
            try{
                System.out.println("Please enter grade: ");
                String newGradeString = scanner.nextLine();
                newGrade = Integer.parseInt(newGradeString);
                if(newGrade < 1 || newGrade > 10) {
                    System.out.println("Invalid grade, try again: ");
                }
                else{
                    break;
                }
            }
            catch (Exception e) {
                System.out.println("Invalid year, try again: ");
            }
        }

        grade.setGrade(newGrade);
        db.updateGrade(grade);
        audit.log("Student graded", grade.getStudent().getEmail());
        System.out.println("Grade updated.");
    }

    public void teacherInfo(){
        User user = userService.getCurrentUser();
        Course course;

        Vector<Course> coursesToSelect = db.getCoursesTeacher((Teacher) user, true);
        if(coursesToSelect.isEmpty()) {
            System.out.println("You have no courses.");
            return;
        }
        System.out.println("Your courses: ");
        int i = 1;
        for(Course c : coursesToSelect) {
            System.out.println(i + ". " + c.getTitle());
            i++;
        }
        audit.log("Teacher courses viewed", String.valueOf(user.getId()));
        System.out.println("Please enter course index from above: ");
        int Index;
        do{
            while(true){
                try{
                    String courseString = scanner.nextLine();
                    Index = Integer.parseInt(courseString);
                    Index--;
                    break;
                }
                catch(Exception e) {
                    System.out.println("Invalid course index, try again: ");
                }
            }
        }while(!(0 <= Index && Index < coursesToSelect.size()));
        course = coursesToSelect.get(Index);

        Vector<Group> groupsToSelect = db.getGroupsTeacherCourse((Teacher) user, course, true);
        Vector<User> students = new Vector<>();
        for(Group g : groupsToSelect) {
            students.addAll(db.getStudentsGroup(g));
        }
        System.out.println("Email | Name | Group | Grade");
        i=1;
        for(User u : students) {
            Group group =  ((Student)u).getGroup();
            Grade grade = db.getStudentGrade((Student)u, course);
            System.out.println(i + ". " + u.getEmail() + " | " + u.getFirstName() + " " + u.getLastName() + " | " + group + " | " + grade.getGradeString() + (db.isGradePermanent((Student)u, course) ? " (permanent)" : ""));
            i++;
        }
        audit.log("Students viewed", String.valueOf(course.getId()));
    }

    public void adminCreateAccount() {

        if(!passwordCheck()) return;
        System.out.println("Please enter email of new account: ");
        boolean ok2=false;
        String email;
        do{
            email = scanner.nextLine();
            if(!(email.matches("(?:[a-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[a-z0-9!#$%&'*+/=?^_`{|}~-]+)*|\"(?:[\\x01-\\x08\\x0b\\x0c\\x0e-\\x1f\\x21\\x23-\\x5b\\x5d-\\x7f]|\\\\[\\x01-\\x09\\x0b\\x0c\\x0e-\\x7f])*\")@(?:(?:[a-z0-9](?:[a-z0-9-]*[a-z0-9])?\\.)+[a-z0-9](?:[a-z0-9-]*[a-z0-9])?|\\[(?:(?:(2(5[0-5]|[0-4][0-9])|1[0-9][0-9]|[1-9]?[0-9]))\\.){3}(?:(2(5[0-5]|[0-4][0-9])|1[0-9][0-9]|[1-9]?[0-9])|[a-z0-9-]*[a-z0-9]:(?:[\\x01-\\x08\\x0b\\x0c\\x0e-\\x1f\\x21-\\x5a\\x53-\\x7f]|\\\\[\\x01-\\x09\\x0b\\x0c\\x0e-\\x7f])+)\\])"))) {
                System.out.println("Invalid email, try again: ");
            }
            else if(userService.isEmailTaken(email)) {
                System.out.println("Email already in use, try again: ");
            }
            else{
                ok2=true;
            }

        }while(!ok2);
        System.out.println("Please enter password of new account: ");
        String password = scanner.nextLine();
        System.out.println("Please enter first name: ");
        String firstName = scanner.nextLine();
        System.out.println("Please enter last name: ");
        String lastName = scanner.nextLine();
        System.out.println("Student, teacher, and administrator? (s/t/a): ");
        Role role = null;
        ok2=false;
        do{
            String roleString = scanner.nextLine();
            switch(roleString) {
                case "s":
                    role = Role.STUDENT;
                    ok2=true;
                    break;
                case "t":
                    role = Role.TEACHER;
                    ok2=true;
                    break;
                case "a":
                    role = Role.ADMIN;
                    ok2=true;
                    break;
                default:
                    System.out.println("Invalid role, try again.");
            }
        }while(!ok2);
        Group group = null;
        int joinYear = -1;
        if(role.equals(Role.STUDENT)) {
            do{
                if(!ok2){
                    System.out.println("Invalid group, try again: ");
                }
                while(true){
                    try {
                        System.out.println("Please enter group of student: ");
                        String groupString = scanner.nextLine();
                        group = db.getGroup(Integer.parseInt(groupString));
                        break;
                    }
                    catch(Exception e) {
                        System.out.println("Invalid group, try again: ");
                    }
                }
                while(true){
                    try{
                        System.out.println("Please enter join year: ");
                        String joinYearString = scanner.nextLine();
                        joinYear = Integer.parseInt(joinYearString);
                        break;
                    }
                    catch (Exception e) {
                        System.out.println("Invalid year, try again: ");
                    }
                }
                ok2=false;
            }while(group == null);
        }
        int userId = userService.createUser(email, password, firstName, lastName, role, group, joinYear);
        audit.log("Created user", String.valueOf(userId));
        System.out.println("User created successfully.");
    }

    public void adminTeacherCourse(){
        boolean ok = false;

        if(!passwordCheck()) return;
        Group group;
        Course course;
        User teacher;
        do{
            System.out.println("Please enter email of teacher: ");
            String email = scanner.nextLine();
            teacher = db.getUser(email);
            if(teacher == null || teacher.getRole() != Role.TEACHER) {
                System.out.println("Email " + email + " is not a teacher.");
                System.out.println("try again? (y/n): ");
                String answer = scanner.nextLine();
                switch(answer) {
                    case "y":
                        break;
                    default:
                        return;
                }
            }
            else {
                ok = true;
            }
        }while(!ok);
        System.out.println("Assign or unassign teacher to course? (a/u): ");
        String answer = scanner.nextLine();

        Vector<Course> coursesToSelect = db.getCoursesTeacher((Teacher) teacher, !answer.equals("a"));
        if(coursesToSelect.isEmpty()) {
            System.out.println(answer.equals("a") ? "No courses assignable." : "No courses unassignable.");
            return;
        }
        System.out.println(answer.equals("a") ? "Assignable courses: " : "Unassignable courses: ");
        int i = 1;
        for(Course c : coursesToSelect) {
            System.out.println(i + ". " + c.getTitle());
            i++;
        }
        System.out.println("Please enter course index from above: ");
        int Index;
        do{
            while(true){
                try{
                    String courseString = scanner.nextLine();
                    Index = Integer.parseInt(courseString);
                    Index--;
                    break;
                }
                catch(Exception e) {
                    System.out.println("Invalid course index, try again: ");
                }
            }
        }while(!(0 <= Index && Index < coursesToSelect.size()));
        course = coursesToSelect.get(Index);

        Vector<Group> groupsToSelect = db.getGroupsTeacherCourse((Teacher) teacher, course, !answer.equals("a"));
        if(groupsToSelect.isEmpty()) {
            System.out.println(answer.equals("a") ? "No groups assignable." : "No groups unassignable.");
            return;
        }
        i = 1;
        for(Group g : groupsToSelect) {
            System.out.println(i + ". " + g);
            i++;
        }
        System.out.println("Please enter group index from above: ");
        do{
            while(true){
                try{
                    String groupString = scanner.nextLine();
                    Index = Integer.parseInt(groupString);
                    Index--;
                    break;
                }
                catch(Exception e) {
                    System.out.println("Invalid group index, try again: ");
                }
            }
        }while(!(0 <= Index && Index < groupsToSelect.size()));
        group = groupsToSelect.get(Index);

        if(answer.equals("a")) {
            db.createAssignedCourse(new AssignedCourse(group, course, (Teacher) teacher));
            System.out.println("Course assigned.");
        }
        else {
            db.removeAssignedCourse(db.getAssignedCourse(group, course, (Teacher) teacher));
            System.out.println("Course unassigned.");
        }
        audit.log("Teacher (un)assigned.", String.valueOf(teacher.getId()));
    }

    public void adminGroupCourse(){
        boolean ok = false;

        if(!passwordCheck()) return;
        Group group;
        Course course;
        do{
            while(true) {
                if (ok) {
                    System.out.println("Invalid group, try again: ");
                }
                ok = true;
                try {
                    System.out.println("Please enter group: ");
                    String groupString = scanner.nextLine();
                    group = db.getGroup(Integer.parseInt(groupString));
                    break;
                } catch (Exception e) {
                    System.out.println("Invalid group, try again: ");
                    ok = false;
                }
            }
        }while(group == null);

        System.out.println("Enroll or unenroll group from course? (e/u): ");
        String answer = scanner.nextLine();

        Vector<Course> coursesToSelect = db.getCoursesGroup(group, !answer.equals("e"));
        if(coursesToSelect.isEmpty()) {
            System.out.println(answer.equals("e") ? "No courses assignable." : "No courses unassignable.");
            return;
        }
        System.out.println(answer.equals("e") ? "Assignable courses: " : "Unassignable courses: ");
        int i = 1;
        for(Course c : coursesToSelect) {
            System.out.println(i + ". " + c.getTitle());
            i++;
        }
        System.out.println("Please enter course index from above: ");

        int Index;
        do{
            while(true){
                try{
                    String courseString = scanner.nextLine();
                    Index = Integer.parseInt(courseString);
                    Index--;
                    break;
                }
                catch(Exception e) {
                    System.out.println("Invalid course index, try again: ");
                }
            }
        }while(!(0 <= Index && Index < coursesToSelect.size()));
        course = coursesToSelect.get(Index);

        if(answer.equals("e")) {
            db.createGroupCourse(group, course);
            System.out.println("Group enrolled.");
        }
        else{
            db.removeGroupCourse(group, course);
            /// removing the AssignedCourse associated too (so a teacher can't be teaching a course for which a group isn't enrolled)
            db.removeAssignedCourse(group, course);
            System.out.println("Group unenrolled.");
        }
        audit.log("Group (un)enrolled.", String.valueOf(group.getId()));
    }

    public void adminCreateAnnouncement(){
        boolean ok = false;

        if(!passwordCheck()) return;
        String content;
        do {
            System.out.println("Please enter announcement message: ");
            content = scanner.nextLine();
            if(content.isEmpty() || content.length() > 255) {
                System.out.println("Announcement message must be between 1 and 255 characters! Try again: ");
            }
            else{
                ok=true;
            }

        }while(!ok);
        annonService.addAnnouncement(content, userService.getCurrentUser());
        audit.log("Announcement created.", String.valueOf(annonService.getMostRecentAnnouncement().id()));
        System.out.println("Announcement created.");
    }

    public void adminPermanentGrade(){
        boolean ok = false;
        if(!passwordCheck()) return;

        User student;
        do{
            System.out.println("Please enter email of student: ");
            String email = scanner.nextLine();
            student = db.getUser(email);
            if(student == null) {
                System.out.println("Email " + email + " not found.");
                System.out.println("try again? (y/n): ");
                String answer = scanner.nextLine();
                switch(answer) {
                    case "y":
                        break;
                    default:
                        return;
                }
            }
            else {
                ok = true;
            }
        }while(!ok);

        Vector<Course> coursesToSelect = db.getPermentableGrades((Student) student);
        if(coursesToSelect.isEmpty()) {
            System.out.println("All grades from graded courses have been made permanent for this student.");
            return;
        }
        System.out.println("Courses: ");
        int i = 1;
        for(Course c : coursesToSelect) {
            System.out.println(i + ". " + c.getTitle());
            i++;
        }
        System.out.println("Please enter course index from above: ");
        int Index;
        do{
            while(true){
                try{
                    String courseString = scanner.nextLine();
                    Index = Integer.parseInt(courseString);
                    Index--;
                    break;
                }
                catch(Exception e) {
                    System.out.println("Invalid course index, try again: ");
                }
            }
        }while(!(0 <= Index && Index < coursesToSelect.size()));
        Course course = coursesToSelect.get(Index);
        Grade grade = db.getStudentGrade((Student) student, course);

        db.createPermanentGrade(course, (Student) student, grade.getGrade());

        System.out.println("Permanent grade created.");

    }

    public void adminChangePassword() {
        boolean ok = false;
        boolean failed = false;

        if(!passwordCheck()) return;
        User user;
        do{
            System.out.println("Please enter email of user: ");
            String email = scanner.nextLine();
            user = db.getUser(email);
            if(user == null) {
                System.out.println("Email " + email + " not found.");
                System.out.println("try again? (y/n): ");
                String answer = scanner.nextLine();
                switch(answer) {
                    case "y":
                        break;
                    default:
                        ok = true;
                        failed = true;
                }
            }
            else {
                ok = true;
            }
        }while(!ok);
        if(failed) return;
        ok=false;
        do{
            System.out.println("Please enter the new password: ");
            String password = scanner.nextLine();
            try{
                try {
                    userService.changePassword(password, user);
                    ok = true;
                    failed = false;
                }
                catch(InvalidDataFormat e){
                    System.out.println("Password must have minimum 8 and maximum 255 characters, at least one uppercase letter, one lowercase letter, one number and one special character:");
                    throw new Exception();
                }
                catch(MissingDataException e){
                    System.out.println("You're not logged in.");
                    ok = true;
                    throw new Exception();
                }
                catch(InvalidUserException e){
                    System.out.println("Missing privileges.");
                    ok = true;
                    throw new Exception();
                }
            }
            catch(Exception e){
                System.out.println("try again? (y/n):");
                String answer = scanner.nextLine();
                switch(answer) {
                    case "y":
                        break;
                    default:
                        ok = true;
                }
                failed = true;
            }
        }while(!ok);
        if(!failed) {
            System.out.println("Password successfully changed.");
            audit.log("Password reset", String.valueOf(user.getId()));
        }
        System.out.println();
    }

    public void logout() {
        System.out.println("\nExiting...\n");
        exitStatus = true;
    }
    public boolean isExitStatus() {
        return exitStatus;
    }

    public void chooseOption(){
        showAnnouncement();

        boolean ok = false;
        Role currentRole = userService.getCurrentUser().getRole();
        do {
            System.out.println("\nPossible options: ");
            System.out.println(CommandRouter.getCommandsStrings(currentRole));

            System.out.println("\nEnter your option: ");
            String option = scanner.nextLine();
            try{
                CommandRouter.executeCommand(currentRole, Integer.parseInt(option));
                ok = true;
            }
            catch(Exception e){
                System.out.println("\nInvalid option, please try again.\n");
            }
        }while(!ok);
    }

}
