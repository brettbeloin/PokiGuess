# PokiGuess

**Play it live: [pokiguess.xyz](https://pokiguess.xyz)**

---

![UI breakdown](assets/PokiGuess.png)

## What is it
PokiGuess is a "Who's That Pokémon?" guessing game. You're shown a Pokémon's **silhouette** and have to type its name.

### How to play
1. **Sign in, sign up, or play as a guest.**
2. On the select screen, choose:
   - **Difficulty:** how many Pokémon are in a game
     - **Easy:** 5 questions
     - **Medium:** 15 questions
     - **Hard:** 30 questions
   - **Generation (1–9):** which Pokémon can appear
   - **Only this generation?** *Yes* uses only that generation (e.g. Gen 2 = #152–251); *No* uses every Pokémon up to and including it (e.g. Gen 2 = #1–251).
3. A black silhouette appears. Type your guess (capitalization doesn't matter).
4. Each correct answer is worth **1 point**, and every guess moves on to the next Pokémon. No Pokémon repeats within a game.
5. When the last question is answered, the game ends:
   - **Signed in:** your score is saved, and you're taken to the leaderboard.
   - **Guest:** your score isn't saved.

### Leaderboard
- Shows the **top 10** scores, highest first, with rank, player, points and difficulty.
- Filter by **All / Easy / Medium / Hard**.
- Each player has **one** entry, which is updated every time they finish a game.

### Coming soon
- **Cry game mode:** guess the Pokémon from its cry instead of its silhouette. *(The option is on the select screen, but it currently plays the silhouette mode.)*
- **Adaptive scoring:** three guesses per Pokémon, with fewer points for each extra guess:
  - **First guess:** 5 points
  - **Second guess:** 3 points
  - **Third guess:** 1 point

---

## Tech Stack

### Front End
- Java Thymeleaf (server-rendered HTML, no JavaScript)
- Custom CSS based on the "Who's That Pokémon?" color scheme

### Back End
- Java 21, Spring Boot
- Spring Security: form sign-in with sessions, BCrypt password hashing
- **MySQL** (Spring Data JPA): users and the leaderboard
- **MongoDB** (Spring Data MongoDB): Pokémon data and silhouettes
- [PokéAPI](https://pokeapi.co): source of Pokémon names, sprites and cries. On first start, every Pokémon (#1–1025) is downloaded, its sprite is converted to a silhouette, and the result is stored in MongoDB.

### Hosting
- **App:** [Railway](https://railway.app) (built from the `Dockerfile`)
- **MySQL:** Railway MySQL
- **MongoDB:** MongoDB Atlas
- **Domain:** pokiguess.xyz (Namecheap)

### Local development
- Docker Compose runs the app, MySQL and MongoDB.

---

## Prerequisites
| Tool | Needed for | Version |
|---|---|---|
| [Docker](https://docs.docker.com/get-docker/) with Docker Compose v2 | Building and running the app and both databases | Docker 24+ |
| Internet access | The first start downloads Pokémon from [PokéAPI](https://pokeapi.co) | |
| [Java (JDK)](https://adoptium.net) | **Only** for running the automated tests | 21 |

You don't need to install Maven, MySQL or MongoDB. Docker builds and runs everything, and the Maven wrapper (`./mvnw`) downloads Maven for the tests.

## Install
```bash
git clone https://github.com/brettbeloin/PokiGuess.git
cd PokiGuess
```

## Run (one command)
From the root of the project:
```bash
docker compose up --build -d
```
Then open [http://localhost:8080](http://localhost:8080).

This single command builds the app's Docker image, starts **MySQL** and **MongoDB**, waits until both are healthy, and then starts the app.

> **The first start takes a few minutes.** The app downloads all 1,025 Pokémon from PokéAPI and converts each sprite to a silhouette. Generations that aren't loaded yet can't be played until it finishes. Follow the progress with `docker logs -f PokiGuess`. Later starts skip Pokémon that are already stored.

To stop everything: `docker compose down`

## Environment variables
**No setup is needed to run locally.** `compose.yaml` already sets every variable for the local Docker containers, and no `.env` file is required.

The app reads these variables. Any Spring property can also be overridden the same way (for example on Railway).

| Variable | Local value (set in `compose.yaml`) | Purpose |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://mysql:3306/PokeGuess?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Denver` | MySQL connection (users and leaderboard) |
| `SPRING_DATASOURCE_USERNAME` | `user` | MySQL user |
| `SPRING_DATASOURCE_PASSWORD` | `pokiepass` | MySQL password |
| `MONGO_HOST` | `mongo` | MongoDB host. Alternatively, set the full connection string with `SPRING_MONGODB_URI`. |
| `SPRING_MONGODB_URI` | *(not set; built from `MONGO_HOST`)* | Full MongoDB connection string. Used in production for MongoDB Atlas. |
| `SPRING_MONGODB_DATABASE` | *(not set; defaults to `pokiguess`)* | MongoDB database name |
| `SPRING_THYMELEAF_PREFIX` | `classpath:/templates/` | Load page templates from inside the jar |
| `SPRING_THYMELEAF_CACHE` | `true` | Cache templates |
| `SPRING_WEB_RESOURCES_STATIC_LOCATIONS` | `classpath:/static/` | Load CSS from inside the jar |
| `SERVER_FORWARD_HEADERS_STRATEGY` | *(not set locally)* | Set to `framework` in production behind HTTPS (Railway), so redirects stay on `https://` |
| `TZ` | `America/Denver` | Timezone |

The local passwords above are for the throwaway Docker databases only. Production uses its own credentials, set in Railway's variables (not stored in this repo).

## Database setup
Everything is created automatically by the run command:
- **MySQL** (`PokeGuess` database): Docker creates the database and the `user` account (`MYSQL_DATABASE` / `MYSQL_USER` in `compose.yaml`). On startup, Hibernate creates the tables:
  - `app_user`: accounts (BCrypt password hashes)
  - `leader_board`: one score row per user, linked by `user_id`
- **MongoDB** (`pokiguess` database): on startup, `PokemonSeeder` fills the `Pokemon` collection with #1–1025 from PokéAPI, including a Base64 silhouette for each.

Both databases keep their data in Docker volumes between restarts. To **reset** everything (deletes all users, scores and Pokémon; the next start re-downloads the Pokémon):
```bash
docker compose down -v
```

## Tests
### Automated
1. Start the databases with the run command above (`docker compose up --build -d`).
2. Run:
   ```bash
   ./mvnw test
   ```
   On Windows: `mvnw.cmd test`

| Test | Needs the databases? | What it checks |
|---|---|---|
| `PokeAPIServiceTest` | No | Sprite → silhouette conversion (visible pixels black, background transparent) |
| `GameTest` (2 tests) | No | A correct guess scores and advances; finishing a game updates the player's single leaderboard row |
| `PokiGuessApplicationTests` | **Yes** | The whole application starts and connects to MySQL and MongoDB |

To run only the unit tests (no databases needed): `./mvnw test -Dtest=GameTest,PokeAPIServiceTest`

### Manual
The two vertical slices and five manual test cases, with steps and expected results, are in [docs/vertical-slices-and-tests.md](docs/vertical-slices-and-tests.md).

## Known issues (P3) and plan
There are no known P1/P2 bugs. These minor issues remain:

| Issue | Impact | Plan |
|---|---|---|
| Guesses must match the PokéAPI name exactly, apart from capitalization (e.g. `mr-mime`, not "Mr. Mime") | A few names with punctuation are hard to guess | Compare only letters, removing spaces and punctuation from both the guess and the answer |
| A guest's finished game stays in the session | Pressing Back after the last question shows the finished game again | Clear the game state at game over for guests too, not only for signed-in players |
| An edited form value (e.g. `gen=99`) shows the error page | Only reachable by tampering with the form | Validate the generation and return to the select screen with a message |
| Sign-in doesn't trim spaces from the username (sign-up does) | " ash" fails to sign in | Trim the username before sign-in, the same as sign-up |

---

## Requirements

### Week One: Skeleton
- [x] Set up project
  - [x] File structure
  - [x] Add to GitHub
- [x] Set basic UI elements for the five pages:
  - [x] Sign-in page
  - [x] Sign-up page
  - [x] Start page
  - [x] Game page
  - [x] Leaderboard

### Week Two: Users
- [x] Set up authentication for user accounts
- [x] User database setup

### Week Three: Core Development
- [x] Pokémon database setup
- [x] Convert images to silhouettes
- [x] Set up game scoring system
- [x] Set up leaderboard database and page

### Week Four: Hosting
- [x] Set up hosting (Railway + MongoDB Atlas, custom domain). Azure was tried first, but the student subscription's region restrictions blocked it.

### Week Five: Final Touches
- [x] Testing endpoints
- [x] Final polishing

### Future
- [ ] Cry game mode
- [ ] Adaptive scoring (5 / 3 / 1 points for first / second / third guess)
