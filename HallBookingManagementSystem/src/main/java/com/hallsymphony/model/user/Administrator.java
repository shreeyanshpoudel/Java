package com.hallsymphony.model.user;

public class Administrator extends Staff {
    public Administrator(String userId, String fullName, String email, String password,
                         String status, String staffId, String joinedDate) {
        super(userId, fullName, email, password, status, staffId, joinedDate);
    }
    @Override public String getRole() { return "Administrator"; }

    public static Administrator fromFileString(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 8) return null;
        return new Administrator(p[0],p[1],p[2],p[3],p[5],p[6],p[7]);
    }
}
