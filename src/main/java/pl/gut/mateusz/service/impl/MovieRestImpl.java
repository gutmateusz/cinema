package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import pl.gut.mateusz.domain.moreign.api.movies.MovieApi;
import pl.gut.mateusz.service.MovieRest;

@Service
@RequiredArgsConstructor
public class MovieRestImpl implements MovieRest {

    private final RestTemplate restTemplate;

    @Override
    public MovieApi loadMovieByTitle(String title) {
        String url = "http://www.omdbapi.com/?t=" + title + "&apikey=510c31e6";

        return restTemplate.getForObject(url, MovieApi.class);
    }
}
