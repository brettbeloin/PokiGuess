package edu.neumont.pro150.pokemon.pokiguess.controllor;

import edu.neumont.pro150.pokemon.pokiguess.data.PokemonRepo;
import edu.neumont.pro150.pokemon.pokiguess.model.GenerationName;
import edu.neumont.pro150.pokemon.pokiguess.model.PokemonDoc;
import edu.neumont.pro150.pokemon.pokiguess.service.PokeAPIService;
import jakarta.servlet.http.HttpSession;
import java.security.Principal;
import java.util.List;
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
    final PokemonRepo g_repo;

    Game(PokeAPIService apiService, PokemonRepo repo) {
        this.g_apiService = apiService;
        this.g_repo = repo;
    }

    @ModelAttribute("projName")
    public String addAppName() {
        return "PokiGuess";
    }

    @GetMapping("")
    public String game(Model model, HttpSession session) {
        model.addAttribute("pokemon", (PokemonDoc) session.getAttribute("pokemon"));

        if ((PokemonDoc) session.getAttribute("pokemon") == null) {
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
        // g_given_pokemon = PopulateTestData(g_given_pokemon, 151); // test to see if array holds corectly

        PokemonDoc mystery = null;
        boolean is_true = false;

        do {
            GenerationName g = GenerationName.fromId(gen);
            int first = onlyGen ? g.getOff_set() + 1 : 1; // Johto only: 152, otherwise: 1
            int last = g.getLimit(); // Johto: 251
            int dexId = ThreadLocalRandom.current().nextInt(first, last + 1); // random number in [first, last]
                mystery = g_repo.findByPokedexID(dexId).orElseThrow();
                is_true = true;

            // if (g_given_pokemon.size() == (last - first) + 1) return "redirect:/game/select";
            //
            // if (!g_given_pokemon.contains(dexId)) {
            //     mystery = g_repo.findByPokedexID(dexId).orElseThrow();
            //     g_given_pokemon.add(dexId);
            //     is_true = true;
            // }
        } while (!is_true);

        session.setAttribute("pokemon", mystery); // this player's round only

        return "redirect:/game";
    }

    @PostMapping("/guess")
    public String doGuess(Model model, Principal principal, HttpSession session) {
        return "redirect:/game";
    }

    private List<Integer> PopulateTestData(List<Integer> list, int limit) {
        for (int i = 0; i < limit; i++) {
            list.add(i);
        }

        return list;
    }
}
