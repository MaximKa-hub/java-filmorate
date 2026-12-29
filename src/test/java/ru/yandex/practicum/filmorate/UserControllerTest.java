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
public class UserControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void createsUserAndUsesLoginWhenNameIsEmpty() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "max@example.com",
                                  "login": "max",
                                  "name": "",
                                  "birthday": "2000-02-02"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(greaterThan(0)))
                .andExpect(jsonPath("$.login").value("max"))
                .andExpect(jsonPath("$.name").value("max"));
    }

    @Test
    void rejectsUserWithInvalidEmail() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "maxexample.com",
                                  "login": "max",
                                  "name": "Максим",
                                  "birthday": "2000-02-02"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Электронная почта должна содержать @"));
    }

    @Test
    void rejectsRequestWithoutBody() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listsPreviouslyCreatedUser() throws Exception {
        mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                            {
                              "email": "alex@example.com",
                              "login": "alex",
                              "name": "Александр",
                              "birthday": "2001-01-01"
                            }
                            """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].login").value(hasItem("alex")));
    }

    @Test
    void updatesExistingUserAndReturnsIt() throws Exception {
        String response = mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                {
                                  "email": "max@example.com",
                                  "login": "max",
                                  "name": "Максим",
                                  "birthday": "2000-02-02"
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        int id = JsonPath.read(response, "$.id");

        mockMvc.perform(put("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                {
                                  "id": %d,
                                  "email": "max@example.com",
                                  "login": "max",
                                  "name": "Макс",
                                  "birthday": "2000-02-02"
                                }
                                """.formatted(id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Макс"));

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == %d)].name".formatted(id)).value(hasItem("Макс")));
    }
}
