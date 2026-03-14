package com.hallsymphony.model.user;

import com.hallsymphony.model.hall.Hall;
import java.util.List;

public class Scheduler extends Staff {

    public Scheduler(String userId, String fullName, String email, String password,
                     String status, String staffId, String joinedDate) {
        super(userId, fullName, email, password, status, staffId, joinedDate);
    }

    @Override
    public String getRole() { return "Scheduler"; }

    public void addHall(Hall hall) {
        System.out.println("Adding hall: " + hall.getHallName());
    }

    public void updateHall(Hall hall) {
        System.out.println("Updating hall: " + hall.getHallId());
    }

    public void deleteHall(String hallId) {
        System.out.println("Deleting hall: " + hallId);
    }

    public void viewHalls(List<Hall> halls) {
        halls.forEach(h -> System.out.println(h.getHallDetails()));
    }

    public static Scheduler fromFileString(String line) {
        String[] p = line.split("\\|", -1);
        // userId|fullName|email|password|role|status|staffId|joinedDate
        if (p.length < 8) return null;
        return new Scheduler(p[0], p[1], p[2], p[3], p[5], p[6], p[7]);
    }
}
