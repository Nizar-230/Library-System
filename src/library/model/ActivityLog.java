package library.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ActivityLog {
    private final String logId;
    private final LocalDateTime timestamp;
    private final String action;
    private final String actorId;

    public ActivityLog(String logId, String action, String actorId) {
        this.logId = logId;
        this.action = action;
        this.actorId = actorId;
        this.timestamp = LocalDateTime.now();
    }

    public void record() {
        // Log tersimpan di dalam memori ArrayList LibraryService
    }

    public String getLogId() {
        return logId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getAction() {
        return action;
    }

    public String getActorId() {
        return actorId;
    }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return String.format("[%s] %s | Aktor: %s | %s",
                logId, timestamp.format(fmt), actorId, action);
    }
}
