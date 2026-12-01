package edu.neumont.pro150.pokemon.pokiguess.model;

/**
 * Difficulty
 *
 * Sets the Difficulty for the game. It will be determined by the form from /game/select
 */
public enum Difficulty {
    EASY(5),
    MEDIUM(15),
    HARD(30);

    private final int num_of_questions;

    Difficulty(int num_of_questions) {
        this.num_of_questions = num_of_questions;
    }

    public int getNum_of_questions() {
        return num_of_questions;
    }
}
