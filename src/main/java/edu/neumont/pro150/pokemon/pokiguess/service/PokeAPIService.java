package edu.neumont.pro150.pokemon.pokiguess.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import edu.neumont.pro150.pokemon.pokiguess.model.PokemonDoc;
import java.awt.image.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Base64;
import javax.imageio.*;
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

    public PokemonDoc fetch(int dexID) throws IOException, URISyntaxException {
        PokeApiPokemon p = pokeAPI.get()
                .uri("/pokemon/{id}", dexID) // {id} is filled in safely, no String.format needed
                .retrieve() // sends the request; throws if the status is 4xx/5xx
                .body(PokeApiPokemon.class); // JSON → your record

        String silhouette = ConvertToSihlouette(p.sprites().frontDefault());
        return new PokemonDoc(
                p.name(), p.sprites().frontDefault(), silhouette, p.cries().latest(), p.id());
    }

    private String ConvertToSihlouette(String sprite) throws NullPointerException, IOException, URISyntaxException {
        if (sprite == null) {
            throw new NullPointerException("There is no sprite to procces");
        }

        URI temp = new URI(sprite);
        URL colored_img = temp.toURL();
        BufferedImage img = ImageIO.read(colored_img);

        if (img == null) {
            throw new IOException("Could not retrieve image");
        }

        BufferedImage out_put = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_ARGB);

        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int clr = img.getRGB(x, y);
                int alpha = (clr >>> 24) & 0xFF;

                if (alpha == 0) {
                    continue;
                }

                int new_alpha = (alpha << 24) | 0x000000;

                out_put.setRGB(x, y, new_alpha);
            }
        }

        String foo = imgToBase64String(out_put, "png");

        return foo;
    }

    private String imgToBase64String(final RenderedImage img, final String formatName) {
        final ByteArrayOutputStream os = new ByteArrayOutputStream();

        try {
            ImageIO.write(img, formatName, os);
            return Base64.getEncoder().encodeToString(os.toByteArray());
        } catch (final IOException ioe) {
            throw new UncheckedIOException(ioe);
        }
    }
}
