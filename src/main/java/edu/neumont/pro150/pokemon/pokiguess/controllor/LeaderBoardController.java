package edu.neumont.pro150.pokemon.pokiguess.controllor;

/**
 * LeaderBoard
 */
import edu.neumont.pro150.pokemon.pokiguess.data.LeaderBoardRepo;
import edu.neumont.pro150.pokemon.pokiguess.model.Difficulty;
import edu.neumont.pro150.pokemon.pokiguess.model.LeaderBoard;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/leaderboard")
public class LeaderBoardController {

    private final LeaderBoardRepo leaderBoardRepo;

    public LeaderBoardController(LeaderBoardRepo leaderBoardRepo) {
        this.leaderBoardRepo = leaderBoardRepo;
    }

    /**
     * Shows the top 10 scores. The filter dropdown sends ?filter=EASY / MEDIUM / HARD / ALL.
     * No filter in the URL (the first visit) means ALL.
     */
    @GetMapping("")
    public String board(@RequestParam(defaultValue = "ALL") String filter, Model model) {
        model.addAttribute("projName", "PokiGuess");
        model.addAttribute("heading", "Leader Board");

        Difficulty difficulty = toDifficulty(filter);
        List<LeaderBoard> scores = (difficulty == null)
                ? leaderBoardRepo.findTop10ByOrderByScoreDesc()
                : leaderBoardRepo.findTop10ByDifficultyOrderByScoreDesc(difficulty);

        model.addAttribute("scores", scores);
        // what the dropdown should show as selected after the page reloads
        model.addAttribute("filter", difficulty == null ? "ALL" : difficulty.name());
        return "leaderboard";
    }

    /** "easy" / "EASY" -> Difficulty.EASY; "ALL" or anything unknown -> null (meaning: no filter). */
    private Difficulty toDifficulty(String filter) {
        try {
            return Difficulty.valueOf(filter.trim().toUpperCase());
        } catch (IllegalArgumentException notADifficulty) {
            return null;
        }
    }
}
