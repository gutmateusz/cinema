package pl.gut.mateusz.processr;

import lombok.RequiredArgsConstructor;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.repository.MovieRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class MovieWriterImpl  implements ItemWriter<Movie> {

    private final MovieRepository movieRepository;

    @Override
    public void write(List<? extends Movie> list) throws Exception {
        movieRepository.saveAll(list);
    }
}
