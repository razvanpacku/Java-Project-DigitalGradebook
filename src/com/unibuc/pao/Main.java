package com.unibuc.pao;

public class Main {
    public static void main(String[] args) {
        Database db = new Database();
        Service service = new Service(db);

        service.login();
        while(!service.isExitStatus()) {
            service.chooseOption();
        }
    }
}