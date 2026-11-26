package edu.neumont.pro150.pokemon.pokiguess.data;

import edu.neumont.pro150.pokemon.pokiguess.model.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Two derived queries: Spring writes the SQL from the method names. */
public interface UserRepo extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);      // at every login

    boolean existsByUsername(String username);              // at register: is the name taken?
}
