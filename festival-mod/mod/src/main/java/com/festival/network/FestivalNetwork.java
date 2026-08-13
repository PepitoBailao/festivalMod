package com.festival.network;
import com.festival.FestivalMod;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
public class FestivalNetwork {
    public static final Identifier OPEN_SPEAKER_SCREEN = Identifier.of(FestivalMod.MOD_ID,"open_speaker");
    public static final Identifier OPEN_DJ_DECK_SCREEN  = Identifier.of(FestivalMod.MOD_ID,"open_dj_deck");
    public static final Identifier PLAY_AUDIO           = Identifier.of(FestivalMod.MOD_ID,"play_audio");
    public static final Identifier STOP_AUDIO           = Identifier.of(FestivalMod.MOD_ID,"stop_audio");
    public static final Identifier UPDATE_VOLUME        = Identifier.of(FestivalMod.MOD_ID,"update_volume");
    public static final Identifier UPDATE_PLAYLIST      = Identifier.of(FestivalMod.MOD_ID,"update_playlist");
    public static final Identifier C2S_SELECT_TRACK     = Identifier.of(FestivalMod.MOD_ID,"c2s_select_track");
    public static final Identifier C2S_SET_VOLUME       = Identifier.of(FestivalMod.MOD_ID,"c2s_set_volume");
    public static final Identifier C2S_STOP             = Identifier.of(FestivalMod.MOD_ID,"c2s_stop");
    public static final Identifier C2S_NEXT_TRACK       = Identifier.of(FestivalMod.MOD_ID,"c2s_next");
    public static final Identifier C2S_PREV_TRACK       = Identifier.of(FestivalMod.MOD_ID,"c2s_prev");

    public static void registerServerPackets() {
        // C2S : sélectionner une piste
        ServerPlayNetworking.registerGlobalReceiver(C2S_SELECT_TRACK, (server, player, handler, buf, sender) -> {
            int index = buf.readInt();
            server.execute(() -> {
                // TODO: chercher la platine DJ la plus proche et changer la piste
                FestivalMod.LOGGER.info("[FestivalMod] {} sélectionne piste #{}", player.getName().getString(), index);
            });
        });
        // C2S : changer le volume
        ServerPlayNetworking.registerGlobalReceiver(C2S_SET_VOLUME, (server, player, handler, buf, sender) -> {
            int vol = buf.readInt();
            server.execute(() -> sendUpdateVolume(player, vol));
        });
        // C2S : arrêter
        ServerPlayNetworking.registerGlobalReceiver(C2S_STOP, (server, player, handler, buf, sender) -> {
            server.execute(() -> sendStopAudio(player));
        });
        FestivalMod.LOGGER.info("[FestivalMod] Paquets réseau enregistrés.");
    }

    public static void sendOpenSpeakerScreen(ServerPlayerEntity p, BlockPos pos) {
        PacketByteBuf buf = net.minecraft.network.PacketByteBufs.create(); buf.writeBlockPos(pos);
        ServerPlayNetworking.send(p, OPEN_SPEAKER_SCREEN, buf);
    }
    public static void sendOpenDJDeckScreen(ServerPlayerEntity p, BlockPos pos) {
        PacketByteBuf buf = net.minecraft.network.PacketByteBufs.create(); buf.writeBlockPos(pos);
        ServerPlayNetworking.send(p, OPEN_DJ_DECK_SCREEN, buf);
    }
    public static void sendPlayAudio(ServerPlayerEntity p, String track, int vol, int x, int y, int z) {
        PacketByteBuf buf = net.minecraft.network.PacketByteBufs.create();
        buf.writeString(track); buf.writeInt(vol); buf.writeInt(x); buf.writeInt(y); buf.writeInt(z);
        ServerPlayNetworking.send(p, PLAY_AUDIO, buf);
    }
    public static void sendStopAudio(ServerPlayerEntity p) {
        ServerPlayNetworking.send(p, STOP_AUDIO, net.minecraft.network.PacketByteBufs.create());
    }
    public static void sendUpdateVolume(ServerPlayerEntity p, int vol) {
        PacketByteBuf buf = net.minecraft.network.PacketByteBufs.create(); buf.writeInt(vol);
        ServerPlayNetworking.send(p, UPDATE_VOLUME, buf);
    }
    public static void sendUpdatePlaylist(ServerPlayerEntity p, String[] tracks) {
        PacketByteBuf buf = net.minecraft.network.PacketByteBufs.create(); buf.writeInt(tracks.length);
        for(String t:tracks) buf.writeString(t);
        ServerPlayNetworking.send(p, UPDATE_PLAYLIST, buf);
    }
}
