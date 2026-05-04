package dev.dv4dclient.utility.player;

import dev.dv4dclient.utility.interfaces.IMinecraft;
import lombok.experimental.UtilityClass;
import net.minecraft.block.*;
import net.minecraft.registry.Registries;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;

import java.util.List;

@UtilityClass
public class PlayerUtil implements IMinecraft {
    public Block getBlockOver() {
        if (mc.crosshairTarget != null && mc.crosshairTarget.getType() == HitResult.Type.BLOCK) {
            final BlockHitResult blockHitResult = (BlockHitResult) mc.crosshairTarget;
            final BlockPos blockPos = blockHitResult.getBlockPos();

            assert mc.world != null;
            return mc.world.getBlockState(blockPos).getBlock();
        }
        return null;
    }

    public static boolean isBlockInteractable(final Block block) {
        return interactableBlocks.contains(block);
    }

    // Ty deepseek
    private static final List<Block> interactableBlocks = Registries.BLOCK.stream()
            .filter(block ->
                    block instanceof TrapdoorBlock || block instanceof SweetBerryBushBlock || block instanceof AbstractFurnaceBlock ||
                            block instanceof AbstractSignBlock || block instanceof AnvilBlock || block instanceof BarrelBlock ||
                            block instanceof BeaconBlock || block instanceof BedBlock || block instanceof BellBlock ||
                            block instanceof BrewingStandBlock || block instanceof ButtonBlock || block instanceof CakeBlock ||
                            block instanceof CandleCakeBlock || block instanceof CartographyTableBlock || block instanceof CaveVinesBodyBlock ||
                            block instanceof CaveVinesHeadBlock || block instanceof ChestBlock || block instanceof ChiseledBookshelfBlock ||
                            block instanceof CommandBlock || block instanceof ComparatorBlock || block instanceof ComposterBlock ||
                            block instanceof CraftingTableBlock || block instanceof DaylightDetectorBlock || block instanceof DecoratedPotBlock ||
                            block instanceof DispenserBlock || block instanceof DoorBlock || block instanceof DragonEggBlock ||
                            block instanceof EnchantingTableBlock || block instanceof EnderChestBlock || block instanceof FenceBlock ||
                            block instanceof FenceGateBlock || block instanceof FlowerPotBlock || block instanceof GrindstoneBlock ||
                            block instanceof HopperBlock || block instanceof JigsawBlock || block instanceof JukeboxBlock ||
                            block instanceof LecternBlock || block instanceof LeverBlock || block instanceof LightBlock ||
                            block instanceof LoomBlock || block instanceof NoteBlock || block instanceof PistonExtensionBlock ||
                            block instanceof RedstoneWireBlock || block instanceof RepeaterBlock || block instanceof RespawnAnchorBlock ||
                            block instanceof ShulkerBoxBlock || block instanceof SmithingTableBlock || block instanceof StonecutterBlock ||
                            block instanceof FlowerBlock || block instanceof StructureBlock || block instanceof SlimeBlock ||
                            block instanceof CobwebBlock)
            .toList();
}
