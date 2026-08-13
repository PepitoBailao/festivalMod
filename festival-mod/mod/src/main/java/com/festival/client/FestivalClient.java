package com.festival.client;
import com.festival.FestivalMod;
import com.festival.network.FestivalNetwork;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
@Environment(EnvType.CLIENT)
public class FestivalClient implements ClientModInitializer {
    public static final String AUDIO_SERVER_URL = "http://localhost:3000";
    @Override
    public void onInitializeClient() {
        FestivalMod.LOGGER.info("[FestivalMod] Client initialisé.");
        ClientPlayNetworking.registerGlobalReceiver(FestivalNetwork.PLAY_AUDIO, (client, handler, buf, sender) -> {
            String track=buf.readString(); int vol=buf.readInt(); int sx=buf.readInt(),sy=buf.readInt(),sz=buf.readInt();
            client.execute(() -> AudioManager.getInstance().playTrack(track, vol, new BlockPos(sx,sy,sz), client));
        });
        ClientPlayNetworking.registerGlobalReceiver(FestivalNetwork.STOP_AUDIO, (client, handler, buf, sender) ->
            client.execute(() -> AudioManager.getInstance().stopAll()));
        ClientPlayNetworking.registerGlobalReceiver(FestivalNetwork.UPDATE_VOLUME, (client, handler, buf, sender) -> {
            int vol=buf.readInt(); client.execute(() -> AudioManager.getInstance().setGlobalVolume(vol));
        });
        ClientPlayNetworking.registerGlobalReceiver(FestivalNetwork.UPDATE_PLAYLIST, (client, handler, buf, sender) -> {
            int n=buf.readInt(); String[] tracks=new String[n]; for(int i=0;i<n;i++) tracks[i]=buf.readString();
            client.execute(() -> { if(client.currentScreen instanceof DJDeckScreen s) s.updatePlaylist(tracks); });
        });
        ClientPlayNetworking.registerGlobalReceiver(FestivalNetwork.OPEN_SPEAKER_SCREEN, (client, handler, buf, sender) -> {
            BlockPos pos=buf.readBlockPos(); client.execute(() -> client.setScreen(new SpeakerScreen(pos)));
        });
        ClientPlayNetworking.registerGlobalReceiver(FestivalNetwork.OPEN_DJ_DECK_SCREEN, (client, handler, buf, sender) -> {
            BlockPos pos=buf.readBlockPos(); client.execute(() -> client.setScreen(new DJDeckScreen(pos)));
        });
    }
}
