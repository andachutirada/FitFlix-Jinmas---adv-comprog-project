// MovieContent.java
// Concrete Product — Factory Method Pattern
public class MovieContent implements Content {
    private String title;
    private String genre;
    private String duration;

    public MovieContent(String title, String genre, String duration) {
        this.title    = title;
        this.genre    = genre;
        this.duration = duration;
    }

    @Override public String getTitle() { return title; }
    @Override public String getType()  { return "Movie"; }
    @Override public String getMeta()  { return duration + " · " + genre; }
    @Override public String getDescription() {
        return "[Movie] " + title + " — " + duration + " · " + genre;
    }
}
