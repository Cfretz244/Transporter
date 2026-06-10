package dev.lazurite.transporter.impl.pattern;

import dev.lazurite.transporter.api.Disassembler;
import dev.lazurite.transporter.api.pattern.Pattern;
import dev.lazurite.transporter.impl.pattern.model.Quad;
import net.minecraft.world.phys.Vec3;

import java.util.LinkedList;
import java.util.List;

/**
 * Another implementation of {@link Pattern} other than {@link BufferEntry}, this class
 * is used by {@link Disassembler} to collect vertex positions and translate them into
 * a list of {@link Quad}s.
 *
 * 26.1: no longer a VertexConsumer — renderer-driven capture is gone (and the Sodium
 * vertex-writer compatibility with it); vertices arrive from collision shapes instead.
 *
 * @see Disassembler
 * @see Quad
 */
public class QuadConsumer implements Pattern {

    protected final List<Quad> quads = new LinkedList<>();
    protected final List<Vec3> points = new LinkedList<>();

    public static QuadConsumer create() {
        return new QuadConsumer();
    }

    public QuadConsumer() {
    }

    public void addVertex(float x, float y, float z) {
        points.add(new Vec3(x, y, z));

        if (points.size() >= 4) {
            quads.add(new Quad(points));
            points.clear();
        }
    }

    @Override
    public List<Quad> getQuads() {
        return this.quads;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof QuadConsumer quadConsumer) {
            return quadConsumer.getQuads().equals(getQuads());
        }
        return false;
    }
}
