package pl.gut.mateusz.domain.moreign.api.movies;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RatingApi {
    @JsonProperty("Source")
    private String source;
    @JsonProperty("Value")
    private String value;
}
