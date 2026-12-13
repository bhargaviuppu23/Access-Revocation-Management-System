package com.accessrevocation.entity;

import com.accessrevocation.enums.HistoryAction;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "access_history")
public class AccessHistory {
    @Id
    private String id;
    private String userId;
    private String userEmail;
    private HistoryAction action;
    private String performedBy;
    private String performedByEmail;
    private String reason;
    private Instant performedAt;

    public AccessHistory() {}

    public AccessHistory(String userId, String userEmail, HistoryAction action,
                         String performedBy, String performedByEmail, String reason) {
        this.userId = userId;
        this.userEmail = userEmail;
        this.action = action;
        this.performedBy = performedBy;
        this.performedByEmail = performedByEmail;
        this.reason = reason;
        this.performedAt = Instant.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }
    public HistoryAction getAction() { return action; }
    public void setAction(HistoryAction action) { this.action = action; }
    public String getPerformedBy() { return performedBy; }
    public void setPerformedBy(String performedBy) { this.performedBy = performedBy; }
    public String getPerformedByEmail() { return performedByEmail; }
    public void setPerformedByEmail(String performedByEmail) { this.performedByEmail = performedByEmail; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public Instant getPerformedAt() { return performedAt; }
    public void setPerformedAt(Instant performedAt) { this.performedAt = performedAt; }
}
