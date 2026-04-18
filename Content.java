// Content.java
// Product Interface — Factory Method Pattern
public interface Content {
    String getTitle();
    String getType();       // "Workout" or "Movie"
    String getMeta();       // duration, intensity, genre
    String getDescription();
}
