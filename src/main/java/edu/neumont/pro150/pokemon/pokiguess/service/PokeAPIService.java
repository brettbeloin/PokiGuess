package edu.neumont.pro150.pokemon.pokiguess.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import edu.neumont.pro150.pokemon.pokiguess.model.PokemonDoc;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/**
 * PokeAPIService
 */
@Service
public class PokeAPIService {
    private final RestClient pokeAPI = RestClient.create("https://pokeapi.co/api/v2");

    @JsonIgnoreProperties(ignoreUnknown = true)
    record PokeApiPokemon(int id, String name, Sprites sprites, Cries cries) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Sprites(@JsonProperty("front_default") String frontDefault) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Cries(String latest) {}

    public PokemonDoc fetch(int dexID) {
        PokeApiPokemon p = pokeAPI.get()
                .uri("/pokemon/{id}", dexID) // {id} is filled in safely, no String.format needed
                .retrieve() // sends the request; throws if the status is 4xx/5xx
                .body(PokeApiPokemon.class); // JSON → your record

        String silhouette = null; // your conversion goes here later
        return new PokemonDoc(
                p.name(), p.sprites().frontDefault(), silhouette, p.cries().latest(), p.id());
    }
}
