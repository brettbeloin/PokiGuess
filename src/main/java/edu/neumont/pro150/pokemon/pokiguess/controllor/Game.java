package edu.neumont.pro150.pokemon.pokiguess.controllor;

import edu.neumont.pro150.pokemon.pokiguess.data.LeaderBoardRepo;
import edu.neumont.pro150.pokemon.pokiguess.data.PokemonRepo;
import edu.neumont.pro150.pokemon.pokiguess.data.UserRepo;
import edu.neumont.pro150.pokemon.pokiguess.model.Difficulty;
import edu.neumont.pro150.pokemon.pokiguess.model.GameState;
import edu.neumont.pro150.pokemon.pokiguess.model.GenerationName;
import edu.neumont.pro150.pokemon.pokiguess.model.LeaderBoard;
import edu.neumont.pro150.pokemon.pokiguess.model.PokemonDoc;
import edu.neumont.pro150.pokemon.pokiguess.model.User;
import edu.neumont.pro150.pokemon.pokiguess.service.PokeAPIService;
import jakarta.servlet.http.HttpSession;
import java.security.Principal;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * <table class="striped">
 * <caption>Regional Pokédex Ranges</caption>
 * <thead>
 * <tr>
 * <th scope="col">Region</th>
 * <th scope="col">Pokédex Range</th>
 * </tr>
 * </thead>
 * <tbody>
 * <tr>
 * <th scope="row">Kanto</th>
 * <td>1 - 151</td>
 * </tr>
 * <tr>
 * <th scope="row">Johto</th>
 * <td>152 - 251</td>
 * </tr>
 * <tr>
 * <th scope="row">Hoenn</th>
 * <td>252 - 386</td>
 * </tr>
 * <tr>
 * <th scope="row">Sinnoh</th>
 * <td>387 - 493</td>
 * </tr>
 * <tr>
 * <th scope="row">Unova</th>
 * <td>494 - 649</td>
 * </tr>
 * <tr>
 * <th scope="row">Kalos</th>
 * <td>650 - 721</td>
 * </tr>
 * <tr>
 * <th scope="row">Alola</th>
 * <td>722 - 809</td>
 * </tr>
 * <tr>
 * <th scope="row">Galar and Hisui</th>
 * <td>810 - 905</td>
 * </tr>
 * <tr>
 * <th scope="row">Paldea and Kitakami</th>
 * <td>906 - 1025</td>
 * </tr>
 * </tbody>
 * </table>
 */
@Controller
@RequestMapping("/game")
@ControllerAdvice
public class Game {
    final PokeAPIService g_apiService;
    final PokemonRepo g_pokemon_repo;
    final UserRepo g_user_repo;
    final LeaderBoardRepo g_leaderboard_repo;

    Game(PokeAPIService apiService, PokemonRepo pokemon_repo, UserRepo user_repo, LeaderBoardRepo leaderBoard_repo) {
        this.g_apiService = apiService;
        this.g_pokemon_repo = pokemon_repo;
        this.g_user_repo = user_repo;
        this.g_leaderboard_repo = leaderBoard_repo;
    }

    @ModelAttribute("projName")
    public String addAppName() {
        return "PokiGuess";
    }

    @GetMapping("")
    public String game(Model model, HttpSession session) {
        GameState state = (GameState) session.getAttribute("gameInfo");
        model.addAttribute("pokemon", state);

        if (state == null) {
            System.err.println("There is no silhouetteSprite");
            return "redirect:/game/select";
        }

        return "game";
    }

    @GetMapping("/select")
    public String select(Model model) {
        model.addAttribute("projName", "PokiGuess");
        model.addAttribute("heading", "Select Screen");
        return "selectScreen";
    }

    @PostMapping("")
    public String clicked(
            @RequestParam String diff,
            @RequestParam String game,
            @RequestParam int gen,
            @RequestParam("only_gen") boolean onlyGen,
            Model model,
            Principal principle,
            HttpSession session) {
        model.addAttribute("heading", "Guess that Pokemon!");
        GameState game_state = null;
        foo baz = GenerateDexNumber(gen, onlyGen);
        PokemonDoc m = g_pokemon_repo.findByPokedexID(baz.dex_id()).orElseThrow();

        switch (diff) {
            case "EASY" -> game_state = new GameState(1, 0, gen, Difficulty.EASY, m, onlyGen);
            case "MEDIUM" -> game_state = new GameState(1, 0, gen, Difficulty.MEDIUM, m, onlyGen);
            case "HARD" -> game_state = new GameState(1, 0, gen, Difficulty.HARD, m, onlyGen);
        }

        session.setAttribute("gameInfo", game_state);

        return "redirect:/game";
    }

    @PostMapping("/guess")
    public String doGuess(
            @RequestParam("guess") String guessed_name, Model model, Principal principal, HttpSession session) {
        GameState state = (GameState) session.getAttribute("gameInfo");
        if (state == null) return "redirect:/game/select";

        state.getGame_kown_pokemon().add(state.getGame_current_pokemon().getPokedexID());

        if (guessed_name
                .toLowerCase()
                .equals(state.getGame_current_pokemon().getName().toLowerCase())) {
            System.out.println("Correct");
            state.setGame_score(state.getGame_score() + 1);
        }

        if (state.getGame_question_number() == state.getGame_diff().getNum_of_questions()) {
            System.out.printf("Your score is: %d\n", state.getGame_score());

            if (principal == null) return "redirect:/game/select";

            User user = g_user_repo.findByUsername(principal.getName()).orElseThrow();
            Optional<LeaderBoard> exist_row = g_leaderboard_repo.findByUsername(user.getUsername());
            LeaderBoard board;

            if (exist_row.isEmpty()) {
                board = new LeaderBoard(user, user.getUsername(), state.getGame_score(), state.getGame_diff());
            } else {
                board = exist_row.get();
                board.setScore(state.getGame_score());
                board.setDifficulty(state.getGame_diff());
            }

            g_leaderboard_repo.save(board);

            session.removeAttribute("gameInfo");

            return "redirect:/leaderboard";
        }

        state.setGame_question_number(state.getGame_question_number() + 1);

        PokemonDoc mystery = null;
        boolean is_true = false;
        foo bar;

        // test to see if array holds corectly
        // state.setGame_kown_pokemon(PopulateTestData(state.getGame_kown_pokemon(), 147));

        do {
            bar = GenerateDexNumber(state.getGame_gen_number(), state.getGame_only_gen());

            if (state.getGame_kown_pokemon().size() == (bar.last() - bar.first()) + 1) return "redirect:/game/select";

            if (!state.getGame_kown_pokemon().contains(bar.dex_id())) {
                mystery = g_pokemon_repo.findByPokedexID(bar.dex_id()).orElseThrow();
                // state.getGame_kown_pokemon().add(bar.dex_id());
                state.setGame_current_pokemon(mystery);
                is_true = true;
            }
        } while (!is_true);

        return "redirect:/game";
    }

    private List<Integer> PopulateTestData(List<Integer> list, int limit) {
        for (int i = 0; i < limit; i++) {
            list.add(i);
        }

        return list;
    }

    private record foo(int first, int last, int dex_id) {}

    private foo GenerateDexNumber(int gen, boolean onlyGen) {
        GenerationName g = GenerationName.fromId(gen);
        int first = onlyGen ? g.getOff_set() + 1 : 1;
        int last = g.getLimit();
        int dex_id = ThreadLocalRandom.current().nextInt(first, last + 1);

        return new foo(first, last, dex_id);
    }
}
