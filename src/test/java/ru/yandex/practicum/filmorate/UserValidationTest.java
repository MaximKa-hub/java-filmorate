package ru.yandex.practicum.filmorate;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.User;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class UserValidationTest {

    @Test
    void rejectsEmailWithoutAtSign() {
        User user = new User();
        user.setEmail("maxexample.com");
        user.setLogin("maxim");
        user.setName("Максим");
        user.setBirthday(LocalDate.of(2000, 2, 2));

        assertThrows(ValidationException.class, user::validate);
    }

    @Test
    void rejectsEmptyEmail() {
        User user = new User();
        user.setEmail("");
        user.setLogin("maxim");
        user.setName("Максим");
        user.setBirthday(LocalDate.of(2000, 2, 2));

        assertThrows(ValidationException.class, user::validate);
    }

    @Test
    void rejectsEmptyLogin() {
        User user = new User();
        user.setEmail("max@example.com");
        user.setLogin("");
        user.setName("Максим");
        user.setBirthday(LocalDate.of(2000, 2, 2));

        assertThrows(ValidationException.class, user::validate);
    }

    @Test
    void rejectsLoginContainingSpace() {
        User user = new User();
        user.setEmail("max@example.com");
        user.setLogin("max im");
        user.setName("Максим");
        user.setBirthday(LocalDate.of(2000, 2, 2));

        assertThrows(ValidationException.class, user::validate);
    }

    @Test
    void acceptsBirthdayToday() {
        User user = userWithBirthday(LocalDate.now());

        assertDoesNotThrow(user::validate);
    }

    @Test
    void rejectsBirthdayInFuture() {
        User user = userWithBirthday(LocalDate.now().plusDays(1));

        assertThrows(ValidationException.class, user::validate);
    }

    @Test
    void usesLoginWhenDisplayNameIsEmpty() {
        User user = userWithBirthday(LocalDate.of(2000, 2, 2));
        user.setName("");
        user.validate();

        assertEquals(user.getLogin(), user.getName());
    }

    public User userWithBirthday(LocalDate dateBirthDay) {
        User user = new User();
        user.setLogin("maxim");
        user.setEmail("max@example.com");
        user.setName("Максим");
        user.setBirthday(dateBirthDay);
        return user;
    }
}
