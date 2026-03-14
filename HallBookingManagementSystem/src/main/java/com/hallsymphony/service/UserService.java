package com.hallsymphony.service;

import com.hallsymphony.model.user.*;
import com.hallsymphony.util.*;
import java.util.*;

public class UserService {
    private final String usersFile;

    public UserService(String usersFile) {
        this.usersFile = usersFile;
        initDefaultUsers();
    }

    private void initDefaultUsers() {
        if (FileHandler.readFromFile(usersFile).isEmpty()) {
            List<String> d = new ArrayList<>();
            d.add("U001|Admin User|admin@hallsymphony.com|admin123|Administrator|Active|ST001|2023-01-01");
            d.add("U002|John Smith|john@hallsymphony.com|sched123|Scheduler|Active|ST002|2023-01-01");
            d.add("U003|Sarah Lee|sarah@hallsymphony.com|mgr123|Manager|Active|ST003|2023-01-01");
            d.add("U004|Alice Wong|alice@email.com|cust123|Customer|Active|0123456789|Kuala Lumpur|2024-01-01");
            FileHandler.writeToFile(usersFile, d);
        }
    }

    public User authenticateUser(String email, String password, String role) {
        for (String line : FileHandler.readFromFile(usersFile)) {
            String[] p = line.split("\\|", -1);
            if (p.length < 6) continue;
            if (p[2].equals(email) && p[3].equals(password) && p[4].equals(role) && p[5].equals("Active"))
                return buildUser(line, role);
        }
        return null;
    }

    private User buildUser(String line, String role) {
        switch (role) {
            case "Scheduler":     return Scheduler.fromFileString(line);
            case "Administrator": return Administrator.fromFileString(line);
            case "Manager":       return Manager.fromFileString(line);
            case "Customer":      return Customer.fromFileString(line);
            default:              return null;
        }
    }

    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        for (String line : FileHandler.readFromFile(usersFile)) {
            String[] p = line.split("\\|", -1);
            if (p.length < 5) continue;
            User u = buildUser(line, p[4]);
            if (u != null) list.add(u);
        }
        return list;
    }

    public List<User> getUsersByRole(String role) {
        List<User> list = new ArrayList<>();
        for (User u : getAllUsers()) if (u.getRole().equals(role)) list.add(u);
        return list;
    }

    public boolean registerCustomer(String fullName, String email, String password, String phone, String address) {
        if (!ValidationUtil.validateEmail(email) || !ValidationUtil.validatePassword(password)) return false;
        for (User u : getAllUsers()) if (u.getEmail().equals(email)) return false;
        String id = IdGenerator.generateUserId(usersFile);
        String date = DateTimeUtil.now().substring(0, 10);
        FileHandler.appendRecord(usersFile, new Customer(id, fullName, email, password, "Active", phone, address, date).toFileString());
        return true;
    }

    public boolean updateCustomerProfile(String userId, String fullName, String phone, String address) {
        List<User> users = getAllUsers();
        for (User u : users) {
            if (u.getUserId().equals(userId) && u instanceof Customer) {
                Customer c = (Customer) u; c.setFullName(fullName); c.setPhoneNumber(phone); c.setAddress(address);
                saveAll(users); return true;
            }
        }
        return false;
    }

    public boolean blockUser(String userId)   { return setStatus(userId, "Blocked"); }
    public boolean unblockUser(String userId) { return setStatus(userId, "Active"); }

    public boolean deleteUser(String userId) {
        List<User> users = getAllUsers();
        boolean removed = users.removeIf(u -> u.getUserId().equals(userId));
        if (removed) saveAll(users);
        return removed;
    }

    public boolean addScheduler(String fullName, String email, String password, String joinedDate) {
        if (!ValidationUtil.validateEmail(email)) return false;
        String id = IdGenerator.generateUserId(usersFile);
        String sid = "ST" + id.substring(1);
        FileHandler.appendRecord(usersFile, new Scheduler(id, fullName, email, password, "Active", sid, joinedDate).toFileString());
        return true;
    }

    private boolean setStatus(String userId, String status) {
        List<User> users = getAllUsers();
        for (User u : users) { if (u.getUserId().equals(userId)) { u.setStatus(status); saveAll(users); return true; } }
        return false;
    }

    private void saveAll(List<User> users) {
        List<String> lines = new ArrayList<>();
        for (User u : users) lines.add(u.toFileString());
        FileHandler.writeToFile(usersFile, lines);
    }
}
