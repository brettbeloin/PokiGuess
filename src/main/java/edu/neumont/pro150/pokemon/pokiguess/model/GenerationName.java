package edu.neumont.pro150.pokemon.pokiguess.model;

/**
 * GenerationName
 *
 * Holds the National Pokedex boundaries for each generation picked in the
 * form on the /game/select endpoint. These values line up with the
 * {@code limit} and {@code offset} query params of the PokeAPI
 * ({@code https://pokeapi.co/api/v2/pokemon?limit=X&offset=Y}).
 * <p>
 * Each generation stores two numbers:
 * <ul>
 *   <li>{@code offset} - how many Pokemon come before this generation
 *   (the previous generation's limit)</li>
 *   <li>{@code limit} - the National Dex number of the last Pokemon in
 *   this generation</li>
 * </ul>
 * To get every Pokemon up to and including a generation, use
 * {@code limit=getLimit()&offset=0}. To get only that generation, use
 * {@code limit=getCount()&offset=getOffset()}.
 * <p>
 * GALAR includes the Hisui Pokemon (899-905) and PALDEA includes the
 * Kitakami / Blueberry Pokemon (1011-1025), so keep them tied together.
 */
public enum GenerationName {
    KANTO(0, 151, 1),
    JOHTO(151, 251, 2),
    HOENN(251, 386, 3),
    SINNOH(386, 493, 4),
    UNOVA(493, 649, 5),
    KALOS(649, 721, 6),
    ALOLA(721, 809, 7),
    GALAR(809, 905, 8),
    PALDEA(905, 1025, 9);

    private final int off_set;
    private final int limit;
    private final int gen_id;

    GenerationName(int offset, int limit, int gen_id) {
        this.off_set = offset;
        this.limit = limit;
        this.gen_id = gen_id;
    }

    /**
     * @return how many Pokemon come before this generation
     */
    public int getOff_set() {
        return off_set;
    }

    /**
     * @return the National Dex number of the last Pokemon in this generation
     */
    public int getLimit() {
        return limit;
    }

    /**
     * @return how many Pokemon are in only this generation
     */
    public int getCount() {
        return limit - off_set;
    }

    public int getGenID() {
        return gen_id;
    }

    public static GenerationName fromId(int id) {
        for (GenerationName g : values()) {
            if (g.gen_id == id) return g;
        }
        throw new IllegalArgumentException("No generation " + id);
    }
}
