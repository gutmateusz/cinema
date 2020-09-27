package pl.gut.mateusz.processr;

import lombok.RequiredArgsConstructor;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.domain.enums.Genre;
import pl.gut.mateusz.domain.processor.MovieCSV;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
@RequiredArgsConstructor
public class MovieProcessorImpl implements ItemProcessor<MovieCSV, Movie> {

    @Override
    public Movie process(MovieCSV movieCSV) throws Exception {
        final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        return Movie.builder()
                .title(movieCSV.getTitle())
                .description(movieCSV.getDescription())
                .duration(movieCSV.getDuration())
                .price(new BigDecimal(movieCSV.getPrice()))
                .releaseDate(LocalDate.parse(movieCSV.getRelease_date(), dtf))
                .movieUrl(movieCSV.getMovie_url())
                .posterUrl(movieCSV.getPoster_url())
                .genre(Genre.valueOf(movieCSV.getGenre()))
                .build();
    }
}
