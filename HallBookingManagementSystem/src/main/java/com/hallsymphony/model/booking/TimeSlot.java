package com.hallsymphony.model.booking;

import com.hallsymphony.util.DateTimeUtil;
import java.time.LocalDateTime;

public class TimeSlot {
    private String startDateTime;
    private String endDateTime;
    private String remarks;

    public TimeSlot(String startDateTime, String endDateTime, String remarks) {
        this.startDateTime = startDateTime;
        this.endDateTime   = endDateTime;
        this.remarks       = remarks;
    }

    public boolean overlaps(TimeSlot other) {
        LocalDateTime s1 = DateTimeUtil.parse(this.startDateTime);
        LocalDateTime e1 = DateTimeUtil.parse(this.endDateTime);
        LocalDateTime s2 = DateTimeUtil.parse(other.startDateTime);
        LocalDateTime e2 = DateTimeUtil.parse(other.endDateTime);
        return s1.isBefore(e2) && s2.isBefore(e1);
    }

    public boolean isValidSlot() {
        return DateTimeUtil.validateDateTime(startDateTime)
            && DateTimeUtil.validateDateTime(endDateTime)
            && startDateTime.compareTo(endDateTime) < 0;
    }

    public String getStartDateTime() { return startDateTime; }
    public String getEndDateTime()   { return endDateTime; }
    public String getRemarks()       { return remarks; }
}
