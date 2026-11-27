
package com.savepointbase.service;

import com.savepointbase.model.User;
import com.savepointbase.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final SteamIdValidator steamIdValidator;

    public UserService(
            UserRepository userRepository,
            SteamIdValidator steamIdValidator
    ) {
        this.userRepository = userRepository;
        this.steamIdValidator = steamIdValidator;
    }

    @Transactional
    public User findOrCreateBySteamId(String steamId) {

        if (!steamIdValidator.isValid(steamId)) {
            throw new IllegalArgumentException(
                    "SteamID64 inválido."
            );
        }

        return userRepository.findBySteamId(steamId)
                .orElseGet(() ->
                        userRepository.save(new User(steamId))
                );
    }

    public Optional<User> findById(UUID userId) {
        return userRepository.findById(userId);
    }
}
