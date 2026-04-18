// ContentFactory.java
// Factory — Factory Method Pattern
public class ContentFactory {

    /**
     * Creates a WorkoutVideo. Client never calls 'new WorkoutVideo()' directly.
     */
    public static Content createWorkout(String title, String intensity, int minutes) {
        return new WorkoutVideo(title, intensity, minutes);
    }

    /**
     * Creates a MovieContent. Client never calls 'new MovieContent()' directly.
     */
    public static Content createMovie(String title, String genre, String duration) {
        return new MovieContent(title, genre, duration);
    }
}
