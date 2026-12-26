package com.hakimo.encore.run;

import com.hakimo.encore.ENCORE;
import com.hakimo.encore.run.layout.LayoutGenerator;
import com.hakimo.encore.run.layout.PathLayoutGenerator;
import com.hakimo.encore.run.layout.RunLayout;
import com.hakimo.encore.run.room.BoxRoomBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.Random;

public final class RunDimension {

    public static final ResourceKey<Level> KEY = ResourceKey.create(Registries.DIMENSION, ENCORE.id("run"));

    public static final double ARRIVAL_X = 0.5;
    public static final double ARRIVAL_Y = 65.0;
    public static final double ARRIVAL_Z = 2.5;
    public static final float ARRIVAL_YAW = 180f;

    private static final BlockPos ORIGIN = new BlockPos(0, 64, 0);
    private static final BlockPos RETURN_PORTAL_POS = new BlockPos(0, 65, 0);

    private static final int GRID_SIZE = 5;
    private static final int ROOM_COUNT = 7;
    private static final int ROOM_SIZE = 15;
    private static final int ROOM_HEIGHT = 6;

    private static final boolean USE_DEBUG_SEED = false;
    private static final long DEBUG_SEED = 12345L;

    private static final LayoutGenerator GENERATOR = new PathLayoutGenerator(GRID_SIZE, ROOM_COUNT, ROOM_SIZE, ROOM_HEIGHT);
    private static final RunBuilder RUN_BUILDER = new RunBuilder(new BoxRoomBuilder());

    private RunDimension() {
    }

    public static void prepareArrival(ServerLevel level, Block exitPortal) {
        long seed = USE_DEBUG_SEED ? DEBUG_SEED : new Random().nextLong();
        RunLayout layout = GENERATOR.generate(seed);
        RUN_BUILDER.build(level, ORIGIN, layout);
        level.setBlock(RETURN_PORTAL_POS, exitPortal.defaultBlockState(), Block.UPDATE_ALL);
        ENCORE.LOGGER.info("Run générée avec la seed {} :\n{}", seed, layout.toAscii());
    }
}