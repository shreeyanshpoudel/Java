package com.hallsymphony.service;

import com.hallsymphony.model.issue.*;
import com.hallsymphony.util.*;
import java.util.*;

public class IssueService {
    private final String issuesFile;

    public IssueService(String issuesFile) { this.issuesFile = issuesFile; }

    public List<Issue> getAllIssues() {
        List<Issue> list = new ArrayList<>();
        for (String line : FileHandler.readFromFile(issuesFile)) {
            Issue i = Issue.fromFileString(line);
            if (i != null) list.add(i);
        }
        return list;
    }

    public List<Issue> getIssuesByCustomer(String customerId) {
        List<Issue> list = new ArrayList<>();
        for (Issue i : getAllIssues()) if (i.getCustomerId().equals(customerId)) list.add(i);
        return list;
    }

    public boolean createIssue(String bookingId, String customerId, String hallId, String description) {
        if (!ValidationUtil.isNotEmpty(description)) return false;
        String id = IdGenerator.generateId("IS", issuesFile);
        String date = DateTimeUtil.now();
        Issue issue = new Issue(id, bookingId, customerId, hallId, description, date,
                IssueStatus.IN_PROGRESS, "", "");
        FileHandler.appendRecord(issuesFile, issue.toFileString());
        return true;
    }

    public boolean assignIssue(String issueId, String schedulerId) {
        List<Issue> issues = getAllIssues();
        for (Issue i : issues) {
            if (i.getIssueId().equals(issueId)) {
                i.setAssignedSchedulerId(schedulerId);
                saveAll(issues); return true;
            }
        }
        return false;
    }

    public boolean updateIssueStatus(String issueId, IssueStatus status, String response) {
        List<Issue> issues = getAllIssues();
        for (Issue i : issues) {
            if (i.getIssueId().equals(issueId)) {
                i.setIssueStatus(status);
                if (response != null && !response.isEmpty()) i.setManagerResponse(response);
                saveAll(issues); return true;
            }
        }
        return false;
    }

    private void saveAll(List<Issue> issues) {
        List<String> lines = new ArrayList<>();
        for (Issue i : issues) lines.add(i.toFileString());
        FileHandler.writeToFile(issuesFile, lines);
    }
}
