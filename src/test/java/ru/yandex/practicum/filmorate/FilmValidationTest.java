package ru.yandex.practicum.filmorate;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FilmValidationTest {

    @Test
    void rejectsFilmWithEmptyName() {
        Film film = new Film();
        film.setName("");
        film.setDescription("Первое описание");
        film.setDuration(90);
        film.setReleaseDate(LocalDate.of(2021, 1, 1));

        assertThrows(ValidationException.class, film::validate);
    }

    @Test
    void acceptsDescriptionWithExactly200Characters() {
        Film film = filmWithDescription("a".repeat(200));

        assertDoesNotThrow(film::validate);
    }

    @Test
    void rejectsDescriptionWith201Characters() {
        Film film = filmWithDescription("a".repeat(201));

        assertThrows(ValidationException.class, film::validate);
    }

    @Test
    void acceptsReleaseDateOnDecember28_1895() {
        Film film = filmWithDescription("описание фильма");
        film.setReleaseDate(LocalDate.of(1895, 12, 28));

        assertDoesNotThrow(film::validate);
    }

    @Test
    void rejectsReleaseDateBeforeDecember28_1895() {
        Film film = filmWithDescription("описание фильма");
        film.setReleaseDate(LocalDate.of(1895, 12, 27));

        assertThrows(ValidationException.class, film::validate);
    }

    @Test
    void rejectsZeroDuration() {
        Film film = filmWithDescription("Описание фильма");
        film.setDuration(0);

        assertThrows(ValidationException.class, film::validate);
    }

    @Test
    void acceptsOneMinuteDuration() {
        Film film = filmWithDescription("описание фильма");
        film.setDuration(1);

        assertDoesNotThrow(film::validate);
    }

    private Film filmWithDescription(String description) {
        Film film = new Film();
        film.setName("Матрица");
        film.setDescription(description);
        film.setReleaseDate(LocalDate.of(1999, 10, 14));
        film.setDuration(134);
        return film;
    }
}
