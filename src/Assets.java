import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;

/**
 * NEW CLASS: loads the PNG images from the "assets/images" folder once and keeps them in memory.
 * If an image is missing, image() returns null and the game draws the simple shapes instead,
 * so the game still runs without the assets folder.
 *
 * Sprites are saved at 2x size, so the display size is (image width / 2) x (image height / 2).
 */
public class Assets {
    private static final String[] FOLDERS = {"assets/images/", "../assets/images/"};
    private static final Map<String, BufferedImage> cache = new HashMap<String, BufferedImage>();
    private static final Set<String> missing = new HashSet<String>();

    /** Returns the image called name + ".png", or null if it can't be found. */
    public static BufferedImage image(String name) {
        if (cache.containsKey(name)) {
            return cache.get(name);
        }
        if (missing.contains(name)) {
            return null;
        }
        BufferedImage img = null;
        try {
            for (String folder : FOLDERS) {
                File f = new File(folder + name + ".png");
                if (f.exists()) {
                    img = ImageIO.read(f);
                    break;
                }
            }
            if (img == null) { // also works if assets are packed inside a .jar
                InputStream in = Assets.class.getResourceAsStream("/assets/images/" + name + ".png");
                if (in != null) {
                    img = ImageIO.read(in);
                    in.close();
                }
            }
        } catch (Exception e) {
            img = null;
        }
        if (img == null) {
            missing.add(name);
        } else {
            cache.put(name, img);
        }
        return img;
    }

    /** "blue" for the player, "red" for the bot (matches the file names). */
    public static String teamName(Team team) {
        return team == Team.PLAYER ? "blue" : "red";
    }
}
