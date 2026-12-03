package edu.neumont.pro150.pokemon.pokiguess.data;

import edu.neumont.pro150.pokemon.pokiguess.model.Difficulty;
import edu.neumont.pro150.pokemon.pokiguess.model.LeaderBoard;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaderBoardRepo extends JpaRepository<LeaderBoard, Integer> {
    Optional<LeaderBoard> findByUsername(String username);

    /** The 10 highest scores, any difficulty, highest first. */
    List<LeaderBoard> findTop10ByOrderByScoreDesc();

    /** The 10 highest scores for one difficulty, highest first. */
    List<LeaderBoard> findTop10ByDifficultyOrderByScoreDesc(Difficulty difficulty);
}
