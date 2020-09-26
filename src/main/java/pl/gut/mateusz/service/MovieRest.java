package pl.gut.mateusz.service;

import pl.gut.mateusz.domain.foreign_api_movies.MovieApi;

public interface MovieRest {
    MovieApi loadMovieByTitle(String title);
}
