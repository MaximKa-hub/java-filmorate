package ru.yandex.practicum.filmorate.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.practicum.filmorate.model.User;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/users")
public class UserController {

    private final Map<Integer, User> users = new HashMap<>();
    private int nextId = 1;

    @PostMapping
    public synchronized User create(@RequestBody User user) {
        user.validate();

        user.setId(nextId++);
        users.put(user.getId(), user);
        log.info("Пользователь с id={} создан", user.getId());

        return user;
    }

    @GetMapping
    public synchronized List<User> findAll() {
        return List.copyOf(users.values());
    }

    @PutMapping
    public synchronized User update(@RequestBody User user) {
        int id = user.getId();

        if (!users.containsKey(id)) {
            log.warn("Не удалось обновить данные: id={} пользователя не найден", id);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден");
        }

        user.validate();
        users.put(id, user);
        log.info("Обновлён пользователь с id={}", id);

        return user;
    }
}
