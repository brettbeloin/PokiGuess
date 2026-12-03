package edu.neumont.pro150.pokemon.pokiguess.controllor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import edu.neumont.pro150.pokemon.pokiguess.data.LeaderBoardRepo;
import edu.neumont.pro150.pokemon.pokiguess.data.PokemonRepo;
import edu.neumont.pro150.pokemon.pokiguess.data.UserRepo;
import edu.neumont.pro150.pokemon.pokiguess.model.Difficulty;
import edu.neumont.pro150.pokemon.pokiguess.model.GameState;
import edu.neumont.pro150.pokemon.pokiguess.model.LeaderBoard;
import edu.neumont.pro150.pokemon.pokiguess.model.PokemonDoc;
import edu.neumont.pro150.pokemon.pokiguess.model.User;
import edu.neumont.pro150.pokemon.pokiguess.service.PokeAPIService;
import java.security.Principal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.ui.ExtendedModelMap;

/**
 * Automated tests 2 and 3. The Game controller is created directly with fake (mock) repositories,
 * so no MongoDB, MySQL or Docker is needed.
 */
class GameTest {

    private PokemonRepo pokemonRepo;
    private UserRepo userRepo;
    private LeaderBoardRepo leaderBoardRepo;
    private Game game;
    private MockHttpSession session;

    private final PokemonDoc pikachu = new PokemonDoc("pikachu", "sprite-25.png", "silhouette-25", "cry-25.ogg", 25);
    private final PokemonDoc bulbasaur = new PokemonDoc("bulbasaur", "sprite-1.png", "silhouette-1", "cry-1.ogg", 1);

    @BeforeEach
    void setUp() {
        pokemonRepo = mock(PokemonRepo.class);
        userRepo = mock(UserRepo.class);
        leaderBoardRepo = mock(LeaderBoardRepo.class);
        game = new Game(mock(PokeAPIService.class), pokemonRepo, userRepo, leaderBoardRepo);
        session = new MockHttpSession();
    }

    /**
     * Automated test 2 (Vertical slice 1: play a round).
     * A correct guess (any capitalization) adds a point, moves to the next question and picks a new Pokemon.
     */
    @Test
    void correctGuessAddsAPointAndMovesToTheNextPokemon() {
        // Arrange: question 1 of an Easy game, the Pokemon on screen is Pikachu
        GameState state = new GameState(1, 0, 1, Difficulty.EASY, pikachu, true);
        session.setAttribute("gameInfo", state);
        when(pokemonRepo.findByPokedexID(anyInt())).thenReturn(Optional.of(bulbasaur));

        // Act: guess with different capitalization, as a guest
        String view = game.doGuess("PIKACHU", new ExtendedModelMap(), null, session);

        // Assert
        assertThat(view).isEqualTo("redirect:/game");
        assertThat(state.getGame_score()).as("correct guess adds a point").isEqualTo(1);
        assertThat(state.getGame_question_number()).as("moves to question 2").isEqualTo(2);
        assertThat(state.getGame_current_pokemon().getName()).as("a new Pokemon is picked").isEqualTo("bulbasaur");
        assertThat(state.getGame_kown_pokemon()).as("Pikachu is recorded as used").containsExactly(25);
    }

    /**
     * Automated test 3 (Vertical slice 2: save and show scores).
     * Finishing the last question while signed in UPDATES the player's existing leaderboard row
     * (no second row), stores the new score and difficulty, and ends the game.
     */
    @Test
    void finishingAGameUpdatesTheExistingLeaderboardRowInsteadOfAddingANewOne() {
        // Arrange: last question (5 of 5) of an Easy game, 2 points so far, signed in as "brett"
        GameState state = new GameState(5, 2, 1, Difficulty.EASY, pikachu, true);
        session.setAttribute("gameInfo", state);

        User brett = new User("brett", "hash", "USER", 0);
        LeaderBoard existingRow = new LeaderBoard(brett, "brett", 1, Difficulty.MEDIUM);
        when(userRepo.findByUsername("brett")).thenReturn(Optional.of(brett));
        when(leaderBoardRepo.findByUsername("brett")).thenReturn(Optional.of(existingRow));
        Principal signedIn = () -> "brett";

        // Act: answer the last question correctly
        String view = game.doGuess("pikachu", new ExtendedModelMap(), signedIn, session);

        // Assert
        assertThat(view).isEqualTo("redirect:/leaderboard");
        verify(leaderBoardRepo, times(1)).save(any());   // saved exactly once...
        verify(leaderBoardRepo).save(existingRow);       // ...and it was the EXISTING row (an UPDATE)
        assertThat(existingRow.getScore()).as("new score replaces the old one").isEqualTo(3);
        assertThat(existingRow.getDifficulty()).as("difficulty of the new game").isEqualTo(Difficulty.EASY);
        assertThat(existingRow.getUser()).as("still linked to the same user").isSameAs(brett);
        assertThat(session.getAttribute("gameInfo")).as("game is cleared from the session").isNull();
    }
}
