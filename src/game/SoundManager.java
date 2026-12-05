package game;


import javax.sound.sampled.*;
import java.net.URL;

public class SoundManager {

    private static Clip musicClip;
    private static float musicVolume = 0.5f;
    private static float sfxVolume = 0.1f;

    private static String musicPath;

    // BACKGROUND MUSIC
    public static void playMusic(String path) {
        if(path.equals(musicPath) && musicClip != null) return;
        stopMusic();

        try {
            musicClip = openClip(path);
            musicPath = path;
            setVolume(musicClip, musicVolume);

            musicClip.loop(Clip.LOOP_CONTINUOUSLY);
            musicClip.start();

        } catch (Exception e) {
            System.out.println("Music error: " + e.getMessage());
        }
    }

    public static void stopMusic() {
        if (musicClip != null) {
            musicClip.stop();
            musicClip.close();
            musicClip = null;
            musicPath = null;
        }
    }

    // SOUND EFFECTS
    public static void playSFX(String path) {

        try {
            Clip clip = openClip(path);

            setVolume(clip, sfxVolume);

            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            });

            clip.start();

        } catch (Exception e) {
            System.out.println("SFX error: " + e.getMessage());
        }
    }

    // loads from the classpath like SpriteLoader, e.g. "/assets/audio/fire.wav"
    private static Clip openClip(String path) throws Exception {
        URL url = SoundManager.class.getResource(path);

        if (url == null) {
            throw new IllegalArgumentException("Could not find sound: " + path);
        }

        try (AudioInputStream audio = AudioSystem.getAudioInputStream(url)) {
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            return clip;
        }
    }

    // VOLUME CONTROL
    private static void setVolume(Clip clip, float volume) {

        if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {

            FloatControl control =
                (FloatControl) clip.getControl(
                    FloatControl.Type.MASTER_GAIN
                );

            float min = control.getMinimum();
            float max = control.getMaximum();

            float gain = volume <= 0
                ? min
                : (float) (20 * Math.log10(volume));

            control.setValue(Math.max(min, Math.min(max, gain)));
        }
    }

    public static void setMusicVolume(float volume) {
        musicVolume = Math.max(0, Math.min(1, volume));

        if (musicClip != null) {
            setVolume(musicClip, musicVolume);
        }
    }

    public static void setSFXVolume(float volume) {
        sfxVolume = Math.max(0, Math.min(1, volume));
    }
}
