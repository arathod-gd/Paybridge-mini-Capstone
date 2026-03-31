package org.paybridge.model;

import java.time.Instant;

public class LogEntry {
    private int id;
    private Integer rawMessageId;
    private String message;
    private String logLevel;
    private Instant createdAt;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Integer getRawMessageId() {
        return rawMessageId;
    }

    public void setRawMessageId(Integer rawMessageId) {
        this.rawMessageId = rawMessageId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getLogLevel() {
        return logLevel;
    }

    public void setLogLevel(String logLevel) {
        this.logLevel = logLevel;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
