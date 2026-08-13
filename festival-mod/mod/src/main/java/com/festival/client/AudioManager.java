package com.festival.client;
import com.festival.FestivalMod;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
/**
 * Lit les pistes en streaming HTTP depuis le serveur audio Node.js.
 * Volume adapté selon la distance à l'enceinte (max 15 blocs, falloff linéaire).
 */
@Environment(EnvType.CLIENT)
public class AudioManager {
    private static AudioManager INSTANCE;
    private final ExecutorService executor = Executors.newCachedThreadPool();
    private Clip currentClip;
    private FloatControl volumeControl;
    private int globalVolume = 80;
    private BlockPos currentSpeakerPos;
    public static final double MAX_RANGE = 15.0;

    public static AudioManager getInstance() { if(INSTANCE==null) INSTANCE=new AudioManager(); return INSTANCE; }

    public void playTrack(String trackName, int volume, BlockPos speakerPos, MinecraftClient client) {
        stopAll();
        this.globalVolume = volume;
        this.currentSpeakerPos = speakerPos;
        executor.submit(() -> {
            try {
                String url = FestivalClient.AUDIO_SERVER_URL+"/stream?track="+encodeURL(trackName);
                FestivalMod.LOGGER.info("[AudioManager] Streaming : {}", url);
                HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
                conn.setConnectTimeout(5000); conn.setReadTimeout(60000);
                AudioInputStream raw = AudioSystem.getAudioInputStream(new BufferedInputStream(conn.getInputStream(), 8192));
                AudioFormat base = raw.getFormat();
                AudioFormat pcm = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, base.getSampleRate(), 16,
                        base.getChannels(), base.getChannels()*2, base.getSampleRate(), false);
                AudioInputStream decoded = AudioSystem.getAudioInputStream(pcm, raw);
                synchronized(this) {
                    currentClip = (Clip) AudioSystem.getLine(new DataLine.Info(Clip.class, pcm));
                    currentClip.open(decoded);
                    if(currentClip.isControlSupported(FloatControl.Type.MASTER_GAIN))
                        volumeControl = (FloatControl) currentClip.getControl(FloatControl.Type.MASTER_GAIN);
                    applyDistanceVolume(client);
                    currentClip.start();
                }
            } catch(Exception e) { FestivalMod.LOGGER.error("[AudioManager] Erreur : {}", e.getMessage()); }
        });
    }

    public void applyDistanceVolume(MinecraftClient client) {
        if(volumeControl==null||currentSpeakerPos==null||client.player==null) return;
        double dist = client.player.getPos().distanceTo(Vec3d.ofCenter(currentSpeakerPos));
        double factor = dist>MAX_RANGE ? 0.0 : 1.0-(dist/MAX_RANGE);
        double eff = (globalVolume/100.0)*factor;
        float db = eff<=0 ? volumeControl.getMinimum() : (float)(20.0*Math.log10(eff));
        volumeControl.setValue(Math.max(volumeControl.getMinimum(), Math.min(volumeControl.getMaximum(), db)));
    }

    public synchronized void stopAll() {
        if(currentClip!=null&&currentClip.isRunning()){currentClip.stop();currentClip.close();currentClip=null;volumeControl=null;}
    }
    public void setGlobalVolume(int v) { globalVolume=Math.max(0,Math.min(100,v)); }
    public boolean isPlaying() { return currentClip!=null&&currentClip.isRunning(); }
    private String encodeURL(String s) { try{return java.net.URLEncoder.encode(s,"UTF-8");}catch(Exception e){return s;} }
}
