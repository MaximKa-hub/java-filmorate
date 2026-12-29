package ru.yandex.practicum.filmorate.model;

import lombok.Data;
import ru.yandex.practicum.filmorate.exception.ValidationException;

import java.time.LocalDate;

@Data
public class User {
    private int id;
    private String email;
    private String login;
    private String name;
    private LocalDate birthday;

    public void validate() {

        if (email == null || !email.contains("@")) {
            throw new ValidationException("Электронная почта должна содержать @");
        } else if (login == null || login.isBlank()) {
            throw new ValidationException("Логин не может быть пустым");
        } else if (login.contains(" ")) {
            throw new ValidationException("Логин не может содержать пробелы");
        } else if (birthday == null || birthday.isAfter(LocalDate.now())) {
            throw new ValidationException("Дата рождения не может быть в будущем");
        } else if (name == null || name.isBlank()) {
            name = login;
        }
    }
}
