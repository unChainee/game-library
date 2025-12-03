package afraszczak.model;

public class Game {

    private String title;
    private Genre genre;
    private Developer developer;
    private int releaseYear;
    private double rating;

    public Game(String title, Genre genre, Developer developer, int releaseYear, double rating) {
        validate(title, developer, releaseYear, rating);
        this.title = title;
        this.genre = genre;
        this.developer = developer;
        this.releaseYear = releaseYear;
        this.rating = rating;
    }

    private void validate(String title, Developer developer, int releaseYear, double rating) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Game title cannot be empty.");
        }
        if (developer == null) {
            throw new IllegalArgumentException("Developer cannot be null.");
        }
        if (releaseYear < 1900) {
            throw new IllegalArgumentException("Release year is not valid.");
        }
        if (rating < 0 || rating > 10) {
            throw new IllegalArgumentException("Rating must be between 0 and 10.");
        }
    }

    public String getTitle() {
        return title;
    }

    public Genre getGenre() {
        return genre;
    }

    public Developer getDeveloper() {
        return developer;
    }

    public int getReleaseYear() {
        return releaseYear;
    }

    public double getRating() {
        return rating;
    }
}
