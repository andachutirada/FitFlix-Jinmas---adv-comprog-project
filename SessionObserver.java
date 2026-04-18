// SessionObserver.java
// Observer Interface — Observer Pattern
public interface SessionObserver {
    String getName();
    void onSessionEvent(String userName, String event);
}

// ─────────────────────────────────────────────────────

// Coach observer — notifies when session starts/ends
class CoachObserver implements SessionObserver {
    private String coachName;

    public CoachObserver(String coachName) { this.coachName = coachName; }

    @Override public String getName() { return "Coach " + coachName; }

    @Override
    public void onSessionEvent(String userName, String event) {
        System.out.println("[Coach " + coachName + "] " + userName + " — " + event);
    }
}

// ─────────────────────────────────────────────────────

// FitnessTracker observer — logs calories and time
class FitnessTrackerObserver implements SessionObserver {
    @Override public String getName() { return "Fitness Tracker"; }

    @Override
    public void onSessionEvent(String userName, String event) {
        System.out.println("[Fitness Tracker] Logging for " + userName + ": " + event);
    }
}

// ─────────────────────────────────────────────────────

// TVDisplay observer — updates what's on screen
class TVDisplayObserver implements SessionObserver {
    @Override public String getName() { return "TV Display"; }

    @Override
    public void onSessionEvent(String userName, String event) {
        System.out.println("[TV Display] " + event);
    }
}
