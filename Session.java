// Session.java
// Subject (Observable) — Observer Pattern
import java.util.ArrayList;
import java.util.List;

public class Session {
    private String userName;
    private List<Content> queue = new ArrayList<>();
    private List<SessionObserver> observers = new ArrayList<>();
    private boolean active = false;
    private int caloriesBurned = 0;
    private int elapsedSeconds = 0;

    public Session(String userName) { this.userName = userName; }

    // ── Observer management ───────────────────────────
    public void addObserver(SessionObserver o)    { observers.add(o); }
    public void removeObserver(SessionObserver o) { observers.remove(o); }
    public List<SessionObserver> getObservers()   { return observers; }

    public void notifyObservers(String event) {
        for (SessionObserver o : observers) {
            o.onSessionEvent(userName, event);
        }
    }

    // ── Queue management ──────────────────────────────
    public void addToQueue(Content c)         { queue.add(c); }
    public void removeFromQueue(int index)    { if (index >= 0 && index < queue.size()) queue.remove(index); }
    public List<Content> getQueue()           { return queue; }
    public void clearQueue()                  { queue.clear(); }

    // ── Session control ───────────────────────────────
    public void start() {
        active = true;
        caloriesBurned = 0;
        elapsedSeconds = 0;
        notifyObservers("Session started! Content loaded: " + queue.size() + " items.");
    }

    public void end() {
        active = false;
        notifyObservers("Session ended. Burned " + caloriesBurned
                      + " kcal in " + (elapsedSeconds / 60) + " min.");
    }

    public void tick() {
        if (active) {
            elapsedSeconds++;
            caloriesBurned = (int)(elapsedSeconds * 0.13);
            if (elapsedSeconds % 20 == 0) {
                notifyObservers("Calories burned: " + caloriesBurned + " kcal | Time: "
                              + (elapsedSeconds / 60) + " min " + (elapsedSeconds % 60) + " sec");
            }
        }
    }

    // ── Getters ───────────────────────────────────────
    public String getUserName()    { return userName; }
    public boolean isActive()      { return active; }
    public int getCalories()       { return caloriesBurned; }
    public int getElapsedSeconds() { return elapsedSeconds; }
}
