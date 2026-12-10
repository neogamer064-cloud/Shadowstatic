package com.shadowstatic.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class OverworldBunkerBuilder {
    public static void buildStartBunker(ServerLevel level, BlockPos origin) {
        RandomSource rand = level.getRandom();
        int size = 30, floorHeight = 8;
        for (int levelNum = 3; levelNum >= -3; levelNum--) {
            int baseY = origin.getY() + (levelNum * floorHeight);
            for (int x = 0; x < size; x++) {
                for (int z = 0; z < size; z++) {
                    boolean isWall = (x == 0 || x == size - 1 || z == 0 || z == size - 1);
                    level.setBlock(new BlockPos(origin.getX() + x, baseY, origin.getZ() + z), pickFloorBlock(levelNum, rand), 2);
                    for (int y = 1; y < floorHeight; y++) {
                        BlockPos pos = new BlockPos(origin.getX() + x, baseY + y, origin.getZ() + z);
                        level.setBlock(pos, isWall ? pickWallBlock(levelNum, x, y, z, rand) : Blocks.AIR.defaultBlockState(), 2);
                    }
                    if (levelNum == 3) {
                        BlockPos roof = new BlockPos(origin.getX() + x, baseY + floorHeight, origin.getZ() + z);
                        level.setBlock(roof, (x >= 18 && x <= 23 && z >= 18 && z <= 23) ? Blocks.AIR.defaultBlockState() : ModBlocks.MOLDY_STEEL_PLATING.get().defaultBlockState(), 2);
                    }
                }
            }
            for (int lx = 6; lx <= 24; lx += 6) {
                for (int lz = 6; lz <= 24; lz += 6) {
                    BlockPos lampPos = new BlockPos(origin.getX() + lx, baseY + floorHeight - 1, origin.getZ() + lz);
                    boolean isPowered = levelNum >= 0 || (levelNum == -1 && lx < 15);
                    if (levelNum == 3 && lx >= 18 && lz >= 18) isPowered = false;
                    if (levelNum == 3) {
                        level.setBlock(lampPos, Blocks.REDSTONE_LAMP.defaultBlockState().setValue(RedstoneLampBlock.LIT, isPowered), 3);
                    } else {
                        level.setBlock(lampPos, Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
                        level.setBlock(lampPos.above(), isPowered ? Blocks.REDSTONE_BLOCK.defaultBlockState() : pickFloorBlock(levelNum + 1, rand), 3);
                    }
                }
            }
            if (levelNum > -3) {
                for (int ly = 0; ly < floorHeight; ly++) {
                    level.setBlock(new BlockPos(origin.getX() + 3, baseY - ly, origin.getZ() + 3), Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH), 2);
                }
            }
        }
        int yPlus3 = origin.getY() + 25;
        for (int i = 0; i < 5; i++) level.setBlock(new BlockPos(origin.getX() + 18 + i, yPlus3 + i, origin.getZ() + 20), ModBlocks.RUSTED_CRANE_GIRDER.get().defaultBlockState(), 2);
        level.setBlock(new BlockPos(origin.getX() + 12, yPlus3, origin.getZ() + 12), ModBlocks.BROKEN_SCREEN_BLOCK.get().defaultBlockState(), 2);

        int yPlus2 = origin.getY() + 17;
        level.setBlock(new BlockPos(origin.getX() + 15, yPlus2, origin.getZ() + 15), ModBlocks.ARCHIVE_DESK.get().defaultBlockState().setValue(ArchiveDeskBlock.HAS_JOURNAL, false), 2);
        level.setBlock(new BlockPos(origin.getX() + 14, yPlus2 + 1, origin.getZ() + 1), ModBlocks.BROKEN_SCREEN_BLOCK.get().defaultBlockState(), 2);

        int yPlus1 = origin.getY() + 9;
        level.setBlock(new BlockPos(origin.getX() + 10, yPlus1, origin.getZ() + 14), ModBlocks.ARCHIVE_DESK.get().defaultBlockState().setValue(ArchiveDeskBlock.HAS_JOURNAL, false), 2);
        level.setBlock(new BlockPos(origin.getX() + 20, yPlus1, origin.getZ() + 10), ModBlocks.FALLEN_TV_MAN.get().defaultBlockState(), 2);
        BlockPos chestTop = new BlockPos(origin.getX() + 24, yPlus1, origin.getZ() + 8);
        level.setBlock(chestTop, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST), 2);
        if (level.getBlockEntity(chestTop) instanceof ChestBlockEntity c) c.setItem(13, LoreChipItem.createChip(ModItems.LORE_CHIP.get(), 3));

        int y0 = origin.getY() + 1;
        for (int dx = 13; dx <= 16; dx++) for (int dy = 0; dy <= 3; dy++) level.setBlock(new BlockPos(origin.getX() + dx, y0 + dy, origin.getZ()), Blocks.AIR.defaultBlockState(), 2);
        level.setBlock(new BlockPos(origin.getX() + 11, y0, origin.getZ() + 5), ModBlocks.FALLEN_TV_MAN.get().defaultBlockState(), 2);
        level.setBlock(new BlockPos(origin.getX() + 18, y0, origin.getZ() + 8), ModBlocks.FALLEN_TV_WORKER.get().defaultBlockState(), 2);

        int yM1 = origin.getY() - 7;
        BlockPos c1 = new BlockPos(origin.getX() + 7, yM1, origin.getZ() + 10);
        level.setBlock(c1, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.EAST), 2);
        if (level.getBlockEntity(c1) instanceof ChestBlockEntity c) { c.setItem(11, new ItemStack(ModItems.TACTICAL_FLASHLIGHT.get())); c.setItem(15, LoreChipItem.createChip(ModItems.LORE_CHIP.get(), 1)); }
        level.setBlock(new BlockPos(origin.getX() + 24, yM1, origin.getZ() + 22), ModBlocks.MOSSY_SKELETON.get().defaultBlockState().setValue(MossySkeletonBlock.FACING, Direction.NORTH), 2);
        level.addFreshEntity(new Painting(level, new BlockPos(origin.getX() + 28, yM1 + 3, origin.getZ() + 15), Direction.WEST, ModPaintings.IRBIS_MASCOT.getHolder().orElseThrow()));

        int yM2 = origin.getY() - 15;
        level.setBlock(new BlockPos(origin.getX() + 8, yM2, origin.getZ() + 21), ModBlocks.MOSSY_SKELETON.get().defaultBlockState().setValue(MossySkeletonBlock.FACING, Direction.EAST), 2);
        level.setBlock(new BlockPos(origin.getX() + 22, yM2, origin.getZ() + 7), ModBlocks.BROKEN_SCREEN_BLOCK.get().defaultBlockState(), 2);
        level.setBlock(new BlockPos(origin.getX() + 14, yM2 + 5, origin.getZ() + 15), ModBlocks.NEURAL_TV_WEB.get().defaultBlockState(), 2);
        level.setBlock(new BlockPos(origin.getX() + 15, yM2, origin.getZ() + 15), ModBlocks.ARCHIVE_DESK.get().defaultBlockState().setValue(ArchiveDeskBlock.HAS_JOURNAL, true), 2);
        level.setBlock(new BlockPos(origin.getX() + 17, yM2, origin.getZ() + 15), ModBlocks.CHIP_READER.get().defaultBlockState(), 2);
        BlockPos c2 = new BlockPos(origin.getX() + 15, yM2, origin.getZ() + 18);
        level.setBlock(c2, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH), 2);
        if (level.getBlockEntity(c2) instanceof ChestBlockEntity c) { c.setItem(11, new ItemStack(ModItems.TV_ACCESS_KEY.get())); c.setItem(15, LoreChipItem.createChip(ModItems.LORE_CHIP.get(), 2)); }

        int yM3 = origin.getY() - 23;
        for (int i = 0; i < 6; i++) {
            level.setBlock(new BlockPos(origin.getX() + 7 + i, yM3 + i, origin.getZ() + 20), ModBlocks.RUSTED_CRANE_GIRDER.get().defaultBlockState(), 2);
            level.setBlock(new BlockPos(origin.getX() + 8 + i, yM3, origin.getZ() + 22), Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 2);
        }
        level.setBlock(new BlockPos(origin.getX() + 13, yM3 - 1, origin.getZ() + 13), Blocks.WATER.defaultBlockState(), 2);
        level.setBlock(new BlockPos(origin.getX() + 14, yM3 - 1, origin.getZ() + 13), Blocks.WATER.defaultBlockState(), 2);
        level.setBlock(new BlockPos(origin.getX() + 21, yM3, origin.getZ() + 19), ModBlocks.MOSSY_SKELETON.get().defaultBlockState().setValue(MossySkeletonBlock.FACING, Direction.WEST), 2);
        level.setBlock(new BlockPos(origin.getX() + 15, yM3, origin.getZ() + 15), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 2);
        BlockPos c3 = new BlockPos(origin.getX() + 15, yM3 + 1, origin.getZ() + 15);
        level.setBlock(c3, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH), 2);
        if (level.getBlockEntity(c3) instanceof ChestBlockEntity c) c.setItem(13, new ItemStack(ModItems.TV_REMOTE.get()));
    }

    private static BlockState pickFloorBlock(int l, RandomSource r) {
        if (l >= 0) return r.nextFloat() < 0.25f ? ModBlocks.MOLDY_STEEL_PLATING.get().defaultBlockState() : Blocks.IRON_BLOCK.defaultBlockState();
        if (l == -1) return r.nextFloat() < 0.5f ? Blocks.IRON_BLOCK.defaultBlockState() : Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        float f = r.nextFloat();
        return f < 0.4f ? Blocks.MOSSY_STONE_BRICKS.defaultBlockState() : (f < 0.75f ? Blocks.CRACKED_STONE_BRICKS.defaultBlockState() : Blocks.MOSSY_COBBLESTONE.defaultBlockState());
    }

    private static BlockState pickWallBlock(int l, int x, int y, int z, RandomSource r) {
        if (l <= -2 && y >= 2 && y <= 5 && ((x == 0 && z >= 10 && z <= 14) || (z == 29 && x >= 16 && x <= 20))) {
            return r.nextFloat() < 0.6f ? Blocks.COARSE_DIRT.defaultBlockState() : Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        }
        if (l >= 0) return y % 3 == 0 ? ModBlocks.CRANE_GIRDER.get().defaultBlockState() : Blocks.IRON_BLOCK.defaultBlockState();
        if (l == -1) return r.nextFloat() < 0.35f ? Blocks.MOSSY_STONE_BRICKS.defaultBlockState() : Blocks.IRON_BLOCK.defaultBlockState();
        float f = r.nextFloat();
        return f < 0.35f ? Blocks.CRACKED_STONE_BRICKS.defaultBlockState() : (f < 0.7f ? Blocks.MOSSY_STONE_BRICKS.defaultBlockState() : (f < 0.9f ? Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState() : Blocks.MOSSY_COBBLESTONE.defaultBlockState()));
    }
}
