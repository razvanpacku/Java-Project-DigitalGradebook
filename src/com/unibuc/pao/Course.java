package com.unibuc.pao;

public class Course implements HasPrimaryKey {
    private final int id;

    private final int year;
    private String title;

    public Course(int id, int year, String title) {
        this.id = id;
        this.year = year;
        this.title = title;
    }

    @Override
    public int getId() {
        return id;
    }

    public int getYear() {
        return year;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}
