import java.util.*;

enum Genre {
    THRILLER, HORROR, COMEDY
}

class Movie {
    private String name;
    private Genre genre;

    public Movie(String name, Genre genre) {
        this.name = name;
        this.genre = genre;
    }

    public String getName() {
        return name;
    }

    public Genre getGenre() {
        return genre;
    }
}

// Observer
interface MovieObserver {
    void update(Movie movie);
}

// Subject
interface MovieSubject {
    void subscribe(Genre genre, MovieObserver observer);
    void unsubscribe(Genre genre, MovieObserver observer);
    void notifyObservers(Movie movie);
}

// Concrete Subject
class MovieFlix implements MovieSubject {
    private Map<Genre, Set<MovieObserver>> subscribers = new HashMap<>();

    public MovieFlix() {
        for (Genre genre : Genre.values()) {
            subscribers.put(genre, new LinkedHashSet<>());
        }
    }

    public void subscribe(Genre genre, MovieObserver observer) {
        subscribers.get(genre).add(observer);
    }

    public void unsubscribe(Genre genre, MovieObserver observer) {
        subscribers.get(genre).remove(observer);
    }

    public void notifyObservers(Movie movie) {
        for (MovieObserver observer : subscribers.get(movie.getGenre())) {
            observer.update(movie);
        }
    }

    public void uploadMovie(Movie movie) {
        System.out.println("\nNew movie uploaded: " + movie.getName());
        notifyObservers(movie);
    }
}

// Concrete Observer
class User implements MovieObserver {
    private String name;
    private MovieSubject platform;
    private Set<Genre> favorites = EnumSet.noneOf(Genre.class);

    public User(String name, MovieSubject platform) {
        this.name = name;
        this.platform = platform;
    }

    public void addFavorite(Genre genre) {
        favorites.add(genre);
        platform.subscribe(genre, this);
    }

    public void removeFavorite(Genre genre) {
        favorites.remove(genre);
        platform.unsubscribe(genre, this);
    }

    public void update(Movie movie) {
        System.out.println("Notification to " + name + ": " + movie.getName()
                + " (" + movie.getGenre() + ") is now available.");
    }
}

public class Main {
    public static void main(String[] args) {
        MovieFlix movieFlix = new MovieFlix();

        User sara = new User("Sara", movieFlix);
        User omar = new User("Omar", movieFlix);

        sara.addFavorite(Genre.HORROR);
        sara.addFavorite(Genre.COMEDY);
        omar.addFavorite(Genre.THRILLER);

        movieFlix.uploadMovie(new Movie("The Conjuring", Genre.HORROR));
        movieFlix.uploadMovie(new Movie("Se7en", Genre.THRILLER));

        // users can update their favorites at any time
        sara.removeFavorite(Genre.HORROR);
        omar.addFavorite(Genre.HORROR);

        movieFlix.uploadMovie(new Movie("Insidious", Genre.HORROR));
        movieFlix.uploadMovie(new Movie("The Mask", Genre.COMEDY));
    }
}