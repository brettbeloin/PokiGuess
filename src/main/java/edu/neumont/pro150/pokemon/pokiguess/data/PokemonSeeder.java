package edu.neumont.pro150.pokemon.pokiguess.data;

import edu.neumont.pro150.pokemon.pokiguess.model.GenerationName;
import edu.neumont.pro150.pokemon.pokiguess.service.PokeAPIService;
import java.io.IOException;
import java.net.URISyntaxException;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

@Component
public class PokemonSeeder implements CommandLineRunner {
    private final PokeAPIService api;
    private final PokemonRepo repo;
    // constructor injection: both ARE beans, so this works

    PokemonSeeder(PokeAPIService api, PokemonRepo repo) {
        this.api = api;
        this.repo = repo;
    }

    @Override
    public void run(String... args) {
        // GenerationName.PALDEA.getLimit()
        for (int id = 1; id <= GenerationName.KANTO.getLimit(); id++) {
            if (repo.existsByPokedexID(id)) continue; // already saved → no API call

            try {
                repo.save(api.fetch(id));
            } catch (RestClientException e) {
                System.err.println("Could not fetch #" + id + ": " + e.getMessage());
            } catch (IOException e) {
                System.err.println("Could not retrieve image: " + e);
            } catch (URISyntaxException e) {
                System.err.println("Bad URI");
            }
        }
    }
}
