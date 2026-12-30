import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineListener;

/**
 * NEW CLASS: plays the WAV files in "assets/sounds".
 * Sounds are read once and kept in memory. If a file is missing, or the computer
 * has no sound device, it simply stays silent (the game never crashes because of sound).
 * Press M in the game to mute / unmute.
 */
public class SoundManager {
    private static final String[] FOLDERS = {"assets/sounds/", "../assets/sounds/"};
    private static final long MIN_GAP_MS = 70;   // same sound can't repeat faster (15 skeletons!)
    private static final int MAX_PLAYING = 12;   // limit sounds at the same time

    private static final Map<String, byte[]> data = new HashMap<String, byte[]>();
    private static final Map<String, AudioFormat> formats = new HashMap<String, AudioFormat>();
    private static final Map<String, Long> lastPlayed = new HashMap<String, Long>();
    private static final Set<String> missing = new HashSet<String>();

    private static boolean muted;
    private static boolean available = true;
    private static int playing;
    private static Clip music;
    private static String musicName;

    /** Plays a short sound effect once. */
    public static void play(String name) {
        if (muted || !available || playing >= MAX_PLAYING || !load(name)) {
            return;
        }
        long now = System.currentTimeMillis();
        Long last = lastPlayed.get(name);
        if (last != null && now - last < MIN_GAP_MS) {
            return;
        }
        lastPlayed.put(name, now);
        try {
            final Clip clip = AudioSystem.getClip();
            byte[] bytes = data.get(name);
            clip.open(formats.get(name), bytes, 0, bytes.length);
            clip.addLineListener(new LineListener() {
                @Override
                public void update(LineEvent event) {
                    if (event.getType() == LineEvent.Type.STOP) {
                        clip.close();
                        playing--;
                    }
                }
            });
            playing++;
            clip.start();
        } catch (Exception e) {
            available = false; // no sound device: stay silent from now on
        }
    }

    /** Starts background music that repeats forever. */
    public static void loopMusic(String name) {
        stopMusic();
        musicName = name;
        if (muted || !available || !load(name)) {
            return;
        }
        try {
            music = AudioSystem.getClip();
            byte[] bytes = data.get(name);
            music.open(formats.get(name), bytes, 0, bytes.length);
            if (music.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl gain = (FloatControl) music.getControl(FloatControl.Type.MASTER_GAIN);
                gain.setValue(Math.max(gain.getMinimum(), -10f)); // quieter than effects
            }
            music.loop(Clip.LOOP_CONTINUOUSLY);
        } catch (Exception e) {
            music = null;
        }
    }

    public static void stopMusic() {
        if (music != null) {
            music.stop();
            music.close();
            music = null;
        }
    }

    /** M key: mute everything / turn it back on. */
    public static void toggleMute() {
        muted = !muted;
        if (muted) {
            stopMusic();
        } else if (musicName != null) {
            loopMusic(musicName);
        }
    }

    public static boolean isMuted() {
        return muted;
    }

    /** Reads the WAV file into memory the first time it's needed. */
    private static boolean load(String name) {
        if (data.containsKey(name)) {
            return true;
        }
        if (missing.contains(name)) {
            return false;
        }
        try {
            InputStream raw = null;
            for (String folder : FOLDERS) {
                File f = new File(folder + name + ".wav");
                if (f.exists()) {
                    raw = new java.io.FileInputStream(f);
                    break;
                }
            }
            if (raw == null) {
                raw = SoundManager.class.getResourceAsStream("/assets/sounds/" + name + ".wav");
            }
            if (raw == null) {
                missing.add(name);
                return false;
            }
            AudioInputStream audio = AudioSystem.getAudioInputStream(new BufferedInputStream(raw));
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = audio.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
            audio.close();
            data.put(name, out.toByteArray());
            formats.put(name, audio.getFormat());
            return true;
        } catch (Exception e) {
            missing.add(name);
            return false;
        }
    }
}
