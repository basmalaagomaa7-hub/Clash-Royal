import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Saves/loads the player profile and keeps a match history.
 * Files are created next to where you run the game.
 *   profile.txt        line 1 = name, line 2 = trophies
 *   match_history.txt  one line per match
 */
public class FileManager {
    /** ADDED: file names. */
    private static final String PROFILE_FILE = "profile.txt";
    private static final String MATCH_FILE = "match_history.txt";

    public static void saveProfile(Player p) {
        try (PrintWriter out = new PrintWriter(new FileWriter(PROFILE_FILE))) {
            out.println(p.getName());
            out.println(p.getTrophies());
        } catch (IOException e) {
            System.err.println("Could not save profile: " + e.getMessage());
        }
    }

    /** Returns the saved player, or a new "Player" with 0 trophies on the first run. */
    public static Player loadProfile() {
        try (BufferedReader in = new BufferedReader(new FileReader(PROFILE_FILE))) {
            String name = in.readLine();
            String trophyLine = in.readLine();
            if (name == null || name.trim().isEmpty()) {
                name = "Player";
            }
            int trophies = trophyLine == null ? 0 : Integer.parseInt(trophyLine.trim());
            return new Player(name.trim(), trophies);
        } catch (IOException | NumberFormatException e) {
            return new Player("Player", 0);
        }
    }

    public static void saveMatch(String result) {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        try (PrintWriter out = new PrintWriter(new FileWriter(MATCH_FILE, true))) {
            out.println(time + " | " + result);
        } catch (IOException e) {
            System.err.println("Could not save match: " + e.getMessage());
        }
    }
}
