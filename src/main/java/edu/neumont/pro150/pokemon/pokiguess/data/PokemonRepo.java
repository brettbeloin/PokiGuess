package edu.neumont.pro150.pokemon.pokiguess.data;

import edu.neumont.pro150.pokemon.pokiguess.model.PokemonDoc;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PokemonRepo extends MongoRepository<PokemonDoc, String> {
    Optional<PokemonDoc> findByPokedexID(int pokedexId);

    boolean existsByPokedexID(int pokedexId);
}
