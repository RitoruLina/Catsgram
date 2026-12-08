package ru.yandex.practicum.catsgram.service;

import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.catsgram.exception.ConditionsNotMetException;
import ru.yandex.practicum.catsgram.exception.DuplicatedDataException;
import ru.yandex.practicum.catsgram.model.User;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class UserService {

        private final Map<Long, User> users = new HashMap<>();
        private Long nextId = 1L;

        @GetMapping
        public Collection<User> getUsers() {
            return users.values();
        }

        public User addUser(@RequestBody User user) {
            if (user.getEmail() == null || user.getEmail().isBlank()) {
                throw new ConditionsNotMetException("Имейл должен быть указан");
            }

            boolean emailExists = users.values().stream()
                    .anyMatch(u -> u.getEmail().equals(user.getEmail()));
            if (emailExists) {
                throw new DuplicatedDataException("Этот имейл уже используется");
            }

            user.setId(getNextId());
            user.setRegistrationDate(LocalDate.now());
            users.put(user.getId(), user);

            return user;
        }

        public User updateUser(@RequestBody User user) {
            if (user.getId() == null) {
                throw new ConditionsNotMetException("Id должен быть указан");
            }

            User existing = users.get(user.getId());
            if (existing == null) {
                throw new ConditionsNotMetException("Пользователь с таким id не найден");
            }

            if (user.getEmail() != null) {
                boolean emailTaken = users.values().stream()
                        .anyMatch(u -> !u.getId().equals(user.getId())
                                && u.getEmail().equals(user.getEmail()));
                if (emailTaken) {
                    throw new DuplicatedDataException("Этот имейл уже используется");
                }
                existing.setEmail(user.getEmail());
            }

            if (user.getUsername() != null) {
                existing.setUsername(user.getUsername());
            }

            if (user.getPassword() != null) {
                existing.setPassword(user.getPassword());
            }

            return existing;
        }

        public Optional<User> findUserById(Long id) {
            return Optional.ofNullable(users.get(id));
        }

        private Long getNextId() {
            return nextId++;
        }
}
