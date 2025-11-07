package com.unibuc.pao;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;

public class Audit {
    private static String filePath;
    private static final Audit instance = new Audit();

    private Audit() {
        File logDir = new File("audit");
        if (!logDir.exists()) {
            if(!logDir.mkdir()){
                System.err.println("Could not create log directory");
            }
        }

        String timestamp = Timestamp.from(java.time.Instant.now())
                .toLocalDateTime()
                .format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        filePath = "audit/log_" + timestamp + ".csv";
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath, true))) {
            writer.println("Action,Timestamp,ObjectId");
        } catch (IOException e) {
            System.err.println("Could not initialize audit log: " + e.getMessage());
        }
    }

    public static Audit getInstance() {
        return instance;
    }

    public void log(String actionName) {
        log(actionName, null);
    }

    public void log(String actionName, String objectId) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath, true))) {
            String timestamp = new Timestamp(System.currentTimeMillis()).toString();
            writer.printf("%s,%s,%s%n",
                    escapeCsv(actionName),
                    escapeCsv(timestamp),
                    escapeCsv(objectId));
        } catch (IOException e) {
            System.err.println("Could not write to audit log: " + e.getMessage());
        }
    }

    private String escapeCsv(String field) {
        if (field == null) return "";
        return "\"" + field.replace("\"", "\"\"") + "\"";
    }
}
