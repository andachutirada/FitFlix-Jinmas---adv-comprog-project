// WorkoutVideo.java
// Concrete Product — Factory Method Pattern
public class WorkoutVideo implements Content {
    private String title;
    private String intensity;
    private int durationMinutes;

    public WorkoutVideo(String title, String intensity, int durationMinutes) {
        this.title           = title;
        this.intensity       = intensity;
        this.durationMinutes = durationMinutes;
    }

    @Override public String getTitle() { return title; }
    @Override public String getType()  { return "Workout"; }
    @Override public String getMeta()  { return durationMinutes + " min · " + intensity; }
    @Override public String getDescription() {
        return "[Workout] " + title + " — " + durationMinutes + " min · " + intensity;
    }
}
