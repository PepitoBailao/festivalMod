package com.festival.entity;
import com.festival.FestivalMod;
import com.festival.block.FestivalBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;
public class SpeakerBlockEntity extends BlockEntity {
    public static BlockEntityType<SpeakerBlockEntity> TYPE;
    private String currentTrack = "";
    private int volume = 80;
    private boolean playing = false;
    public static final int RANGE = 15;
    public SpeakerBlockEntity(BlockPos pos, BlockState state) { super(TYPE, pos, state); }
    public static void register() {
        TYPE = Registry.register(Registries.BLOCK_ENTITY_TYPE, Identifier.of(FestivalMod.MOD_ID,"speaker"),
                BlockEntityType.Builder.create(SpeakerBlockEntity::new, FestivalBlocks.SPEAKER).build());
    }
    @Override protected void writeNbt(NbtCompound nbt, net.minecraft.registry.RegistryWrapper.WrapperLookup r) {
        super.writeNbt(nbt,r); nbt.putString("CurrentTrack",currentTrack); nbt.putInt("Volume",volume); nbt.putBoolean("Playing",playing);
    }
    @Override protected void readNbt(NbtCompound nbt, net.minecraft.registry.RegistryWrapper.WrapperLookup r) {
        super.readNbt(nbt,r); currentTrack=nbt.getString("CurrentTrack"); volume=nbt.getInt("Volume"); playing=nbt.getBoolean("Playing");
    }
    @Nullable @Override public Packet<ClientPlayPacketListener> toUpdatePacket() { return BlockEntityUpdateS2CPacket.create(this); }
    @Override public NbtCompound toInitialChunkDataNbt(net.minecraft.registry.RegistryWrapper.WrapperLookup r) { return createNbt(r); }
    public String getCurrentTrack(){return currentTrack;} public int getVolume(){return volume;} public boolean isPlaying(){return playing;}
    public void setCurrentTrack(String t){currentTrack=t;markDirty();}
    public void setVolume(int v){volume=Math.max(0,Math.min(100,v));markDirty();}
    public void setPlaying(boolean p){playing=p;markDirty();}
}
