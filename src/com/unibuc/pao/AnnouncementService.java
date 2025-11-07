package com.unibuc.pao;

import java.util.Comparator;
import java.util.Vector;

public class AnnouncementService {
    private final Database db;
    private final Vector<Announcement> announcements;

    public AnnouncementService(Database database) {
        this.db = database;
        this.announcements = db.getAnnouncements();
    }

    public void addAnnouncement(String content, User user){
        Announcement announcement = db.addAnnouncement(content, user);
        announcements.add(announcement);
        announcements.sort(Comparator.comparing(Announcement::timestamp));
    }

    public Announcement getMostRecentAnnouncement(){
        return announcements.lastElement();
    }
}
