package pl.gut.mateusz.domain.processor;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MovieCSV {

    private String title;

    private String description;

    private Integer duration;

    private String price;

    private String release_date;

    private String movie_url;

    private String poster_url;

    private String genre;
}
