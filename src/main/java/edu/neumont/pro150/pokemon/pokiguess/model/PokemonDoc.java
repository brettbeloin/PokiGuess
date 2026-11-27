package edu.neumont.pro150.pokemon.pokiguess.model;

import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.annotation.Id;

/**
 * GamePlay
 * POKIAPI convertion:
     * name = name
     * sprite = sprites.front_default
     * silhouette_sprite = convert sprite to silhouette_sprite
     * cry = cries.latest
 * key: field name = api name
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

    public PokemonDoc(String name, String sprite, String silhouette_sprite, String cry, int pokedex_id){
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
