package edu.neumont.pro150.pokemon.pokiguess.model;

import java.util.ArrayList;
import java.util.List;

/**
 * GameState
 */
public class GameState {
    private int game_question_number;
    private int game_total_num_of_questions;
    private int game_score;
    private int game_gen_number;
    private List<Integer> game_kown_pokemon = new ArrayList<>();
    private Difficulty game_diff;
    private PokemonDoc game_current_pokemon;
    private boolean game_only_gen;

    public GameState(
            int game_question_number,
            int game_score,
            int game_gen_number,
            Difficulty game_diff,
            PokemonDoc game_current_pokemon,
            boolean game_only_gen) {
        this.game_question_number = game_question_number;
        this.game_score = game_score;
        this.game_gen_number = game_gen_number;
        this.game_diff = game_diff;
        this.game_current_pokemon = game_current_pokemon;
        this.game_only_gen = game_only_gen;
    }

    public int getGame_question_number() {
        return game_question_number;
    }

    public int getGame_total_num_of_questions() {
        return game_total_num_of_questions;
    }

    public int getGame_score() {
        return game_score;
    }

    public int getGame_gen_number() {
        return game_gen_number;
    }

    public List<Integer> getGame_kown_pokemon() {
        return game_kown_pokemon;
    }

    public Difficulty getGame_diff() {
        return game_diff;
    }

    public PokemonDoc getGame_current_pokemon() {
        return game_current_pokemon;
    }

    public boolean getGame_only_gen() {
        return game_only_gen;
    }

    public void setGame_question_number(int game_question_number) {
        this.game_question_number = game_question_number;
    }

    public void setGame_total_num_of_questions(int game_total_num_of_questions) {
        this.game_total_num_of_questions = game_total_num_of_questions;
    }

    public void setGame_score(int game_score) {
        this.game_score = game_score;
    }

    public void setGame_gen_number(int game_gen_number) {
        this.game_gen_number = game_gen_number;
    }

    public void setGame_kown_pokemon(List<Integer> game_kown_pokemon) {
        this.game_kown_pokemon = game_kown_pokemon;
    }

    public void setGame_diff(Difficulty game_diff) {
        this.game_diff = game_diff;
    }

    public void setGame_current_pokemon(PokemonDoc game_current_pokemon) {
        this.game_current_pokemon = game_current_pokemon;
    }

    public void setGame_only_gen(boolean game_only_gen) {
        this.game_only_gen = game_only_gen;
    }
}
