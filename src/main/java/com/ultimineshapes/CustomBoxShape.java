package com.ultimineshapes;

import dev.ftb.mods.ftbultimine.shape.BlockMatcher;
import dev.ftb.mods.ftbultimine.shape.Shape;
import dev.ftb.mods.ftbultimine.shape.ShapeContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * One Custom Box slot: a box of player-chosen length x width x height, relative to where you look.
 *
 * Orientation:
 * - Hit a wall (side face): length goes into the wall, away from you. Width runs left-right, height runs up.
 * - Hit a floor or ceiling: length runs in the direction you are facing; the box extends down from a
 *   floor you hit (or up from a ceiling), so the block you hit is the top (or bottom) row.
 *
 * The block you hit is always inside the box, on its front face. The anchor decides where on that face.
 */
public class CustomBoxShape implements Shape {
    /** Shape names are "custom_box_1", "custom_box_2", ...; Ultimine shows them via "ftbultimine.shape.<name>". */
    public static final String NAME_PREFIX = "custom_box_";

    // actualCheck() still applies Ultimine's block whitelist and excluded-blocks tags on top of these.
    private static final BlockMatcher ANY = (original, state) -> true;
    private static final BlockMatcher SAME_TYPE = BlockCategories::sameCategory;

    private final int slot;

    public CustomBoxShape(int slot) {
        this.slot = slot;
    }

    @Override
    public String getName() {
        return NAME_PREFIX + (slot + 1);
    }

    @Override
    public List<BlockPos> getBlocks(ShapeContext context) {
        BoxSettings s = ServerBoxes.get(context.player(), slot);
        Direction face = context.face();
        BlockPos origin = context.pos();

        Direction forward;
        int vStart;
        if (face.getAxis().isHorizontal()) {
            forward = face.getOpposite();
            vStart = switch (s.vAlign()) {
                case BOTTOM -> 0;
                case CENTER -> -(s.height() - 1) / 2;
                case TOP -> -(s.height() - 1);
            };
        } else {
            forward = context.player().getDirection();
            // Looking down at a floor: hit block is the top row. Looking up at a ceiling: the bottom row.
            vStart = face == Direction.UP ? -(s.height() - 1) : 0;
        }

        Direction right = forward.getClockWise();
        int hStart = switch (s.hAlign()) {
            case LEFT -> 0;
            case CENTER -> -(s.width() - 1) / 2;
            case RIGHT -> -(s.width() - 1);
        };

        BlockMatcher matcher = s.matchAll() ? ANY : SAME_TYPE;
        int max = context.maxBlocks();
        List<BlockPos> blocks = new ArrayList<>(Math.min(s.volume(), max));
        blocks.add(origin); // Ultimine expects the block you hit first

        // Nearest layer first, so if max_blocks cuts the list short you still get the front of the box.
        for (int d = 0; d < s.length(); d++) {
            for (int v = vStart; v < vStart + s.height(); v++) {
                for (int h = hStart; h < hStart + s.width(); h++) {
                    if (blocks.size() >= max) {
                        return blocks;
                    }
                    BlockPos pos = origin.relative(forward, d).relative(right, h).above(v);
                    if (!pos.equals(origin) && canMine(context, matcher, pos)) {
                        blocks.add(pos);
                    }
                }
            }
        }
        return blocks;
    }

    private static boolean canMine(ShapeContext context, BlockMatcher matcher, BlockPos pos) {
        BlockState state = context.block(pos);
        if (state.isAir() || state.getBlock() instanceof LiquidBlock) {
            return false;
        }
        if (state.getDestroySpeed(context.player().level(), pos) < 0) {
            return false; // bedrock and other unbreakable blocks
        }
        return matcher.actualCheck(context.original(), state);
    }
}
