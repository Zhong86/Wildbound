package game;

import java.awt.image.BufferedImage;
import java.io.InputStream;

import javax.imageio.ImageIO;

public class SpriteSheet {

    private final BufferedImage[][] frames; 

    public SpriteSheet(String resourcePath, int directions, int framesPerDir) {
        //  InputStream declared in try so that it can autoclose, without it need to manual in.close();
        try (InputStream in = SpriteSheet.class.getResourceAsStream(resourcePath)) {
            if(in == null) throw new IllegalArgumentException("Sprite not found on classpath: " + resourcePath);

            BufferedImage sheet = ImageIO.read(in);
            int frameW = sheet.getWidth() / framesPerDir;   // e.g. 48 / 3 = 16
            int frameH = sheet.getHeight() / directions;    // e.g. 80 / 4 = 20
            frames = new BufferedImage[directions][framesPerDir];
            for (int i = 0; i < directions; i++) {
                for (int j = 0; j < framesPerDir; j++) {
                    frames[i][j] = sheet.getSubimage(
                        j * frameW, i * frameH, frameW, frameH
                    );
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to load sprite sheet from: " + resourcePath);
        }
    }

    // a sheet where one row holds every direction side by side, e.g. the monster sheet:
    // row 0 smog, row 1 toxic, row 2 trash, each row is down x4, up x4, left x4, right x4
    public SpriteSheet(String resourcePath, int row, int frameW, int frameH, int directions, int framesPerDir) {
        try (InputStream in = SpriteSheet.class.getResourceAsStream(resourcePath)) {
            if(in == null) throw new IllegalArgumentException("Sprite not found on classpath: " + resourcePath);

            BufferedImage sheet = ImageIO.read(in);
            frames = new BufferedImage[directions][framesPerDir];
            for (int i = 0; i < directions; i++) {
                for (int j = 0; j < framesPerDir; j++) {
                    frames[i][j] = sheet.getSubimage(
                        (i * framesPerDir + j) * frameW, row * frameH, frameW, frameH
                    );
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to load sprite sheet from: " + resourcePath);
        }
    }

    public int framesPerDir() {
        return frames[0].length;
    }

    public BufferedImage get(int dir, int frame) {
        return frames[dir][frame];
    }
}
