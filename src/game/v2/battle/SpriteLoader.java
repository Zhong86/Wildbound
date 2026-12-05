package game.v2.battle;

import java.awt.Image;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

public class SpriteLoader {

    private static final Map<String, Image> CACHE = new HashMap<>();

    public static Image load(String path) {

        if (path == null || path.isEmpty()) {
            return null;
        }

        if (CACHE.containsKey(path)) {
            return CACHE.get(path);
        }

        try (InputStream in = SpriteLoader.class.getResourceAsStream(path)) {
            Image image = in == null ? null : ImageIO.read(in);

            if (image == null) {
                System.err.println("Could not load sprite: " + path);
            }

            CACHE.put(path, image);

            return image;

        } catch (IOException ex) {
            System.err.println("Could not load sprite: " + path);

            CACHE.put(path, null);

            return null;
        }
    }

}
