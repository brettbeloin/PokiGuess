# PokiGuess

---

![UI breakdown](assets/PokiGuess.png)

## What is it
PokiGuess is a Guess Who game where you are given a Pokémon's silhouette or cry and have to guess its name.
You are given three guesses, and each guess is worth a different amount of points:
- **First guess:** 5 points
- **Second guess:** 3 points
- **Third guess:** 1 point

---

## Tech Stack

### Front End
- htmx
- Java Thymeleaf

### Back End
- Java Spring Boot
- Docker for DB hosting
  - mysql for users
  - MongoDB for Pokémon storage

---

## Run
From the root of the project, run:
```bash
docker compose up --build --force-recreate -d
```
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
- [x] Convert Images to silhouettes
- [ ] Set up game scoring system
- [ ] Set up Leaderboard database and page
### Week Four: Hosting
- [ ] Set up hosting on Azure

### Week Five: Final Touches
- [ ] Testing endpoints
- [ ] Final polishing
