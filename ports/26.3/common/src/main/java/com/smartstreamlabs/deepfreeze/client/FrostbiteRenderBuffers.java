package com.smartstreamlabs.deepfreeze.client;

/** Retains the existing login hook after Minecraft 26.2 replaced MultiBufferSource.
 * The existing entity renderers submit cutout render types through vanilla's
 * frame-wide StagedVertexBuffer. The new renderer owns and batches those buffers;
 * allocating the former private fixed buffers would duplicate that ownership.
 * Geometry, alpha, lighting and render-type selection remain in the renderers.
 */
public final class FrostbiteRenderBuffers {
    public static void install() {
        // Native staged submission now provides the old fixed-buffer behavior.
    }
    private FrostbiteRenderBuffers() {}
}
