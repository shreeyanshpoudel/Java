package com.hallsymphony.service;

import com.hallsymphony.model.hall.*;
import com.hallsymphony.util.*;

import java.util.*;

public class HallService {

    private final String hallsFile;

    public HallService(String hallsFile) {
        this.hallsFile = hallsFile;
        initDefaultHalls();
    }

    private void initDefaultHalls() {
        if (FileHandler.readFromFile(hallsFile).isEmpty()) {
            List<String> defaults = new ArrayList<>();
            defaults.add("H001|Grand Auditorium|Auditorium|1000|300.0|Available");
            defaults.add("H002|Crystal Banquet Hall|Banquet Hall|300|100.0|Available");
            defaults.add("H003|Executive Meeting Room A|Meeting Room|30|50.0|Available");
            defaults.add("H004|Executive Meeting Room B|Meeting Room|30|50.0|Available");
            FileHandler.writeToFile(hallsFile, defaults);
        }
    }

    public List<Hall> getAllHalls() {
        List<Hall> halls = new ArrayList<>();
        for (String line : FileHandler.readFromFile(hallsFile)) {
            Hall h = Hall.fromFileString(line);
            if (h != null) halls.add(h);
        }
        return halls;
    }

    public List<Hall> getAvailableHalls() {
        List<Hall> result = new ArrayList<>();
        for (Hall h : getAllHalls())
            if (h.getStatus().equals("Available")) result.add(h);
        return result;
    }

    public Hall getHallById(String hallId) {
        for (Hall h : getAllHalls())
            if (h.getHallId().equals(hallId)) return h;
        return null;
    }

    public boolean addHall(String name, String type, int capacity, double rate, String status) {
        String id = IdGenerator.generateHallId(hallsFile);
        Hall hall;
        switch (type) {
            case "Auditorium":   hall = new Auditorium(id, name, capacity, rate, status);   break;
            case "Banquet Hall": hall = new BanquetHall(id, name, capacity, rate, status);  break;
            case "Meeting Room": hall = new MeetingRoom(id, name, capacity, rate, status);  break;
            default: return false;
        }
        FileHandler.appendRecord(hallsFile, hall.toFileString());
        return true;
    }

    public boolean updateHall(String hallId, String name, String type, int capacity, double rate, String status) {
        List<Hall> halls = getAllHalls();
        for (Hall h : halls) {
            if (h.getHallId().equals(hallId)) {
                h.setHallName(name);
                h.setCapacity(capacity);
                h.setRatePerHour(rate);
                h.setStatus(status);
                saveAll(halls);
                return true;
            }
        }
        return false;
    }

    public boolean deleteHall(String hallId) {
        List<Hall> halls = getAllHalls();
        boolean removed = halls.removeIf(h -> h.getHallId().equals(hallId));
        if (removed) saveAll(halls);
        return removed;
    }

    public List<Hall> filterHalls(String keyword, String typeFilter) {
        List<Hall> result = new ArrayList<>();
        for (Hall h : getAllHalls()) {
            boolean matchKw   = keyword.isEmpty() ||
                                h.getHallName().toLowerCase().contains(keyword.toLowerCase()) ||
                                h.getHallId().toLowerCase().contains(keyword.toLowerCase());
            boolean matchType = typeFilter.equals("All") || h.getHallType().equals(typeFilter);
            if (matchKw && matchType) result.add(h);
        }
        return result;
    }

    private void saveAll(List<Hall> halls) {
        List<String> lines = new ArrayList<>();
        for (Hall h : halls) lines.add(h.toFileString());
        FileHandler.writeToFile(hallsFile, lines);
    }
}
