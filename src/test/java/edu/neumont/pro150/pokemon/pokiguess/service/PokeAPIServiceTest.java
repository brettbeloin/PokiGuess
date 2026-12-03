package edu.neumont.pro150.pokemon.pokiguess.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.nio.file.Path;
import java.util.Base64;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Automated test 1 (Vertical slice 1: play a round).
 * The silhouette conversion must turn every visible pixel solid black and keep the background transparent.
 * Uses a tiny PNG written to a temp folder (a file:// URL), so no internet is needed.
 */
class PokeAPIServiceTest {

    private static final int TRANSPARENT_WHITE = 0x00FFFFFF; // alpha 0, but the color bits are not 0
    private static final int OPAQUE_RED = 0xFFFF0000;
    private static final int OPAQUE_BLACK = 0xFF000000;

    @Test
    void silhouetteTurnsVisiblePixelsBlackAndKeepsTheBackgroundTransparent(@TempDir Path tempDir) throws Exception {
        // Arrange: a 4x4 "sprite" with a transparent border and a red 2x2 "Pokemon" in the middle
        BufferedImage sprite = new BufferedImage(4, 4, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 4; y++) {
            for (int x = 0; x < 4; x++) {
                boolean middle = x >= 1 && x <= 2 && y >= 1 && y <= 2;
                sprite.setRGB(x, y, middle ? OPAQUE_RED : TRANSPARENT_WHITE);
            }
        }
        Path file = tempDir.resolve("sprite.png");
        ImageIO.write(sprite, "png", file.toFile());

        // Act: run the private conversion method on the file's URL
        String base64 = ReflectionTestUtils.invokeMethod(
                new PokeAPIService(), "ConvertToSihlouette", file.toUri().toString());

        // Assert: decode the Base64 PNG and check the pixels
        BufferedImage silhouette = ImageIO.read(new ByteArrayInputStream(Base64.getDecoder().decode(base64)));
        assertThat(silhouette.getWidth()).isEqualTo(4);
        assertThat(silhouette.getHeight()).isEqualTo(4);
        assertThat(silhouette.getRGB(1, 1)).as("visible pixel becomes solid black").isEqualTo(OPAQUE_BLACK);
        assertThat(silhouette.getRGB(2, 2)).as("visible pixel becomes solid black").isEqualTo(OPAQUE_BLACK);
        assertThat(silhouette.getRGB(0, 0) >>> 24).as("background stays transparent").isZero();
        assertThat(silhouette.getRGB(3, 3) >>> 24).as("background stays transparent").isZero();
    }
}
