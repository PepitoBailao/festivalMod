package com.festival.block;
import com.festival.entity.SpeakerBlockEntity;
import com.festival.network.FestivalNetwork;
import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
public class SpeakerBlock extends BlockWithEntity {
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
    public static final BooleanProperty POWERED = Properties.POWERED;
    public SpeakerBlock(Settings s) {
        super(s);
        setDefaultState(getStateManager().getDefaultState().with(FACING,Direction.NORTH).with(POWERED,false));
    }
    @Override protected void appendProperties(StateManager.Builder<Block,BlockState> b) { b.add(FACING,POWERED); }
    @Override public BlockState getPlacementState(ItemPlacementContext ctx) {
        return getDefaultState().with(FACING,ctx.getHorizontalPlayerFacing().getOpposite());
    }
    @Nullable @Override public BlockEntity createBlockEntity(BlockPos pos, BlockState state) { return new SpeakerBlockEntity(pos,state); }
    @Override public BlockRenderType getRenderType(BlockState s) { return BlockRenderType.MODEL; }
    @Override public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient) {
            FestivalNetwork.sendOpenSpeakerScreen((ServerPlayerEntity)player, pos);
            player.sendMessage(Text.literal("§6[Festival] §fEnceinte | Portée : §a15 blocs"), true);
        }
        return ActionResult.SUCCESS;
    }
    public static void setPlaying(World world, BlockPos pos, boolean playing) {
        BlockState s = world.getBlockState(pos);
        if (s.getBlock() instanceof SpeakerBlock) world.setBlockState(pos, s.with(POWERED,playing));
    }
}
