package dev.lazurite.transporter.api;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.lazurite.transporter.api.buffer.PatternBuffer;
import dev.lazurite.transporter.api.pattern.Pattern;
import dev.lazurite.transporter.impl.pattern.NetworkHandler;
import dev.lazurite.transporter.impl.pattern.BufferEntry;
import dev.lazurite.transporter.impl.pattern.QuadConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Produces {@link Pattern}s (quad lists) for blocks and block entities.
 *
 * 26.1: the renderer-driven vertex capture this class used pre-1.21.9 is gone (renderers submit
 * nodes instead of writing vertices), so shapes are built from the block's collision
 * {@link VoxelShape} — the canonical collision source — transformed by the given {@link PoseStack}.
 * The unused entity/item disassembly paths were dropped with it.
 *
 * @see PatternBuffer
 * @see Pattern
 * @since 1.0.0
 */
public interface Disassembler {

    static Pattern getBlock(BlockState blockState) {
        return getBlock(blockState, null);
    }

    static Pattern getBlock(BlockState blockState, @Nullable PoseStack transformation) {
        final var shape = blockState.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
        return fromShape(shape, transformation, Pattern.Type.BLOCK, Block.getId(blockState));
    }

    static Pattern getBlockEntity(BlockEntity blockEntity) {
        return getBlockEntity(blockEntity, null);
    }

    static Pattern getBlockEntity(BlockEntity blockEntity, @Nullable PoseStack transformation) {
        final var blockState = blockEntity.getBlockState();
        final var shape = blockEntity.getLevel() != null
                ? blockState.getCollisionShape(blockEntity.getLevel(), blockEntity.getBlockPos())
                : blockState.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);

        return fromShape(shape, transformation, Pattern.Type.BLOCK, Block.getId(blockState));
    }

    private static Pattern fromShape(VoxelShape shape, @Nullable PoseStack transformation, Pattern.Type type, int registryId) {
        final var pose = (transformation == null ? new PoseStack() : transformation).last().pose();
        final var consumer = QuadConsumer.create();

        for (final var box : shape.toAabbs()) {
            addBox(consumer, pose, box);
        }

        final var entry = new BufferEntry(consumer.getQuads(), type, registryId);
        NetworkHandler.sendPattern(entry);
        return entry;
    }

    private static void addBox(QuadConsumer consumer, Matrix4f pose, AABB box) {
        final var x0 = (float) box.minX;
        final var y0 = (float) box.minY;
        final var z0 = (float) box.minZ;
        final var x1 = (float) box.maxX;
        final var y1 = (float) box.maxY;
        final var z1 = (float) box.maxZ;

        // down, up, north, south, west, east
        quad(consumer, pose, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
        quad(consumer, pose, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0);
        quad(consumer, pose, x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0);
        quad(consumer, pose, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
        quad(consumer, pose, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
        quad(consumer, pose, x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1);
    }

    private static void quad(QuadConsumer consumer, Matrix4f pose, float... corners) {
        final var point = new Vector3f();

        for (var i = 0; i < 12; i += 3) {
            pose.transformPosition(corners[i], corners[i + 1], corners[i + 2], point);
            consumer.addVertex(point.x(), point.y(), point.z());
        }
    }
}
