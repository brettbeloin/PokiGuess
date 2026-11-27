package edu.neumont.pro150.pokemon.pokiguess.model;

import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.annotation.Id;

/**
 * GamePlay
 * <p>
 * Mapping between internal fields and PokéAPI endpoints:
 *
 * <table class="striped">
 * <caption>Field to API Name Mapping</caption>
 * <thead>
 * <tr>
 * <th scope="col">Field Name</th>
 * <th scope="col">API Name</th>
 * </tr>
 * </thead>
 * <tbody>
 * <tr>
 * <th scope="row">{@code name}</th>
 * <td>{@code name}</td>
 * </tr>
 * <tr>
 * <th scope="row">{@code sprite}</th>
 * <td>{@code sprites.front_default}</td>
 * </tr>
 * <tr>
 * <th scope="row">{@code silhouette_sprite}</th>
 * <td>convert sprite</td>
 * </tr>
 * <tr>
 * <th scope="row">{@code cry}</th>
 * <td>{@code cries.latest}</td>
 * </tr>
 * </tbody>
 * </table>
 */
@Document(collection = "Pokemon")
public class PokemonDoc {
    @Id
    String ID;

    String name;

    String sprite;

    String silhouette_sprite;

    String cry;

    int pokedex_id;

    public PokemonDoc(String name, String sprite, String silhouette_sprite, String cry, int pokedex_id) {
        this.name = name;
        this.sprite = sprite;
        this.silhouette_sprite = silhouette_sprite;
        this.cry = cry;
        this.pokedex_id = pokedex_id;
    }

    public String getID() {
        return ID;
    }

    public String getName() {
        return name;
    }

    public String getSprite() {
        return sprite;
    }

    public String getSilhouette_sprite() {
        return silhouette_sprite;
    }

    public String getCry() {
        return cry;
    }

    public int getPokedex_id() {
        return pokedex_id;
    }

    public void setID(String iD) {
        ID = iD;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setSprite(String sprite) {
        this.sprite = sprite;
    }

    public void setSilhouette_sprite(String silhouette_sprite) {
        this.silhouette_sprite = silhouette_sprite;
    }

    public void setCry(String cry) {
        this.cry = cry;
    }

    public void setPokedex_id(int pokedex_id) {
        this.pokedex_id = pokedex_id;
    }
}
