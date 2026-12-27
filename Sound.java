package local.kids;

import android.app.Activity;
import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemClock;

import java.io.IOException;
import android.util.SparseIntArray;
import android.util.SparseBooleanArray;

public final class Sound {
    private static final int[] GAME_TRACKS = {
        R.raw.music_07, R.raw.music_06, R.raw.music_08, R.raw.music_10, R.raw.music_11,
        R.raw.music_09, R.raw.music_04, R.raw.music_05, R.raw.music_01, R.raw.music_02
    };
    private static final int INSTRUMENT_GAME = 10;
    private static final int[] INSTRUMENTS = {
        R.raw.instrument0, R.raw.instrument1, R.raw.instrument2, R.raw.instrument3,
        R.raw.instrument4, R.raw.instrument5, R.raw.instrument6, R.raw.instrument7,
        R.raw.instrument8, R.raw.instrument9, R.raw.instrument10, R.raw.instrument11,
        R.raw.instrument12, R.raw.instrument13, R.raw.instrument14, R.raw.instrument15,
        R.raw.instrument16, R.raw.instrument17, R.raw.instrument18, R.raw.instrument19,
        R.raw.instrument20, R.raw.instrument21, R.raw.instrument22, R.raw.instrument23
    };
    private static final int[] ANIMALS = {
        R.raw.voice0, R.raw.voice1, R.raw.voice2, R.raw.voice3, R.raw.voice4, R.raw.voice5,
        R.raw.voice6, R.raw.voice7, R.raw.voice8, R.raw.voice9, R.raw.voice10, R.raw.voice11,
        R.raw.voice12, R.raw.voice13, R.raw.voice14, R.raw.voice15, R.raw.voice16, R.raw.voice17,
        R.raw.voice18, R.raw.voice19, R.raw.voice20, R.raw.voice21, R.raw.voice22, R.raw.voice23,
        R.raw.voice24, R.raw.voice25, R.raw.voice26, R.raw.voice27, R.raw.voice28, R.raw.voice29,
        R.raw.voice30, R.raw.voice31, R.raw.voice32, R.raw.voice33, R.raw.voice34, R.raw.voice35
    };
    private static final float[] NOTE_RATES = {
        .72f, .90f, 1.12f, 1.44f, .66f, .79f, 1.01f, 1.28f,
        1.59f, .62f, .84f, .96f, 1.19f, 1.36f, 1.51f, 1.71f
    };
    private static final int RAIL_GAME = 4;
    private static final int[] VISITOR_HORNS = {
        R.raw.horn_freight, R.raw.horn_shunter, R.raw.horn_work, R.raw.horn_express,
        R.raw.horn_pink, R.raw.horn_commuter, R.raw.horn_steam
    };
    private static final int ANIMAL_GAME = 6;

    private static float musicVolume() {
        if (currentGame == RAIL_GAME) return .19f;
        if (currentGame == ANIMAL_GAME) return .30f;
        return .38f;
    }

    private static final int TAP_TAIL_MS = 110;
    private static final int MAX_EFFECT_DELAY_MS = 120;
    private static final int VISITOR_HOLD_MS = 2000;

    private static final Handler worker;
    static {
        HandlerThread thread = new HandlerThread("Spyrophone audio");
        thread.start();
        worker = new Handler(thread.getLooper());
    }

    private static Context context;
    private static AudioManager audio;
    private static AudioManager.OnAudioFocusChangeListener focus;
    private static boolean active;
    private static boolean focused;
    private static boolean ducked;
    private static MediaPlayer music;
    private static boolean prepared;
    private static boolean playing;
    private static int track;
    private static SoundPool effects;
    private static final SparseIntArray samples = new SparseIntArray();
    private static final SparseBooleanArray loaded = new SparseBooleanArray();
    private static int stream;
    private static int playingResource;
    private static int pendingResource;
    private static float pendingGain, pendingRate;
    private static long pendingTime;
    private static int animal;
    private static int currentGame;
    private static boolean quietMusic;
    private static SoundPool visitorEffects;
    private static final int[] visitorSamples = new int[VISITOR_HORNS.length];
    private static final SparseBooleanArray loadedVisitors = new SparseBooleanArray();
    private static int visitorStream;
    private static long visitorUntil;

    private Sound() { }

    public static void resume(Activity activity) {
        activity.setVolumeControlStream(AudioManager.STREAM_MUSIC);
        final Context app = activity.getApplicationContext();
        final int game = activity.getIntent().getIntExtra("game", -1);
        final int nextTrack = game == INSTRUMENT_GAME ? 0
                : game >= 0 && game < GAME_TRACKS.length ? GAME_TRACKS[game] : R.raw.music_03;
        worker.post(new Runnable() {
            public void run() {
                worker.removeCallbacks(abandon);
                context = app;
                active = true;
                if (track != nextTrack) {
                    releaseMusic();
                    track = nextTrack;
                }
                loadEffects();
                if (game != currentGame) {
                    if (currentGame == RAIL_GAME) releaseVisitors();
                    if (currentGame == INSTRUMENT_GAME) for (int id : INSTRUMENTS) unload(id);
                    if (animal != 0) { unload(animal); animal = 0; }
                    currentGame = game;
                }
                if (game == INSTRUMENT_GAME) for (int id : INSTRUMENTS) load(id);
                if (game == RAIL_GAME) loadVisitors();
                requestFocus();
                updateMusic();
            }
        });
    }

