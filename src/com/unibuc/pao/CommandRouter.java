package com.unibuc.pao;

import java.util.HashMap;
import java.util.Map;

public class CommandRouter {
    private final Map<Role, Map<Integer, Runnable>> commandMap;
    private final Map<Role, String> commandsStrings;
    private Service _service;

    public static CommandRouter commandRouter;

    static
    {
        commandRouter = new CommandRouter();
    }

    private CommandRouter() {

        commandMap = new HashMap<>();

        commandsStrings = new HashMap<>();
        commandsStrings.put(Role.STUDENT, "1. Profile details\n2. Change username\n3. Change password\n4. Check grades\n5. Exit");
        commandsStrings.put(Role.TEACHER, "1. Profile details\n2. Change username\n3. Change password\n4. Update course info\n5. Grade student\n6. List your courses and students\n7. Exit");
        commandsStrings.put(Role.ADMIN, "1. Profile details\n2. Change username\n3. Change password\n4. Change someone else's password\n5. Create new user\n6. (Un)assign course to teacher\n7. (Un)enroll group to course\n8. Make permanent grade\n9. Add new announcement\n10. Exit");
    }

    public static void connectService(Service service) {
        commandRouter._service = service;

        Map<Integer, Runnable> studentCommands = new HashMap<>();
        studentCommands.put(1, commandRouter._service::viewAccount);
        studentCommands.put(2, commandRouter._service::changeUsername);
        studentCommands.put(3, commandRouter._service::changePassword);
        studentCommands.put(4, commandRouter._service::studentInfo);
        studentCommands.put(5, commandRouter._service::logout);

        Map<Integer, Runnable> teacherCommands = new HashMap<>();
        teacherCommands.put(1, commandRouter._service::viewAccount);
        teacherCommands.put(2, commandRouter._service::changeUsername);
        teacherCommands.put(3, commandRouter._service::changePassword);
        teacherCommands.put(4, commandRouter._service::teacherUpdateCourseInfo);
        teacherCommands.put(5, commandRouter._service::teacherGradeStudent);
        teacherCommands.put(6, commandRouter._service::teacherInfo);
        teacherCommands.put(7, commandRouter._service::logout);

        Map<Integer, Runnable> adminCommands = new HashMap<>();
        adminCommands.put(1, commandRouter._service::viewAccount);
        adminCommands.put(2, commandRouter._service::changeUsername);
        adminCommands.put(3, commandRouter._service::changePassword);
        adminCommands.put(4, commandRouter._service::adminChangePassword);
        adminCommands.put(5, commandRouter._service::adminCreateAccount);
        adminCommands.put(6, commandRouter._service::adminTeacherCourse);
        adminCommands.put(7, commandRouter._service::adminGroupCourse);
        adminCommands.put(8, commandRouter._service::adminPermanentGrade);
        adminCommands.put(9, commandRouter._service::adminCreateAnnouncement);
        adminCommands.put(10, commandRouter._service::logout);

        commandRouter.commandMap.put(Role.STUDENT, studentCommands);
        commandRouter.commandMap.put(Role.TEACHER, teacherCommands);
        commandRouter.commandMap.put(Role.ADMIN, adminCommands);
    }

    static void executeCommand(Role userRole, int input) throws IllegalArgumentException{
        Map<Integer, Runnable> userCommands = commandRouter.commandMap.get(userRole);
        Runnable userCommand = userCommands.get(input);
        if(userCommand == null){
            throw new IllegalArgumentException("Invalid command.");
        }
        else{
            userCommand.run();
        }
    }

    static String getCommandsStrings(Role userRole) {
        return commandRouter.commandsStrings.get(userRole);
    }
}
