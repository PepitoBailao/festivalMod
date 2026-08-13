package com.festival.client;

import com.festival.network.FestivalNetwork;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.network.PacketByteBufs;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

/**
 * SpeakerScreen — UI de l'enceinte individuelle.
 * Permet de régler le volume de cette enceinte spécifiquement
 * et voir quelle piste est en cours.
 */
@Environment(EnvType.CLIENT)
public class SpeakerScreen extends Screen {

    private final BlockPos speakerPos;
    private int localVolume = 80;
    private String currentTrack = "Aucune piste";
    private boolean isPlaying = false;

    public SpeakerScreen(BlockPos pos) {
        super(Text.literal("🔊 Enceinte Festival"));
        this.speakerPos = pos;
    }

    @Override
    protected void init() {
        int w = 220, h = 140;
        int sx = (width - w) / 2, sy = (height - h) / 2;

        // Slider volume local
        addDrawableChild(new LocalVolumeSlider(sx + 10, sy + 80, w - 20, 20, localVolume));

        // Bouton Stop pour cette enceinte
        addDrawableChild(ButtonWidget.builder(Text.literal("⏹ Couper"), btn -> {
            var buf = PacketByteBufs.create();
            buf.writeBlockPos(speakerPos);
            ClientPlayNetworking.send(FestivalNetwork.C2S_STOP, buf);
        }).dimensions(sx + 10, sy + 110, 90, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("✕ Fermer"), btn -> close())
                .dimensions(sx + w - 70, sy + 110, 60, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);

        int w = 220, h = 140;
        int sx = (width - w) / 2, sy = (height - h) / 2;

        context.fill(sx, sy, sx + w, sy + h, 0xCC111122);
        context.drawBorder(sx, sy, w, h, 0xFF44AAFF);

        context.drawTextWithShadow(textRenderer,
                Text.literal("§b§l🔊 ENCEINTE FESTIVAL"), sx + 10, sy + 8, 0xFFFFFF);
        context.fill(sx + 5, sy + 20, sx + w - 5, sy + 21, 0xFF44AAFF);

        // Piste en cours
        context.drawTextWithShadow(textRenderer,
                Text.literal("§7En cours :"), sx + 10, sy + 30, 0xAAAAAA);
        context.drawTextWithShadow(textRenderer,
                Text.literal("§f" + currentTrack), sx + 10, sy + 42, 0xFFFFFF);

        // Statut
        String status = isPlaying ? "§a▶ En lecture" : "§7⏹ Arrêtée";
        context.drawTextWithShadow(textRenderer, Text.literal(status), sx + 10, sy + 56, 0xFFFFFF);

        // Position
        context.drawTextWithShadow(textRenderer,
                Text.literal("§8Pos : " + speakerPos.getX() + ", " + speakerPos.getY() + ", " + speakerPos.getZ()
                        + " | Portée : §a15 blocs"),
                sx + 10, sy + 68, 0x888888);

        // Label volume
        context.drawTextWithShadow(textRenderer,
                Text.literal("§eVolume local : " + localVolume + "%"),
                sx + 10, sy + 75, 0xFFFFFF);

        super.render(context, mouseX, mouseY, delta);
    }

    public void setCurrentTrack(String track, boolean playing) {
        this.currentTrack = track;
        this.isPlaying = playing;
    }

    @Override
    public boolean shouldPause() { return false; }

    private class LocalVolumeSlider extends SliderWidget {
        LocalVolumeSlider(int x, int y, int width, int height, int initial) {
            super(x, y, width, height, Text.literal("Volume : " + initial + "%"), initial / 100.0);
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal("§eVolume : " + (int)(value * 100) + "%"));
        }

        @Override
        protected void applyValue() {
            localVolume = (int)(value * 100);
            var buf = PacketByteBufs.create();
            buf.writeBlockPos(speakerPos);
            buf.writeInt(localVolume);
            ClientPlayNetworking.send(FestivalNetwork.C2S_SET_VOLUME, buf);
        }
    }
}