    public static void pause() {
        worker.post(new Runnable() {
            public void run() {
                active = false;
                updateMusic();
                releaseVisitors();
                pendingResource = 0;
                if (playingResource != R.raw.tap) stopEffect();
                worker.removeCallbacks(restoreMusic);
                quietMusic = false;
                worker.removeCallbacks(abandon);
                worker.postDelayed(abandon, TAP_TAIL_MS);
            }
        });
    }

    // let a navigation click finish its short tail while the activity changes
    private static final Runnable abandon = new Runnable() {
        public void run() {
            stopEffect();
            abandonFocus();
        }
    };

    private static void requestFocus() {
        if (focus != null) return;
        if (audio == null) audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        if (audio == null) return;
        AudioManager.OnAudioFocusChangeListener listener = new AudioManager.OnAudioFocusChangeListener() {
            public void onAudioFocusChange(final int change) {
                final AudioManager.OnAudioFocusChangeListener source = this;
                worker.post(new Runnable() {
                    public void run() {
                        if (focus == source) applyFocus(change);
                    }
                });
            }
        };
        if (audio.requestAudioFocus(listener, AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            focus = listener;
            focused = true;
        }
    }

    private static void applyFocus(int change) {
        switch (change) {
            case AudioManager.AUDIOFOCUS_GAIN:
                focused = true;
                ducked = false;
                break;
            case AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK:
                ducked = true;
                stopEffect();
                break;
            case AudioManager.AUDIOFOCUS_LOSS:
                abandonFocus();
                stopEffect();
                break;
            default:
                focused = false;
                ducked = false;
                stopEffect();
                break;
        }
        if (change != AudioManager.AUDIOFOCUS_GAIN) stopVisitor();
        updateMusic();
    }

    private static void abandonFocus() {
        AudioManager.OnAudioFocusChangeListener listener = focus;
        focus = null;
        focused = false;
        ducked = false;
        if (listener != null) audio.abandonAudioFocus(listener);
    }

    private static void updateMusic() {
        boolean play = active && focused && track != 0;
        if (music == null) {
            if (play) prepareMusic();
            return;
        }
        if (!prepared) return;
        try {
            if (play) {
                float volume = musicVolume() * (ducked ? .25f : quietMusic ? .42f : 1f);
                music.setVolume(volume, volume);
                if (!playing) {
                    music.start();
                    playing = true;
                }
            } else if (playing) {
                music.pause();
                playing = false;
            }
        } catch (RuntimeException ignored) {
            releaseMusic();
        }
    }

    private static void prepareMusic() {
        try {
            music = new MediaPlayer();
            AssetFileDescriptor asset = context.getResources().openRawResourceFd(track);
            if (asset == null) {
                releaseMusic();
                return;
            }
            try {
                music.setDataSource(asset.getFileDescriptor(), asset.getStartOffset(), asset.getLength());
            } finally {
                asset.close();
            }
            music.setAudioStreamType(AudioManager.STREAM_MUSIC);
            music.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                public void onPrepared(MediaPlayer player) {
                    if (music != player) return;
                    try {
                        player.setLooping(true);
                        prepared = true;
                        updateMusic();
                    } catch (RuntimeException ignored) {
                        releaseMusic();
                    }
                }
            });
            music.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                public boolean onError(MediaPlayer player, int what, int extra) {
                    if (music == player) releaseMusic();
                    return true;
                }
            });
            music.prepareAsync();
        } catch (IOException | RuntimeException ignored) {
            releaseMusic();
        }
    }

    private static void releaseMusic() {
        if (music != null) music.release();
        music = null;
        prepared = false;
        playing = false;
    }

    private static void loadEffects() {
        if (effects != null) return;
        effects = new SoundPool(1, AudioManager.STREAM_MUSIC, 0);
        effects.setOnLoadCompleteListener(new SoundPool.OnLoadCompleteListener() {
            public void onLoadComplete(SoundPool pool, int sampleId, int status) {
                int index = samples.indexOfValue(sampleId);
                if (index < 0) return;
                int resource = samples.keyAt(index);
                if (status != 0) {
                    samples.delete(resource);
                    return;
                }
                loaded.put(sampleId, true);
                if (resource == pendingResource) {
                    play(resource, pendingGain, pendingRate, pendingTime);
                }
            }
        });
        load(R.raw.tap);
        load(R.raw.star);
        load(R.raw.crystal);
        load(R.raw.toot);
        load(R.raw.portal);
    }

    private static int load(int resource) {
        int sample = samples.get(resource);
        if (sample == 0) {
            sample = effects.load(context, resource, 1);
            if (sample != 0) samples.put(resource, sample);
        }
        return sample;
    }

    private static void unload(int resource) {
        int sample = samples.get(resource);
        if (sample == 0) return;
        if (playingResource == resource) stopEffect();
        if (pendingResource == resource) pendingResource = 0;
        samples.delete(resource);
        loaded.delete(sample);
        effects.unload(sample);
    }

    public static void tap() { effect(R.raw.tap, 0.65f, 1f); }

    public static void win() { effect(R.raw.star, 0.62f, 1f); }

    public static void toot() { effect(R.raw.toot, .55f, 1f); }

    private static void loadVisitors() {
        if (visitorEffects != null) return;
        visitorEffects = new SoundPool(1, AudioManager.STREAM_MUSIC, 0);
        visitorEffects.setOnLoadCompleteListener(new SoundPool.OnLoadCompleteListener() {
            public void onLoadComplete(SoundPool pool, int sampleId, int status) {
                if (pool == visitorEffects && status == 0) loadedVisitors.put(sampleId, true);
            }
        });
        for (int i = 0; i < VISITOR_HORNS.length; i++) {
            try {
                visitorSamples[i] = visitorEffects.load(context, VISITOR_HORNS[i], 1);
            } catch (RuntimeException ignored) {
                visitorSamples[i] = 0;
            }
        }
    }

    public static void visitor(final int engine) {
        if (engine < 0 || engine >= VISITOR_HORNS.length) return;
        final long requested = SystemClock.uptimeMillis();
        worker.post(new Runnable() {
            public void run() {
                if (!active || !focused || ducked || currentGame != RAIL_GAME || visitorEffects == null) return;
                long now = SystemClock.uptimeMillis();
                if (now - requested > MAX_EFFECT_DELAY_MS || now < visitorUntil) return;
                int sample = visitorSamples[engine];
                if (sample == 0 || !loadedVisitors.get(sample)) return;
                int started = visitorEffects.play(sample, .47f, .47f, 1, 0, 1f);
                if (started == 0) return;
                visitorStream = started;
                visitorUntil = now + VISITOR_HOLD_MS;
            }
        });
    }

    private static void stopVisitor() {
        if (visitorStream != 0) visitorEffects.stop(visitorStream);
        visitorStream = 0;
        visitorUntil = 0;
    }

    private static void releaseVisitors() {
        if (visitorEffects == null) return;
        stopVisitor();
        visitorEffects.release();
        visitorEffects = null;
        loadedVisitors.clear();
    }

    public static void portal() { effect(R.raw.portal, .55f, 1f); }

    public static void note(int index) {
        if (index >= 0 && index < NOTE_RATES.length) {
            effect(R.raw.crystal, 0.55f, NOTE_RATES[index]);
        }
    }

    public static void instrument(int index) {
        if (index >= 0 && index < INSTRUMENTS.length) effect(INSTRUMENTS[index], .62f, 1f);
    }

    public static void prepareAnimal(final int index) {
        if (index < 0 || index >= ANIMALS.length) return;
        worker.post(new Runnable() {
            public void run() {
                if (!active || currentGame != ANIMAL_GAME || animal == ANIMALS[index]) return;
                if (animal != 0) unload(animal);
                animal = ANIMALS[index];
                load(animal);
            }
        });
    }

    public static void animal(int index) {
        if (index >= 0 && index < ANIMALS.length) effect(ANIMALS[index], .74f, 1f);
    }

    private static void effect(final int resource, final float volume, final float rate) {
        final long requested = SystemClock.uptimeMillis();
        worker.post(new Runnable() {
            public void run() { play(resource, volume, rate, requested); }
        });
    }

    private static final Runnable restoreMusic = new Runnable() {
        public void run() {
            quietMusic = false;
            updateMusic();
        }
    };

    private static void play(int resource, float volume, float rate, long requested) {
        pendingResource = 0;
        if (!active || !focused || ducked) return;
        if (SystemClock.uptimeMillis() - requested > MAX_EFFECT_DELAY_MS) return;
        int sample = load(resource);
        if (sample == 0) return;
        if (!loaded.get(sample)) {
            pendingResource = resource;
            pendingGain = volume;
            pendingRate = rate;
            pendingTime = requested;
            return;
        }
        stopEffect();
        stream = effects.play(sample, volume, volume, 1, 0, rate);
        if (stream == 0) return;
        playingResource = resource;
        if (resource == animal) {
            quietMusic = true;
            updateMusic();
            worker.removeCallbacks(restoreMusic);
            worker.postDelayed(restoreMusic, 1080);
        }
    }

    private static void stopEffect() {
        if (stream != 0) effects.stop(stream);
        stream = 0;
        playingResource = 0;
    }
}
