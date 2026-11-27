
package com.savepointbase.repository;

import com.savepointbase.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findBySteamId(String steamId);

    boolean existsBySteamId(String steamId);
}
