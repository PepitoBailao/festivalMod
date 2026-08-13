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
 * Interface graphique de la Platine DJ.
 * Affiche la playlist, permet de choisir une piste et régler le volume global.
 */
@Environment(EnvType.CLIENT)
public class DJDeckScreen extends Screen {
    private final BlockPos deckPos;
    private String[] tracks = new String[0];
    private int selectedIndex=0, scrollOffset=0, currentVolume=80;
    private static final int MAX_VISIBLE=8;

    public DJDeckScreen(BlockPos pos) { super(Text.literal("🎛️ Platine DJ Festival")); this.deckPos=pos; }

    @Override
    protected void init() {
        int w=280,h=220,sx=(width-w)/2,sy=(height-h)/2;
        addDrawableChild(ButtonWidget.builder(Text.literal("◀"),b->send(FestivalNetwork.C2S_PREV_TRACK)).dimensions(sx+10,sy+160,40,20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("⏹"),b->send(FestivalNetwork.C2S_STOP)).dimensions(sx+60,sy+160,40,20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("▶"),b->send(FestivalNetwork.C2S_NEXT_TRACK)).dimensions(sx+110,sy+160,40,20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("▶ JOUER"),b->sendSelect(selectedIndex)).dimensions(sx+160,sy+160,70,20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("✕"),b->close()).dimensions(sx+240,sy+160,30,20).build());
        addDrawableChild(new VolSlider(sx+10,sy+190,w-20,20,currentVolume));
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        renderBackground(ctx,mx,my,delta);
        int w=280,h=220,sx=(width-w)/2,sy=(height-h)/2;
        ctx.fill(sx,sy,sx+w,sy+h,0xCC111122);
        ctx.drawBorder(sx,sy,w,h,0xFF8844FF);
        ctx.drawTextWithShadow(textRenderer,Text.literal("§5§l🎛️  PLATINE DJ"),sx+10,sy+8,0xFFFFFF);
        ctx.fill(sx+5,sy+20,sx+w-5,sy+21,0xFF8844FF);
        int ly=sy+28;
        if(tracks.length==0) {
            ctx.drawTextWithShadow(textRenderer,Text.literal("§7Aucune piste — utilisez le site web pour uploader"),sx+12,ly,0xAAAAAA);
        } else {
            for(int i=scrollOffset;i<Math.min(tracks.length,scrollOffset+MAX_VISIBLE);i++) {
                int ry=ly+(i-scrollOffset)*14;
                if(i==selectedIndex) ctx.fill(sx+8,ry-1,sx+w-8,ry+12,0x558844FF);
                String label=(i==selectedIndex?"§b▶ ":"§7  ")+shorten(tracks[i],32);
                ctx.drawTextWithShadow(textRenderer,Text.literal(label),sx+12,ry,i==selectedIndex?0xFFFFFF:0xAAAAAA);
            }
        }
        ctx.drawTextWithShadow(textRenderer,Text.literal("§eVolume : "+currentVolume+"%"),sx+10,sy+183,0xFFFFFF);
        super.render(ctx,mx,my,delta);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        int w=280,sx=(width-w)/2,sy=(height-w)/2,ly=sy+28;
        for(int i=scrollOffset;i<Math.min(tracks.length,scrollOffset+MAX_VISIBLE);i++) {
            int ry=ly+(i-scrollOffset)*14;
            if(mx>=sx+8&&mx<=sx+w-8&&my>=ry-1&&my<=ry+12){selectedIndex=i;return true;}
        }
        return super.mouseClicked(mx,my,btn);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double h, double v) {
        if(v<0&&scrollOffset<tracks.length-MAX_VISIBLE) scrollOffset++;
        if(v>0&&scrollOffset>0) scrollOffset--;
        return true;
    }

    public void updatePlaylist(String[] t){tracks=t;selectedIndex=0;scrollOffset=0;}
    @Override public boolean shouldPause(){return false;}

    private void send(net.minecraft.util.Identifier id){ClientPlayNetworking.send(id,PacketByteBufs.create());}
    private void sendSelect(int i){var b=PacketByteBufs.create();b.writeInt(i);ClientPlayNetworking.send(FestivalNetwork.C2S_SELECT_TRACK,b);}
    private String shorten(String s,int max){return s.length()>max?s.substring(0,max-3)+"...":s;}

    private class VolSlider extends SliderWidget {
        VolSlider(int x,int y,int w,int h,int init){super(x,y,w,h,Text.literal("Volume : "+init+"%"),init/100.0);}
        @Override protected void updateMessage(){setMessage(Text.literal("§eVolume : "+(int)(value*100)+"%"));}
        @Override protected void applyValue(){
            currentVolume=(int)(value*100);
            var b=PacketByteBufs.create();b.writeInt(currentVolume);ClientPlayNetworking.send(FestivalNetwork.C2S_SET_VOLUME,b);
        }
    }
}
