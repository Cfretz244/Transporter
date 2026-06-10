package dev.lazurite.transporter.impl.compat.pattern;

import com.mojang.blaze3d.vertex.VertexFormat;
import dev.lazurite.transporter.impl.pattern.QuadConsumer;
import dev.lazurite.transporter.impl.pattern.model.Quad;
import net.caffeinemc.mods.sodium.api.vertex.buffer.VertexBufferWriter;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

public class SodiumQuadConsumer extends QuadConsumer implements VertexBufferWriter {

    SodiumQuadConsumer() {
    }

    // 1.21 / Sodium 0.6.x: VertexFormatDescription was removed; push now takes a vanilla VertexFormat.
    @Override
    public void push(MemoryStack stack, long ptr, int count, VertexFormat format) {
        if (count == 4) {
            for (int i = 0; i < 4; i++) {
                var point = read(ptr);
                this.points.add(point);
            }
            quads.add(new Quad(points));
            points.clear();
        }

    }

    private static Vec3 read(long ptr) {
        float x = MemoryUtil.memGetFloat(ptr);
        float y = MemoryUtil.memGetFloat(ptr + 4);
        float z = MemoryUtil.memGetFloat(ptr + 8);
        return new Vec3(x, y, z);
    }

}
