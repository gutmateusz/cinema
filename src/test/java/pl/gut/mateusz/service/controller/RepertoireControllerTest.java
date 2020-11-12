package pl.gut.mateusz.service.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import pl.gut.mateusz.domain.dao.Repertoire;
import pl.gut.mateusz.repository.RepertoireRepository;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.yml")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
public class RepertoireControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RepertoireRepository repertoireRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("should return saved Repertoire")
    public void test1A() throws Exception {
        mockMvc.perform(post("/api/repertoires")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Repertoire.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception in method save Repertoire")
    public void test1B() throws Exception {
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Repertoire.builder()

                        .build())))
                .andExpect(status().is(200));
    }


    @Test
    @DisplayName("should return updated Repertoire")
    public void test2A() throws Exception {
        var repertoireId = 1L;

        mockMvc.perform(put("/api/repertoires/" + repertoireId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Repertoire.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception in method update Repertoire")
    public void test2B() throws Exception {
        var repertoireId = 1L;

        mockMvc.perform(put("/api/repertoires/" + repertoireId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Repertoire.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return Repertoire by get method")
    public void test3A() throws Exception {
        var repertoireId = 1L;

        mockMvc.perform(get("/api/repertoires/" + repertoireId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Repertoire.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception in method method get Repertoire")
    public void test3B() throws Exception {
        var repertoireId = 1L;

        mockMvc.perform(get("/api/repertoires/" + repertoireId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Repertoire.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should delete Repertoire by id")
    public void test4A() throws Exception {
        var repertoireId = 1L;

        mockMvc.perform(delete("/api/repertoires/" + repertoireId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Repertoire.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception in method method deleteRepertoire ")
    public void test4B() throws Exception {
        var repertoireId = 1L;

        mockMvc.perform(delete("/api/repertoires/" + repertoireId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Repertoire.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should page of Repertoires")
    public void test5A() throws Exception {

        mockMvc.perform(get("/api/repertoires/date")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Repertoire.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return page of Repertoires by Movie id")
    public void test6A() throws Exception {
        var movieId = 1L;

        mockMvc.perform(get("/api/repertoires")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Repertoire.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return set of Repertoires by Movie id")
    public void test7A() throws Exception {
        var movieId = 1L;

        mockMvc.perform(get("/api/repertoires/movies/" + movieId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Repertoire.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    private Repertoire getRepertoire(){
        return Repertoire.builder()
                .dataTimeStart(LocalDateTime.now().minusDays(1))
                .build();
    }
}
