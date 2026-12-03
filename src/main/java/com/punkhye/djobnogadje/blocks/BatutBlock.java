
package com.punkhye.djobnogadje.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.SlimeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BatutBlock extends SlimeBlock {

    //vruzkite
    public static final BooleanProperty CONNECT_NORTH =
            BooleanProperty.create("connect_north");
    public static final BooleanProperty CONNECT_SOUTH =
            BooleanProperty.create("connect_south");
    public static final BooleanProperty CONNECT_EAST =
            BooleanProperty.create("connect_east");
    public static final BooleanProperty CONNECT_WEST =
            BooleanProperty.create("connect_west");

    private static final VoxelShape SHAPE =
            Shapes.box(0, 0, 0, 1, 6.0 / 16.0, 1);

    private static final Map<UUID, Integer> CHARGE = new HashMap<>();

    private static final int MAX_CHARGE = 160;
    private static final double MIN_BOUNCE = 0.15;
    private static final double MAX_BOUNCE = 2.8;

    public BatutBlock(Properties properties) {
        super(properties);

        registerDefaultState(defaultBlockState()
                .setValue(CONNECT_NORTH, false)
                .setValue(CONNECT_SOUTH, false)
                .setValue(CONNECT_EAST, false)
                .setValue(CONNECT_WEST, false));
    }

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {

        builder.add(
                CONNECT_NORTH,
                CONNECT_SOUTH,
                CONNECT_EAST,
                CONNECT_WEST
        );
    }

    private BlockState updateConnections(
            BlockState state,
            LevelReader level,
            BlockPos pos
    ) {
        return state
                .setValue(CONNECT_NORTH,
                        level.getBlockState(pos.north()).getBlock() == this)
                .setValue(CONNECT_SOUTH,
                        level.getBlockState(pos.south()).getBlock() == this)
                .setValue(CONNECT_EAST,
                        level.getBlockState(pos.east()).getBlock() == this)
                .setValue(CONNECT_WEST,
                        level.getBlockState(pos.west()).getBlock() == this);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return updateConnections(
                defaultBlockState(),
                context.getLevel(),
                context.getClickedPos()
        );
    }

    @Override
    public BlockState updateShape(
            BlockState state,
            LevelReader level,
            ScheduledTickAccess scheduledTickAccess,
            BlockPos pos,
            Direction direction,
            BlockPos neighborPos,
            BlockState neighborState,
            RandomSource random
    ) {
        boolean connected = neighborState.getBlock() == this;

        switch (direction) {
            case NORTH -> state = state.setValue(CONNECT_NORTH, connected);
            case SOUTH -> state = state.setValue(CONNECT_SOUTH, connected);
            case EAST -> state = state.setValue(CONNECT_EAST, connected);
            case WEST -> state = state.setValue(CONNECT_WEST, connected);
            default -> {
            }
        }

        return super.updateShape(
                state,
                level,
                scheduledTickAccess,
                pos,
                direction,
                neighborPos,
                neighborState,
                random
        );
    }

    public static void resetCharge(UUID id) {
        CHARGE.remove(id);
    }

    @Mod.EventBusSubscriber(
            modid = "djobnogadje",
            bus = Mod.EventBusSubscriber.Bus.FORGE
    )

    //charge-a na igracha
    public static class ChargeHandler {

        @SubscribeEvent
        public static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
            Player player = event.player();

            if (player.level().isClientSide() || !player.onGround()) {
                return;
            }

            BlockPos standingOn = player.getOnPos();

            if (!(player.level().getBlockState(standingOn)
                    .getBlock() instanceof BatutBlock)) {
                resetCharge(player.getUUID());
            }
        }
    }

    @Override
    public void updateEntityMovementAfterFallOn(BlockGetter level, Entity entity) {
        if (entity.isSuppressingBounce()) {
            super.updateEntityMovementAfterFallOn(level, entity);
            return;
        }

        Vec3 movement = entity.getDeltaMovement();

        if (movement.y < 0) {
            UUID id = entity.getUUID();

            int charge = Math.min(
                    MAX_CHARGE,
                    CHARGE.getOrDefault(id, 0) + 1
            );

            CHARGE.put(id, charge);

            double power = MIN_BOUNCE
                    + (MAX_BOUNCE - MIN_BOUNCE) * charge / MAX_CHARGE;

            entity.setDeltaMovement(
                    movement.x,
                    power,
                    movement.z
            );
        }
    }


    @Override
    public VoxelShape getShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context
    ) {
        return SHAPE;
    }


    @Override
    public VoxelShape getCollisionShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context
    ) {
        return SHAPE;
    }
}
