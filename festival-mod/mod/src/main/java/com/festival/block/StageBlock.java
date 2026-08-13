package com.festival.block;
import com.festival.FestivalMod;
import net.minecraft.block.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
/** Bloc scène : SHIFT+clic droit construit la scène festival complète. */
public class StageBlock extends Block {
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
    public StageBlock(Settings s) { super(s); setDefaultState(getStateManager().getDefaultState().with(FACING,Direction.NORTH)); }
    @Override protected void appendProperties(StateManager.Builder<Block,BlockState> b) { b.add(FACING); }
    @Override public BlockState getPlacementState(ItemPlacementContext ctx) { return getDefaultState().with(FACING,ctx.getHorizontalPlayerFacing().getOpposite()); }
    @Override public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient) {
            if (player.isSneaking()) {
                buildStage(world, pos, state.get(FACING));
                player.sendMessage(Text.literal("§6[Festival] §aScène construite !"), false);
            } else {
                player.sendMessage(Text.literal("§6[Festival] §eSHIFT + clic droit → construire la scène"), true);
            }
        }
        return ActionResult.SUCCESS;
    }
    private void buildStage(World world, BlockPos origin, Direction facing) {
        Direction left = facing.rotateYCounterclockwise();
        Direction right = facing.rotateYClockwise();
        // Plateforme
        for (int w=-3;w<=4;w++) for (int d=0;d<6;d++)
            world.setBlockState(origin.offset(left,w).offset(facing,d).up(), Blocks.OAK_PLANKS.getDefaultState());
        // Piliers arche
        for (int w : new int[]{-3,4}) for (int h=1;h<=5;h++) {
            world.setBlockState(origin.offset(left,w).up(h), Blocks.OAK_LOG.getDefaultState());
            world.setBlockState(origin.offset(left,w).offset(facing,5).up(h), Blocks.OAK_LOG.getDefaultState());
        }
        // Poutre haute
        for (int w=-3;w<=4;w++) world.setBlockState(origin.offset(left,w).up(6), Blocks.OAK_LOG.getDefaultState());
        // Toiture
        for (int w=-3;w<=4;w++) for (int d=0;d<6;d++)
            world.setBlockState(origin.offset(left,w).offset(facing,d).up(6), Blocks.SPRUCE_PLANKS.getDefaultState());
        // Escalier (simplifié avec des dalles)
        for (int s=0;s<2;s++) world.setBlockState(origin.offset(facing,-s-1).up(s+1), Blocks.OAK_SLAB.getDefaultState());
        // Enceintes
        world.setBlockState(origin.offset(left,-4).up(2), FestivalBlocks.SPEAKER.getDefaultState().with(SpeakerBlock.FACING,right));
        world.setBlockState(origin.offset(right,-3).up(2), FestivalBlocks.SPEAKER.getDefaultState().with(SpeakerBlock.FACING,left));
        // Platine DJ
        world.setBlockState(origin.offset(left,0).offset(facing,3).up(2), FestivalBlocks.DJ_DECK.getDefaultState().with(DJDeckBlock.FACING,facing));
        // Spots lumineux
        for (int w : new int[]{-2,2}) world.setBlockState(origin.offset(left,w).up(7).offset(facing,2), Blocks.SHROOMLIGHT.getDefaultState());
        FestivalMod.LOGGER.info("[FestivalMod] Scène construite vers {} en {}", facing, origin);
    }
}
