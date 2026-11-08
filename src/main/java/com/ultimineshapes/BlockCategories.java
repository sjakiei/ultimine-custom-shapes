package com.ultimineshapes;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.Tags;

import java.util.List;

/**
 * "Same type" matching: two blocks match if they are the same block, or both belong to the same group
 * (e.g. stone, deepslate, andesite and cobblestone are all "stone").
 */
public final class BlockCategories {
    private static final List<List<TagKey<Block>>> GROUPS = List.of(
            List.of(BlockTags.BASE_STONE_OVERWORLD, Tags.Blocks.STONE, Tags.Blocks.COBBLESTONE),
            List.of(BlockTags.BASE_STONE_NETHER, Tags.Blocks.NETHERRACK),
            List.of(Tags.Blocks.END_STONES),
            List.of(BlockTags.DIRT),
            List.of(BlockTags.SAND, Tags.Blocks.SAND, Tags.Blocks.GRAVEL),
            List.of(Tags.Blocks.SANDSTONE),
            List.of(BlockTags.TERRACOTTA),
            List.of(Tags.Blocks.ORES),
            List.of(BlockTags.LOGS, BlockTags.PLANKS),
            List.of(BlockTags.LEAVES));

    private BlockCategories() {
    }

    public static boolean sameCategory(BlockState original, BlockState state) {
        if (original.getBlock() == state.getBlock()) {
            return true;
        }
        for (List<TagKey<Block>> group : GROUPS) {
            if (inGroup(original, group) && inGroup(state, group)) {
                return true;
            }
        }
        return false;
    }

    private static boolean inGroup(BlockState state, List<TagKey<Block>> group) {
        for (TagKey<Block> tag : group) {
            if (state.is(tag)) {
                return true;
            }
        }
        return false;
    }
}
