package util;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import entities.animals.Animal;
import entities.animals.Wolf;
import entities.animals.Rabbit;
import entities.animals.Deer;
import entities.animals.Tiger;
import entities.animals.Hunter;
import entities.animals.Elephant;
import entities.animals.Fish;

public class SoundManager {
    public enum SoundType {
        UI_CLICK,
        UI_SELECT,
        WOLF_HOWL,
        WOLF_BITE,
        WOLF_WHIMPER,
        RABBIT_SCREAMING,
        RABBIT_CHEWING,
        DEER_GALLOP,
        DEER_GRUNT,
        ELEPHANT_TRUMPET,
        ELEPHANT_FOOTSTEP,
        DRINKING_WATER,
        REPRODUCE_POP,
        TIGER_ROAR,
        TIGER_BITE,
        TIGER_HURT,
        HUNTER_GUNSHOT,
        HUNTER_HURT,
        HUNTER_DEATH,
        FISH_SPLASH,
        FISH_BUBBLE
    }

    private static final Map<SoundType, AudioClip> sfxCache = new HashMap<>();
    private static final Map<SoundType, Long> lastPlayTimes = new HashMap<>();
    private static MediaPlayer bgMusicPlayer;
    private static MediaPlayer bgWaterPlayer;
    private static boolean initialized = false;
    private static double lastMusicVolume = -1.0;
    private static double lastWaterVolume = -1.0;
    private static long lastVolumeUpdateTime = 0;
    private static boolean bgmPlaying = false;

