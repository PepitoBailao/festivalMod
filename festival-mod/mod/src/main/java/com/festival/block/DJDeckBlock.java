package com.festival.block;
import com.festival.entity.DJDeckBlockEntity;
import com.festival.network.FestivalNetwork;
import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
public class DJDeckBlock extends BlockWithEntity {
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
    public DJDeckBlock(Settings s) { super(s); setDefaultState(getStateManager().getDefaultState().with(FACING,Direction.NORTH)); }
    @Override protected void appendProperties(StateManager.Builder<Block,BlockState> b) { b.add(FACING); }
    @Override public BlockState getPlacementState(ItemPlacementContext ctx) { return getDefaultState().with(FACING,ctx.getHorizontalPlayerFacing().getOpposite()); }
    @Nullable @Override public BlockEntity createBlockEntity(BlockPos pos, BlockState state) { return new DJDeckBlockEntity(pos,state); }
    @Override public BlockRenderType getRenderType(BlockState s) { return BlockRenderType.MODEL; }
    @Override public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient) { FestivalNetwork.sendOpenDJDeckScreen((ServerPlayerEntity)player, pos); }
        return ActionResult.SUCCESS;
    }
}
