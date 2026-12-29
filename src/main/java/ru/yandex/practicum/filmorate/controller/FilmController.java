package ru.yandex.practicum.filmorate.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.practicum.filmorate.model.Film;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/films")
public class FilmController {

    private final Map<Integer, Film> films = new HashMap<>();
    private int nextId = 1;

    @PostMapping
    public synchronized Film create(@RequestBody Film film) {
        film.validate();

        film.setId(nextId++);
        films.put(film.getId(), film);
        log.info("Создан фильм и присвоен id={}", film.getId());

        return film;
    }

    @PutMapping
    public synchronized Film update(@RequestBody Film film) {
        int id = film.getId();

        if (!films.containsKey(film.getId())) {
            log.warn("Не удалось обновить фильм: id={} не найден", id);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Фильм не найден");
        }

        film.validate();
        films.put(id, film);
        log.info("Обновлен фильм с id={}", id);

        return film;
    }

    @GetMapping
    public synchronized List<Film> getAll() {
        return List.copyOf(films.values());
    }
}