    public static void init() {
        if (initialized) return;
        initialized = true;
        try {
            // Preload SFX
            loadSFX(SoundType.UI_CLICK, "/sounds/ui_click.wav");
            loadSFX(SoundType.UI_SELECT, "/sounds/ui_select.wav");
            loadSFX(SoundType.WOLF_HOWL, "/sounds/wolf_howl.mp3");
            loadSFX(SoundType.WOLF_BITE, "/sounds/wolf_bite.mp3");
            loadSFX(SoundType.WOLF_WHIMPER, "/sounds/wolf_whimper.wav");
            loadSFX(SoundType.RABBIT_SCREAMING, "/sounds/rabbit_screaming.m4a");
            loadSFX(SoundType.RABBIT_CHEWING, "/sounds/rabbit_chewing.wav");
            loadSFX(SoundType.DEER_GALLOP, "/sounds/deer_gallop.wav");
            loadSFX(SoundType.DEER_GRUNT, "/sounds/deer_grunt.wav");
            loadSFX(SoundType.ELEPHANT_TRUMPET, "/sounds/elephant_trumpet.m4a");
            loadSFX(SoundType.ELEPHANT_FOOTSTEP, "/sounds/elephant_footstep.wav");
            loadSFX(SoundType.DRINKING_WATER, "/sounds/drinking_water.wav");
            loadSFX(SoundType.REPRODUCE_POP, "/sounds/reproduce_pop.wav");
            loadSFX(SoundType.TIGER_ROAR, "/sounds/tiger_roar.wav");
            loadSFX(SoundType.TIGER_BITE, "/sounds/tiger_bite.wav");
            loadSFX(SoundType.TIGER_HURT, "/sounds/tiger_hurt.wav");
            loadSFX(SoundType.HUNTER_GUNSHOT, "/sounds/gunshot.wav");
            loadSFX(SoundType.HUNTER_HURT, "/sounds/hunter_hurt.wav");
            loadSFX(SoundType.HUNTER_DEATH, "/sounds/hunter_death.wav");
            loadSFX(SoundType.FISH_SPLASH, "/sounds/fish_splash.wav");
            loadSFX(SoundType.FISH_BUBBLE, "/sounds/bubble.wav");

            // Preload BGM (ambient_forest)
            initBGM();

            // Preload secondary BGM (ambient_water, optional)
            initWaterBGM();

            System.out.println("SoundManager initialized successfully.");
        } catch (Exception e) {
            System.err.println("Error initializing SoundManager: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void initBGM() {
        try {
            if (bgMusicPlayer != null) {
                bgMusicPlayer.dispose();
            }
            URL bgmURL = findResource("/sounds/ambient_forest.m4a");
            if (bgmURL != null) {
                Media media = new Media(bgmURL.toString());
                bgMusicPlayer = new MediaPlayer(media);
                bgMusicPlayer.setCycleCount(MediaPlayer.INDEFINITE);
                bgMusicPlayer.setVolume(0.75); // 75% volume
                bgMusicPlayer.setOnError(() -> {
                    System.err.println("BGM MediaPlayer error: " + (bgMusicPlayer.getError() != null ? bgMusicPlayer.getError().getMessage() : "unknown") + ". Recreating...");
                    javafx.application.Platform.runLater(() -> {
                        initBGM();
                        if (bgmPlaying && bgMusicPlayer != null) {
                            try { bgMusicPlayer.play(); } catch(Exception ex) {}
                        }
                    });
                });
            } else {
                System.err.println("Could not find ambient_forest.m4a");
            }
        } catch (Exception e) {
            System.err.println("Error initializing BGM: " + e.getMessage());
        }
    }

    private static void initWaterBGM() {
        try {
            if (bgWaterPlayer != null) {
                bgWaterPlayer.dispose();
            }
            URL waterURL = findResource("/sounds/ambient_water.m4a");
            if (waterURL != null) {
                Media media = new Media(waterURL.toString());
                bgWaterPlayer = new MediaPlayer(media);
                bgWaterPlayer.setCycleCount(MediaPlayer.INDEFINITE);
                bgWaterPlayer.setVolume(0.55); // 55% volume
                bgWaterPlayer.setOnError(() -> {
                    System.err.println("Water BGM MediaPlayer error: " + (bgWaterPlayer.getError() != null ? bgWaterPlayer.getError().getMessage() : "unknown") + ". Recreating...");
                    javafx.application.Platform.runLater(() -> {
                        initWaterBGM();
                        if (bgmPlaying && bgWaterPlayer != null) {
                            try { bgWaterPlayer.play(); } catch(Exception ex) {}
                        }
                    });
                });
            }
        } catch (Exception e) {
            System.err.println("Error initializing water BGM: " + e.getMessage());
        }
    }

    private static void loadSFX(SoundType type, String resourcePath) {
        try {
            URL resource = findResource(resourcePath);
            if (resource == null) {
                System.err.println("Failed to find sound resource: " + resourcePath);
                return;
            }
            AudioClip clip = new AudioClip(resource.toString());
            sfxCache.put(type, clip);
        } catch (Exception e) {
            System.err.println("Error loading sound " + type + " from " + resourcePath + ": " + e.getMessage());
        }
    }

    private static URL findResource(String resourcePath) {
        URL resource = SoundManager.class.getResource(resourcePath);
        if (resource != null) return resource;

        String normalizedPath = resourcePath.startsWith("/") ? resourcePath.substring(1) : resourcePath;
        Path sourcePath = Path.of("src", normalizedPath);
        if (Files.exists(sourcePath)) {
            try {
                return sourcePath.toUri().toURL();
            } catch (MalformedURLException e) {
                System.err.println("Invalid sound file path: " + sourcePath + " (" + e.getMessage() + ")");
            }
        }
        return null;
    }

    public static void playBGM() {
        init();
        bgmPlaying = true;
        if (bgMusicPlayer != null) {
            try {
                bgMusicPlayer.play();
            } catch (Exception e) {
                System.err.println("Error playing BGM: " + e.getMessage());
            }
        }
        if (bgWaterPlayer != null) {
            try {
                bgWaterPlayer.play();
            } catch (Exception e) {
                System.err.println("Error playing water BGM: " + e.getMessage());
            }
        }
    }

    public static void stopBGM() {
        bgmPlaying = false;
        if (bgMusicPlayer != null) {
            try {
                bgMusicPlayer.stop();
            } catch (Exception e) {
                System.err.println("Error stopping BGM: " + e.getMessage());
            }
        }
        if (bgWaterPlayer != null) {
            try {
                bgWaterPlayer.stop();
            } catch (Exception e) {
                System.err.println("Error stopping water BGM: " + e.getMessage());
            }
        }
    }

    public static void updateAmbientVolume(double elapsedTimeSeconds) {
        if (!initialized) return;
        
        long now = System.currentTimeMillis();
        if (now - lastVolumeUpdateTime < 150) { // Limit updates to ~6 times per second to prevent JNI call flood
            return;
        }
        lastVolumeUpdateTime = now;
        
        double timeInCycle = elapsedTimeSeconds % 90.0;
        double nightVolumeFactor = 1.0;
        
        if (timeInCycle < 54.0) {
            nightVolumeFactor = 1.0; // Day time
        } else if (timeInCycle < 60.0) {
            // sunset: fade from 1.0 down to 0.45
            double progress = (timeInCycle - 54.0) / 6.0;
            nightVolumeFactor = 1.0 - progress * 0.55; 
        } else if (timeInCycle < 84.0) {
            nightVolumeFactor = 0.45; // Night time (quieter forest)
        } else {
            // sunrise: fade from 0.45 up to 1.0
            double progress = (timeInCycle - 84.0) / 6.0;
            nightVolumeFactor = 0.45 + progress * 0.55;
        }

        double targetMusicVol = 0.75 * nightVolumeFactor;
        double targetWaterVol = 0.55 * (0.8 + nightVolumeFactor * 0.2);

        // Only call setVolume if the value changed significantly to prevent native audio thread lockups
        if (bgMusicPlayer != null && Math.abs(targetMusicVol - lastMusicVolume) > 0.01) {
            try {
                bgMusicPlayer.setVolume(targetMusicVol);
                lastMusicVolume = targetMusicVol;
            } catch (Exception e) {
                System.err.println("Error updating BGM volume: " + e.getMessage());
            }
        }
        if (bgWaterPlayer != null && Math.abs(targetWaterVol - lastWaterVolume) > 0.01) {
            try {
                bgWaterPlayer.setVolume(targetWaterVol);
                lastWaterVolume = targetWaterVol;
            } catch (Exception e) {
                System.err.println("Error updating water BGM volume: " + e.getMessage());
            }
        }
    }

    public static void playSFX(SoundType type) {
        double defaultVolume = 1.0;
        switch (type) {
            case UI_CLICK:
            case UI_SELECT:
                defaultVolume = 0.30;
                break;
            case REPRODUCE_POP:
                defaultVolume = 0.25;
                break;
            case WOLF_HOWL:
                defaultVolume = 0.22;
                break;
            case WOLF_BITE:
                defaultVolume = 0.20;
                break;
            case WOLF_WHIMPER:
                defaultVolume = 0.25;
                break;
            case RABBIT_SCREAMING:
                defaultVolume = 0.20;
                break;
            case RABBIT_CHEWING:
                defaultVolume = 0.28;
                break;
            case DEER_GRUNT:
                defaultVolume = 0.22;
                break;
            case ELEPHANT_TRUMPET:
                defaultVolume = 0.25;
                break;
            case ELEPHANT_FOOTSTEP:
                defaultVolume = 0.45;
                break;
            case DRINKING_WATER:
                defaultVolume = 0.28;
                break;
            case TIGER_ROAR:
                defaultVolume = 0.30;
                break;
            case TIGER_BITE:
                defaultVolume = 0.35;
                break;
            case TIGER_HURT:
                defaultVolume = 0.28;
                break;
            case HUNTER_GUNSHOT:
                defaultVolume = 0.38;
                break;
            case HUNTER_HURT:
                defaultVolume = 0.25;
                break;
            case HUNTER_DEATH:
                defaultVolume = 0.30;
                break;
            case FISH_SPLASH:
                defaultVolume = 0.25;
                break;
            case FISH_BUBBLE:
                defaultVolume = 0.18;
                break;
            default:
                break;
        }
        playSFX(type, defaultVolume);
    }

    public static void playSFX(SoundType type, double volume) {
        init();
        
        // Cooldown between identical SFX to prevent audio thread channel flooding/exhaustion
        long now = System.currentTimeMillis();
        long minInterval = 80; // minimum 80ms between identical SFX plays
        if (type == SoundType.REPRODUCE_POP) {
            minInterval = 150; // slightly longer for pop
        }
        
        Long lastPlay = lastPlayTimes.get(type);
        if (lastPlay != null && now - lastPlay < minInterval) {
            return;
        }
        lastPlayTimes.put(type, now);

        AudioClip clip = sfxCache.get(type);
        if (clip != null) {
            try {
                clip.play(volume);
            } catch (Exception e) {
                System.err.println("Error playing SFX " + type + " with volume: " + e.getMessage());
            }
        }
    }

    public static void playSFX(SoundType type, Animal animal) {
        if (animal != null && animal != view.FXRenderer.getSelectedAnimal()) {
            return;
        }
        playSFX(type);
    }

    public static void playSFX(SoundType type, Animal animal, double volume) {
        if (animal != null && animal != view.FXRenderer.getSelectedAnimal()) {
            return;
        }
        playSFX(type, volume);
    }

    public static void playAnimalHurt(Animal animal) {
        if (animal == null || animal != view.FXRenderer.getSelectedAnimal()) return;
        if (animal instanceof Wolf) {
            playSFX(SoundType.WOLF_WHIMPER, 0.25);
        } else if (animal instanceof Tiger) {
            playSFX(SoundType.TIGER_HURT, 0.28);
        } else if (animal instanceof Rabbit) {
            playSFX(SoundType.RABBIT_SCREAMING, 0.20);
        } else if (animal instanceof Deer) {
            playSFX(SoundType.DEER_GRUNT, 0.22);
        } else if (animal instanceof Elephant) {
            playSFX(SoundType.ELEPHANT_TRUMPET, 0.25);
        } else if (animal instanceof Hunter) {
            playSFX(SoundType.HUNTER_HURT, 0.25);
        } else if (animal instanceof Fish) {
            playSFX(SoundType.FISH_SPLASH, 0.25);
        }
    }

    public static void playAnimalDeath(Animal animal) {
        if (animal == null || animal != view.FXRenderer.getSelectedAnimal()) return;
        if (animal instanceof Wolf) {
            playSFX(SoundType.WOLF_WHIMPER, 0.30);
        } else if (animal instanceof Tiger) {
            playSFX(SoundType.TIGER_HURT, 0.35);
        } else if (animal instanceof Rabbit) {
            playSFX(SoundType.RABBIT_SCREAMING, 0.22);
        } else if (animal instanceof Deer) {
            playSFX(SoundType.DEER_GRUNT, 0.25);
        } else if (animal instanceof Elephant) {
            playSFX(SoundType.ELEPHANT_TRUMPET, 0.28);
        } else if (animal instanceof Hunter) {
            playSFX(SoundType.HUNTER_DEATH, 0.30);
        } else if (animal instanceof Fish) {
            playSFX(SoundType.FISH_SPLASH, 0.30);
        }
    }
}
