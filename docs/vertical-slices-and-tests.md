# PokiGuess: Vertical Slices and Test Plan

## Vertical Slice 1: Play a "Who's That Pokémon?" round

**User story:** As a player, I want to choose a difficulty and generation, see a Pokémon's silhouette, and type my guess, so that I can test how well I know Pokémon.

**Acceptance criteria**
- From the select screen, a player (guest or signed in) chooses difficulty, game mode, generation and "only this generation", then clicks **Start Game**.
- The game page shows a solid black silhouette of a random Pokémon from the chosen range. The real sprite and the name are never sent to the page while guessing.
- A correct guess (any capitalization) adds 1 point. Every guess moves to the next question.
- No Pokémon appears twice in the same game.
- The game length depends on difficulty: Easy = 5, Medium = 15, Hard = 30 questions.

**Layers it cuts through**

| Layer | What it does | Files |
|---|---|---|
| UI | Select form, silhouette `<img>` (Base64 data URI), guess form | `selectScreen.html`, `game.html`, `static/css/app.css` |
| Controller | Starts the game, shows the current Pokémon, checks guesses | `controllor/Game.java` (`clicked`, `game`, `doGuess`) |
| Game state | Question number, score, used Pokémon, settings (kept in the HTTP session) | `model/GameState.java`, `model/Difficulty.java`, `model/GenerationName.java` |
| Service | Fetches each Pokémon from PokéAPI and converts its sprite to a silhouette | `service/PokeAPIService.java` |
| Data | Pokémon stored in MongoDB (`pokiguess.Pokemon`), filled once at startup | `data/PokemonRepo.java`, `data/PokemonSeeder.java`, `model/PokemonDoc.java` |

**Tested by:** Automated tests 1 and 2, Manual tests 3 and 4.

---

## Vertical Slice 2: Save and show scores on the leaderboard

**User story:** As a signed-in player, I want my score saved when I finish a game and shown on a leaderboard, so that I can compare myself with other players.

**Acceptance criteria**
- When a **signed-in** player finishes the last question, their score and difficulty are saved to MySQL, and they are sent to the leaderboard.
- Each player has **one** leaderboard row. A new game **updates** that row (no duplicates).
- **Guests** can play, but their score is not saved.
- The leaderboard shows the top 10 scores, highest first, with rank, player, points and difficulty.
- The leaderboard can be filtered by difficulty (All / Easy / Medium / Hard) without JavaScript. An empty result shows "No scores yet".

**Layers it cuts through**

| Layer | What it does | Files |
|---|---|---|
| UI | Leaderboard table and GET filter form | `leaderboard.html` |
| Security | Knows who is signed in (`Principal`); guests are `null` | `config/SecurityConfig.java` |
| Controller | Saves the score at game over; shows and filters the leaderboard | `controllor/Game.java` (`doGuess`), `controllor/LeaderBoardController.java` |
| Data | `leader_board` table in MySQL, linked to `app_user` by a unique `user_id` foreign key | `model/LeaderBoard.java`, `model/User.java`, `data/LeaderBoardRepo.java`, `data/UserRepo.java` |

**Tested by:** Automated test 3, Manual tests 1, 2 and 5.

---

## Automated Tests

All three are unit tests. They use fake (mock) repositories and a temporary image file, so they do **not** need Docker, MongoDB, MySQL or the internet.

Run them with:
```
./mvnw test -Dtest=GameTest,PokeAPIServiceTest
```

| # | Test | Slice | What it proves |
|---|---|---|---|
| 1 | `PokeAPIServiceTest.silhouetteTurnsVisiblePixelsBlackAndKeepsTheBackgroundTransparent` | 1 | A test sprite with a red center and a *transparent-white* border becomes solid black in the center, the border stays transparent, and the size is unchanged. |
| 2 | `GameTest.correctGuessAddsAPointAndMovesToTheNextPokemon` | 1 | Guessing `PIKACHU` for Pikachu adds 1 point (case-insensitive), moves to question 2, picks a new Pokémon, and records Pikachu as used. |
| 3 | `GameTest.finishingAGameUpdatesTheExistingLeaderboardRowInsteadOfAddingANewOne` | 2 | On the last question, a signed-in player's **existing** row is saved exactly once with the new score and difficulty, stays linked to the same user, the game is cleared from the session, and the player is sent to the leaderboard. |

---

## Manual Tests

**Setup for all tests:** run `docker compose up --build -d`, wait for "Started PokiGuessApplication" in `docker logs PokiGuess`, then open `http://localhost:8080`. Use a private/incognito window for each test so old sessions don't interfere.

| # | Test | Steps | Expected result | Pass/Fail |
|---|---|---|---|---|
| 1 | **Sign up and sign out** (Slice 2) | 1. Click **Sign up**. 2. Enter a new username (3–30 chars) and a password of at least 8 characters, then submit. 3. Click **Sign out**. 4. Try to sign up again with the same username. | Step 2: you land on the select screen showing "Welcome, *username*" and a **Sign out** button. Step 3: you return to the sign-in page with "You have been signed out." Step 4: "That username is taken" appears. | |
| 2 | **Sign in with a wrong and a correct password** (Slice 2) | 1. On the sign-in page, enter the user from test 1 with a wrong password. 2. Enter the correct password. | Step 1: "Wrong username or password." and you stay on the sign-in page. Step 2: you land on the select screen with "Welcome, *username*". | |
| 3 | **Play a full game as a guest** (Slice 1) | 1. Click **Play as guest**. 2. Choose Easy, sprite, Generation 3, "only this generation" = Yes. Click **Start Game**. 3. Guess each Pokémon (write down each silhouette's shape). 4. Answer all 5 questions. | Step 2: a black silhouette appears on the teal card. Step 3: a new silhouette appears after every guess, and none repeats. Step 4: after question 5 you return to the select screen. No new row appears in `leader_board` (check with `SELECT * FROM leader_board;`). | |
| 4 | **Score is counted and saved, then updated** (Slices 1 and 2) | 1. Sign in. 2. Start an Easy game, Generation 1. 3. Answer some correctly (check names with `db.Pokemon.findOne({pokedexID: N})` if needed) and count them. 4. Finish the game. 5. Play a **Medium** game and finish it with a different score. | Step 4: you are sent to the leaderboard, and your row shows the number you counted and EASY. Step 5: the **same** row now shows the new score and MEDIUM, and the table has only **one** row for you. | |
| 5 | **Leaderboard filter** (Slice 2) | 1. Make sure at least two players have scores, on different difficulties. 2. Open **Leader Board**. 3. Choose each filter (All, Easy, Medium, Hard) and click **Filter**. | Step 2: rows are numbered 1, 2, ... and sorted highest score first. Step 3: each filter shows only that difficulty; a filter with no scores shows "No scores yet"; the URL shows `?filter=...` and the dropdown keeps your choice after the page reloads. | |
