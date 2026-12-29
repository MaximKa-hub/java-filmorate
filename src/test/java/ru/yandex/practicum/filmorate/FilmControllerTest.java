package ru.yandex.practicum.filmorate;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class FilmControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createsFilmAndReturnsItWithAssignedId() throws Exception {
        mockMvc.perform(post("/films")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                "name": "Матрица",
                                "description": "Описание фильма",
                                "releaseDate": "1999-10-14",
                                "duration": "134"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(greaterThan(0)))
                .andExpect(jsonPath("$.name").value("Матрица"));
    }

    @Test
    void rejectsFilmWithEmptyName() throws Exception {
        mockMvc.perform(post("/films")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                "name": "",
                                "description": "Описание фильма",
                                "releaseDate": "1999-10-14",
                                "duration": "134"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listsPreviouslyCreatedFilm() throws Exception {
        mockMvc.perform(post("/films")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                "name": "Гладиатор",
                                "description": "Фильм про гладиатора",
                                "releaseDate": "2000-05-18",
                                "duration": "155"
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/films"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name").value(hasItem("Гладиатор")));
    }

    @Test
    void updatesExistingFilmAndReturnsIt() throws Exception {
        String response = mockMvc.perform(post("/films")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Чужой",
                                  "description": "Фантастический фильм",
                                  "releaseDate": "1979-05-25",
                                  "duration": 117
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        int id = JsonPath.read(response, "$.id");

        mockMvc.perform(put("/films")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id": %d,
                                  "name": "Чужой (1979)",
                                  "description": "Фантастический фильм",
                                  "releaseDate": "1979-05-25",
                                  "duration": 117
                                }
                                """.formatted(id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Чужой (1979)"));

        mockMvc.perform(get("/films"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id==%d)].name".formatted(id))
                        .value(hasItem("Чужой (1979)")));
    }
}
