package pl.gut.mateusz.config;

import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.core.task.TaskExecutor;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.domain.processor.MovieCSV;
import pl.gut.mateusz.processr.MovieProcessorImpl;
import pl.gut.mateusz.processr.MovieReaderImpl;
import pl.gut.mateusz.processr.MovieWriterImpl;

@Configuration
@RequiredArgsConstructor
public class MovieCsvBatchConfig {
    private final JobBuilderFactory jobBuilderFactory;
    private final StepBuilderFactory stepBuilderFactory;
    private final MovieProcessorImpl movieProcessor;
    private final MovieReaderImpl movieReader;
    private final MovieWriterImpl movieWriter;


    private TaskExecutor taskExecutor() {
        SimpleAsyncTaskExecutor simpleAsyncTaskExecutor = new SimpleAsyncTaskExecutor("batch");
        simpleAsyncTaskExecutor.setConcurrencyLimit(10);
        return simpleAsyncTaskExecutor;
    }

    private Step createCSVProcessorSteps(String filePath) {
        return stepBuilderFactory
                .get("csvMovieStep")
                .<MovieCSV, Movie>chunk(1000)
                .reader(movieReader.readMovieCsv(filePath))
                .processor(movieProcessor)
                .writer(movieWriter)
                .taskExecutor(taskExecutor())
                .build();
    }

    public Job csvMovieJob(String filePath) {
        return jobBuilderFactory
                .get("csvMovieJob")
                .incrementer(new RunIdIncrementer())
                .flow(createCSVProcessorSteps(filePath))
                .end()
                .build();
    }
}
