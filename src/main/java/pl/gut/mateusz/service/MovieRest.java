package pl.gut.mateusz.service;

import pl.gut.mateusz.domain.moreign.api.movies.MovieApi;

public interface MovieRest {

    MovieApi loadMovieByTitle(String title);
}
