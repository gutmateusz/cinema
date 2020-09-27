package pl.gut.mateusz.processr;

import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.processor.MovieCSV;

@Component
public class MovieReaderImpl {

    @StepScope
    public ItemReader<MovieCSV> readMovieCsv(String filePath) {
        BeanWrapperFieldSetMapper<MovieCSV> beanWrapperFieldSetMapper = new BeanWrapperFieldSetMapper<>();
        beanWrapperFieldSetMapper.setTargetType(MovieCSV.class);

        return new FlatFileItemReaderBuilder<MovieCSV>()
                .name("movieReader")
                .linesToSkip(1)
                .resource(new FileSystemResource(filePath))
                .delimited()
                .names("title", "description", "duration", "price", "release_date", "movie_url", "poster_url", "genre")
                .fieldSetMapper(beanWrapperFieldSetMapper)
                .build();


    }
}
