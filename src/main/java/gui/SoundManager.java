package gui;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.net.URL;
import java.util.EnumMap;
import java.util.Map;

/**
 * Plays all sounds of the game.
 *
 * Two kinds of sound are handled differently:
 * - Sound effects ({@link Sfx}) are short and may overlap, so they use
 *   {@link AudioClip}, which is loaded fully into memory and plays instantly.
 * - Background music ({@link Music}) is long and only one track plays at a time,
 *   so it uses a single {@link MediaPlayer} that streams and loops the file.
 *
 * A missing or broken sound file never crashes the game: a warning is printed
 * once and that sound is simply skipped.
 */
public final class SoundManager {

    private static final String SFX_FOLDER = "/sounds/sfx/";
    private static final String MUSIC_FOLDER = "/sounds/music/";

    /** Short sound effects. The file name is relative to {@value #SFX_FOLDER}. */
    public enum Sfx {
        /** Any button is pressed. */
        CLICK("click.wav"),
        /** A card is played. */
        CARD_PLAY("card_play.wav"),
        /** A character attacks. */
        ATTACK("attack.wav"),
        /** A hero power is used. */
        HERO_POWER("hero_power.wav"),
        /** A turn begins. */
        TURN_START("turn_start.wav"),
        /** Every second during the last seconds of a turn. */
        TIMER_TICK("timer_tick.wav"),
        /** An action is refused. */
        ERROR("error.wav"),
        /** The game ends with a winner. */
        VICTORY("victory.wav");

        private final String path;

        Sfx(String fileName) {
            this.path = SFX_FOLDER + fileName;
        }

        /** @return classpath path of the sound file */
        public String getPath() {
            return path;
        }
    }

    /** Looping background tracks. The file name is relative to {@value #MUSIC_FOLDER}. */
    public enum Music {
        /** Main menu and the screens before the game. */
        MENU("menu.mp3"),
        /** During the game. */
        BATTLE("battle.mp3");

        private final String path;

        Music(String fileName) {
            this.path = MUSIC_FOLDER + fileName;
        }

        /** @return classpath path of the music file */
        public String getPath() {
            return path;
        }
    }

    /** Loaded clips. A key mapped to null means the file is missing, so we do not retry. */
    private static final Map<Sfx, AudioClip> CLIPS = new EnumMap<>(Sfx.class);

    private static double sfxVolume = 0.8;
    private static double musicVolume = 0.4;
    private static boolean muted;

    private static MediaPlayer musicPlayer;
    private static Music currentMusic;

    private SoundManager() {
        // Utility class, not meant to be instantiated.
    }

    // ------------------------------------------------------------------
    // Sound effects
    // ------------------------------------------------------------------

    /** Loads every sound effect now, so the first play has no delay. */
    public static void preload() {
        for (Sfx sfx : Sfx.values()) {
            getClip(sfx);
        }
    }

    /** Plays a sound effect. Several effects can play at the same time. */
    public static void play(Sfx sfx) {
        if (sfx == null || muted || sfxVolume <= 0) {
            return;
        }
        AudioClip clip = getClip(sfx);
        if (clip != null) {
            clip.play(sfxVolume);
        }
    }

    private static AudioClip getClip(Sfx sfx) {
        if (CLIPS.containsKey(sfx)) {
            return CLIPS.get(sfx);
        }
        AudioClip clip = null;
        URL url = findResource(sfx.getPath());
        if (url != null) {
            try {
                clip = new AudioClip(url.toExternalForm());
            } catch (RuntimeException e) {
                System.err.println("Cannot load sound " + sfx.getPath() + ": " + e.getMessage());
            }
        }
        CLIPS.put(sfx, clip);
        return clip;
    }

    // ------------------------------------------------------------------
    // Background music
    // ------------------------------------------------------------------

    /**
     * Starts looping a music track. If the same track is already playing
     * it keeps going instead of restarting from the beginning.
     */
    public static void playMusic(Music music) {
        if (music == currentMusic && musicPlayer != null) {
            return;
        }
        stopMusic();
        currentMusic = music;

        URL url = findResource(music.getPath());
        if (url == null) {
            return;
        }
        try {
            MediaPlayer player = new MediaPlayer(new Media(url.toExternalForm()));
            player.setCycleCount(MediaPlayer.INDEFINITE);
            player.setVolume(musicVolume);
            player.setMute(muted);
            player.setOnError(() -> System.err.println(
                    "Music error " + music.getPath() + ": " + player.getError()));
            player.play();
            musicPlayer = player;
        } catch (RuntimeException e) {
            System.err.println("Cannot play music " + music.getPath() + ": " + e.getMessage());
        }
    }

    /** Stops the current track and frees its resources. */
    public static void stopMusic() {
        if (musicPlayer != null) {
            musicPlayer.stop();
            musicPlayer.dispose();
            musicPlayer = null;
        }
        currentMusic = null;
    }

    // ------------------------------------------------------------------
    // Settings
    // ------------------------------------------------------------------

    /** @return true if all sound is muted */
    public static boolean isMuted() {
        return muted;
    }

    /** Mutes or unmutes everything. Music keeps running silently so it resumes in place. */
    public static void setMuted(boolean value) {
        muted = value;
        if (muted) {
            for (AudioClip clip : CLIPS.values()) {
                if (clip != null) {
                    clip.stop();
                }
            }
        }
        if (musicPlayer != null) {
            musicPlayer.setMute(muted);
        }
    }

    /** Switches between muted and unmuted (the M key calls this). */
    public static void toggleMute() {
        setMuted(!muted);
    }

    /** @return sound effect volume from 0.0 (silent) to 1.0 (full) */
    public static double getSfxVolume() {
        return sfxVolume;
    }

    /** @param volume from 0.0 (silent) to 1.0 (full) */
    public static void setSfxVolume(double volume) {
        sfxVolume = clamp(volume);
    }

    /** @return music volume from 0.0 (silent) to 1.0 (full) */
    public static double getMusicVolume() {
        return musicVolume;
    }

    /** @param volume from 0.0 (silent) to 1.0 (full) */
    public static void setMusicVolume(double volume) {
        musicVolume = clamp(volume);
        if (musicPlayer != null) {
            musicPlayer.setVolume(musicVolume);
        }
    }

    /** Releases the media player. Call when the application closes. */
    public static void shutdown() {
        stopMusic();
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private static URL findResource(String path) {
        URL url = SoundManager.class.getResource(path);
        if (url == null) {
            System.err.println("Sound file not found: " + path);
        }
        return url;
    }

    private static double clamp(double value) {
        return Math.max(0, Math.min(1, value));
    }
}
