package ru.yandex.practicum.filmorate.model;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import ru.yandex.practicum.filmorate.exception.ValidationException;

import java.time.LocalDate;

/**
 * Film.
 */
@Data
@Getter
@Setter
public class Film {
    private static final LocalDate MIN_RELEASE_DATE = LocalDate.of(1895, 12, 28);

    private int id;
    private String name;
    private String description;
    private int duration;
    private LocalDate releaseDate;

    public void validate() {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Имя не может быть пустым!");
        } else if (description != null && description.length() > 200) {
            throw new ValidationException("Описание не может быть длинее 200 символов");
        } else if (releaseDate == null || releaseDate.isBefore(MIN_RELEASE_DATE)) {
            throw new ValidationException("дата выхода должна быть указана и не должна быть раньше 28.12.1895");
        } else if (duration <= 0) {
            throw new ValidationException("длинна фильма не может быть равно или меньше 0");
        }
    }
}
