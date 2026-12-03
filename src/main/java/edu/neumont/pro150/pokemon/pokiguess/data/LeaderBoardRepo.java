package edu.neumont.pro150.pokemon.pokiguess.data;

import edu.neumont.pro150.pokemon.pokiguess.model.LeaderBoard;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaderBoardRepo extends JpaRepository<LeaderBoard, Integer> {
    Optional<LeaderBoard> findByUsername(String username);
}
