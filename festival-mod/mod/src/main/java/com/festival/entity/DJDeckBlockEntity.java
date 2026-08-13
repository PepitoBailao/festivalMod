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
public class DJDeckBlockEntity extends BlockEntity {
    public static BlockEntityType<DJDeckBlockEntity> TYPE;
    private String[] playlist = new String[0];
    private int currentIndex=0, globalVolume=80;
    private boolean looping=false, shuffled=false;
    public DJDeckBlockEntity(BlockPos pos, BlockState state) { super(TYPE, pos, state); }
    public static void register() {
        TYPE = Registry.register(Registries.BLOCK_ENTITY_TYPE, Identifier.of(FestivalMod.MOD_ID,"dj_deck"),
                BlockEntityType.Builder.create(DJDeckBlockEntity::new, FestivalBlocks.DJ_DECK).build());
    }
    @Override protected void writeNbt(NbtCompound nbt, net.minecraft.registry.RegistryWrapper.WrapperLookup r) {
        super.writeNbt(nbt,r); nbt.putInt("CurrentIndex",currentIndex); nbt.putInt("GlobalVolume",globalVolume);
        nbt.putBoolean("Looping",looping); nbt.putBoolean("Shuffled",shuffled);
        NbtCompound pl=new NbtCompound(); pl.putInt("Size",playlist.length);
        for(int i=0;i<playlist.length;i++) pl.putString("Track_"+i,playlist[i]);
        nbt.put("Playlist",pl);
    }
    @Override protected void readNbt(NbtCompound nbt, net.minecraft.registry.RegistryWrapper.WrapperLookup r) {
        super.readNbt(nbt,r); currentIndex=nbt.getInt("CurrentIndex"); globalVolume=nbt.getInt("GlobalVolume");
        looping=nbt.getBoolean("Looping"); shuffled=nbt.getBoolean("Shuffled");
        if(nbt.contains("Playlist")){NbtCompound pl=nbt.getCompound("Playlist"); int sz=pl.getInt("Size"); playlist=new String[sz]; for(int i=0;i<sz;i++) playlist[i]=pl.getString("Track_"+i);}
    }
    @Nullable @Override public Packet<ClientPlayPacketListener> toUpdatePacket(){return BlockEntityUpdateS2CPacket.create(this);}
    @Override public NbtCompound toInitialChunkDataNbt(net.minecraft.registry.RegistryWrapper.WrapperLookup r){return createNbt(r);}
    public String[] getPlaylist(){return playlist;} public void setPlaylist(String[] p){playlist=p;markDirty();}
    public int getCurrentIndex(){return currentIndex;} public void setCurrentIndex(int i){currentIndex=i;markDirty();}
    public int getGlobalVolume(){return globalVolume;} public void setGlobalVolume(int v){globalVolume=Math.max(0,Math.min(100,v));markDirty();}
    public boolean isLooping(){return looping;} public void setLooping(boolean l){looping=l;markDirty();}
    public boolean isShuffled(){return shuffled;} public void setShuffled(boolean s){shuffled=s;markDirty();}
    public String getCurrentTrackName(){return playlist.length==0?"":playlist[Math.max(0,Math.min(currentIndex,playlist.length-1))];}
}
