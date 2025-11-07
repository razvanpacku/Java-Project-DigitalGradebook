package com.unibuc.pao;

import java.sql.Time;

public record Announcement(int id, String content, User author, Time timestamp) implements HasPrimaryKey{
    public Announcement{
    }

    public Announcement(int id, String content, User author){
        this(id, content, author, new Time(System.currentTimeMillis()));
    }

    @Override
    public int getId() {
        return id;
    }
}
