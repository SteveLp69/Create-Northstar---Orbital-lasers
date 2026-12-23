package stevelp69.create_northstar_orbital_lasers.blocks.custom;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import org.joml.Vector3i;
import org.slf4j.Logger;
import stevelp69.create_northstar_orbital_lasers.block_entities.custom.LaserBlockEntity;
import stevelp69.create_northstar_orbital_lasers.items.ModItems;
import stevelp69.create_northstar_orbital_lasers.util.NorthstarDimensionLinker;
import stevelp69.create_northstar_orbital_lasers.util.math.VecMath;
import stevelp69.create_northstar_orbital_lasers.util.data.Vec2i;
import stevelp69.create_northstar_orbital_lasers.particels.LaserParticle.LaserParticleOptions;

import java.util.ArrayList;
import java.util.List;

public class LaserBlock extends Block implements EntityBlock {
    public static final BooleanProperty has_lense = BooleanProperty.create("has_lense");

    // Static data
    private static final VoxelShape shape = Shapes.or(
            Block.box(0, 4, 0, 16, 16, 16),
            Block.box(1, 2, 1, 15, 4, 15)
    );
    private static final VecMath vecMath = new VecMath();

    private static final Logger LOGGER = LogUtils.getLogger();

    public LaserBlock(Properties properties) {
        super(properties);

        this.registerDefaultState(this.stateDefinition.any().setValue(has_lense, false));
    }

    // Register for block properties
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(has_lense);
    }

    // Misc
    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);

        if (!level.isClientSide()) {
            level.scheduleTick(pos, this, 5);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            if (!level.isClientSide()) {
                if (level.getBlockEntity(pos) instanceof LaserBlockEntity laserBE) {
                    Item lense_item = LenseTypeToItem(laserBE.getLenseType());
                    if (lense_item != null) {
                        Block.popResource(level, pos, new ItemStack(lense_item, 1));
                    }
                }

                level.invalidateCapabilities(pos);
            }

            super.onRemove(state, level, pos, newState, isMoving);
        }
    }

    // item use
    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack itemStack, BlockState state, Level level,
            BlockPos pos, Player player, InteractionHand interactionHand,
            BlockHitResult result
    ) {
        if (level.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }

        Item item = itemStack.getItem();
        boolean success = false;

        if (AddLense(state, item, level, pos, player)) {
            if (!player.isCreative()) {
                itemStack.shrink(1);
            }
            success = true;
        }

        DyeColor color = getDyeColor(item);
        if (color != null) {
            ColorBeam(item, level, pos);
            if (!player.isCreative()) {
                itemStack.shrink(1);
            }
            success = true;
        }

        if (success) {
            return ItemInteractionResult.SUCCESS;
        }

        return super.useItemOn(itemStack, state, level, pos, player, interactionHand, result);
    }
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        if (RemoveLense(state, level, pos, player)) {
            return InteractionResult.SUCCESS;
        }

        return super.useWithoutItem(state, level, pos, player, hitResult);
    }

    // Lense
    private boolean AddLense(BlockState state, Item item, Level level, BlockPos pos, Player player) {
        int lenseType = getLenseType(item);
        if (lenseType < 0) {
            return false;
        }

        if (level.getBlockEntity(pos) instanceof LaserBlockEntity laserBE) {
            Item currentLense = LenseTypeToItem(laserBE.getLenseType());
            if (currentLense != null) {
                ItemStack returnLense = new ItemStack(currentLense, 1);
                if (!player.addItem(returnLense)) {
                    Block.popResource(level, pos, returnLense);
                }
            }

            // Neue Linse setzen
            laserBE.setLenseType(lenseType);
            BlockState newState = state.setValue(has_lense, true);
            level.setBlock(pos, newState, 3);
            return true;
        }
        return false;
    }
    private boolean RemoveLense(BlockState state, Level level, BlockPos pos, Player player) {
        if (level.getBlockEntity(pos) instanceof LaserBlockEntity laserBE) {
            if (laserBE.getLenseType() >= 0) {
                Item currentLense = LenseTypeToItem(laserBE.getLenseType());
                if (currentLense != null) {
                    ItemStack returnLense = new ItemStack(currentLense, 1);
                    if (!player.addItem(returnLense)) {
                        Block.popResource(level, pos, returnLense);
                    }

                    laserBE.setLenseType(-1);
                    BlockState newState = state.setValue(has_lense, false);
                    level.setBlock(pos, newState, 3);
                    return true;
                }
            }
        }
        return false;
    }

    private int getLenseType(Item item) {
        if (item == ModItems.FOCUS_LENSE_ITEM.get()) return 0;
        if (item == ModItems.BASIC_LENSE_ITEM.get()) return 1;
        if (item == ModItems.WIDE_LENSE_ITEM.get()) return 2;
        if (item == ModItems.ORBITAL_LENSE_ITEM.get()) return 3;

        return -1;
    }
    private Item LenseTypeToItem(int lenseType) {
        if (lenseType == 0) return ModItems.FOCUS_LENSE_ITEM.get();
        if (lenseType == 1) return ModItems.BASIC_LENSE_ITEM.get();
        if (lenseType == 2) return ModItems.WIDE_LENSE_ITEM.get();
        if (lenseType == 3) return ModItems.ORBITAL_LENSE_ITEM.get();

        return null;
    }
    private int getLenseRadius(int lenseType, boolean isOrbit) {
        if (lenseType == 0) return 1;
        if (lenseType == 1) return 3;
        if (lenseType == 2) return 4;
        if (lenseType == 3) {
            if (isOrbit) return 3;
            else return 8;
        }

        return 2; // Default
    }

    // Color beam
    private void ColorBeam(Item item, Level level, BlockPos pos) {
        DyeColor color = getDyeColor(item);
        if (color != null) {
            if (level.getBlockEntity(pos) instanceof LaserBlockEntity laserBE) {
                if (color != DyeColor.RED) {
                    int argbColor = color.getTextureDiffuseColor();

                    int red = (argbColor >> 16) & 0xFF;
                    int green = (argbColor >> 8) & 0xFF;
                    int blue = argbColor & 0xFF;

                    laserBE.setR(Math.clamp((float) red / 255, 0.0F, 1.0F));
                    laserBE.setG(Math.clamp((float) green / 255, 0.0F, 1.0F));
                    laserBE.setB(Math.clamp((float) blue / 255, 0.0F, 1.0F));
                } else { // If color is red
                    laserBE.setR(1.0F);
                    laserBE.setG(0.0F);
                    laserBE.setB(0.0F);
                }
            }
        }
    }
    private DyeColor getDyeColor(Item item) {
        if (item == Items.CYAN_DYE) return DyeColor.CYAN;
        if (item == Items.GRAY_DYE) return DyeColor.GRAY;
        if (item == Items.GREEN_DYE) return DyeColor.GREEN;
        if (item == Items.LIGHT_BLUE_DYE) return DyeColor.LIGHT_BLUE;
        if (item == Items.BLUE_DYE) return DyeColor.BLUE;
        if (item == Items.LIGHT_GRAY_DYE) return DyeColor.LIGHT_GRAY;
        if (item == Items.LIME_DYE) return DyeColor.LIME;
        if (item == Items.MAGENTA_DYE) return DyeColor.MAGENTA;
        if (item == Items.ORANGE_DYE) return DyeColor.ORANGE;
        if (item == Items.PINK_DYE) return DyeColor.PINK;
        if (item == Items.PURPLE_DYE) return DyeColor.PURPLE;
        if (item == Items.RED_DYE) return DyeColor.RED;
        if (item == Items.WHITE_DYE) return DyeColor.WHITE;
        if (item == Items.YELLOW_DYE) return DyeColor.YELLOW;
        if (item == Items.BLACK_DYE) return DyeColor.BLACK;
        if (item == Items.BROWN_DYE) return DyeColor.BROWN;

        return null;
    }

    // Tick
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof LaserBlockEntity laserBE) {
            EnergyStorage energy = laserBE.getEnergyStorage();
            int energyCostPerTick = 1000;

            if (level.hasNeighborSignal(pos)) {
                int waiting_ticks = silentBeamLogic(level, pos, level.hasNeighborSignal(pos), laserBE);
                // ^ This is done so it can calculate the request energy consumption
                //   Before it is ever used or checkt
                if (energy.getEnergyStored() >= energyCostPerTick * waiting_ticks) {
                    waiting_ticks = BeamLogic(level, pos, pos.above(), level, level.hasNeighborSignal(pos), laserBE);

                    energy.extractEnergy(energyCostPerTick * waiting_ticks, false);

                    level.scheduleTick(pos, this, waiting_ticks);
                } else {
                    laserBE.setBreakingPos(null);
                    level.scheduleTick(pos, this, 2);
                }
            } else {
                laserBE.setBreakingPos(null);
                level.scheduleTick(pos, this, 2);
            }
        } else {
            level.scheduleTick(pos, this, 2);
        }
    }

    // Beam
    private int BeamLogic(
            ServerLevel level, BlockPos pos, BlockPos containerPos,
            Level containerLevel, boolean isPowered, LaserBlockEntity laserBE
    ) {
        boolean isOrbital = (laserBE.getLenseType() == 3);

        ServerLevel targetLevel = level;
        BlockPos targetPos = pos;

        if (isOrbital) {
            var surfaceKeyOpt = NorthstarDimensionLinker.getSurfaceDimension(level.dimension());
            if (surfaceKeyOpt.isPresent()) {
                ServerLevel surfLevel = level.getServer().getLevel(surfaceKeyOpt.get());
                if (surfLevel != null) {
                    targetLevel = surfLevel;
                    targetPos = new BlockPos(pos.getX(), targetLevel.getMaxBuildHeight() - 1, pos.getZ());
                }
            }
        }

        boolean currentIsOrbit = NorthstarDimensionLinker.isOrbit(targetLevel.dimension());

        if (laserBE.getBreakingPos() != null) {
            List<BlockPos> positions = findSircleBlocks(laserBE.getBreakingPos(), getLenseRadius(laserBE.getLenseType(), currentIsOrbit));
            for (BlockPos break_block : positions) {
                if (break_block != null) {
                    BlockState targetState = targetLevel.getBlockState(break_block);

                    if (!targetState.isAir()) {
                        ItemStack virtualTool = new ItemStack(Items.NETHERITE_PICKAXE);

                        LootParams.Builder lootparams$builder = new LootParams.Builder(targetLevel)
                                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(break_block))
                                .withParameter(LootContextParams.BLOCK_STATE, targetState)
                                .withParameter(LootContextParams.TOOL, virtualTool)
                                .withOptionalParameter(LootContextParams.THIS_ENTITY, null);

                        LootParams lootParams = lootparams$builder.create(LootContextParamSets.BLOCK);

                        ResourceKey<LootTable> lootTableKey = targetState.getBlock().getLootTable();
                        LootTable lootTable = targetLevel.getServer().reloadableRegistries().getLootTable(lootTableKey);

                        List<ItemStack> drops = lootTable.getRandomItems(lootParams);

                        IItemHandler itemHandler = containerLevel.getCapability(Capabilities.ItemHandler.BLOCK, containerPos, null);

                        for (ItemStack drop : drops) {
                            if (itemHandler != null) {
                                ItemStack remainder = insertIntoInventory(itemHandler, drop);

                                if (!remainder.isEmpty()) {
                                    Block.popResource(targetLevel, break_block, remainder);
                                }
                            } else {
                                Block.popResource(targetLevel, break_block, drop);
                            }
                        }

                        boolean success = targetLevel.destroyBlock(break_block, false, null);
                        if (!success && !targetLevel.getBlockState(break_block).isAir()) {
                            targetLevel.setBlockAndUpdate(break_block, Blocks.AIR.defaultBlockState());
                        }
                    }
                }
            }
        }

        float r = 0.0f, g = 0.0f, b = 0.0f;
        if (isPowered) {
            r = laserBE.getR();
            g = laserBE.getG();
            b = laserBE.getB();

            laserBE.setBreakingPos(calcPosition(targetPos, targetLevel, laserBE, currentIsOrbit));
        } else {
            laserBE.setBreakingPos(null);
        }

        float ticks_to_wait = 0.0f;
        if (laserBE.getBreakingPos() != null) {
            List<BlockPos> positions = findSircleBlocks(laserBE.getBreakingPos(), getLenseRadius(laserBE.getLenseType(), currentIsOrbit));

            for (BlockPos position : positions) {
                if (position != null) {
                    BlockState break_state = targetLevel.getBlockState(position);
                    float hardness = break_state.getDestroySpeed(targetLevel, position);

                    if (break_state.canBeReplaced()) {
                        ticks_to_wait += 0.0f;
                    } else if (hardness < 0) {
                        laserBE.setBreakingPos(null);
                        ticks_to_wait = 0.0f;
                        break;
                    } else {
                        ticks_to_wait += hardness / 5;
                    }
                }
            }
        }

        int delay = (ticks_to_wait == 0.0f) ? 5 : Math.max((int) ticks_to_wait, 1);
        int particleCount = Math.max(getLenseRadius(laserBE.getLenseType(), currentIsOrbit), 1);

        if (isPowered) {
            drawBeam(pos, level, r, g, b, delay + 5, particleCount, delay);

            if (isOrbital) {
                BlockPos planetSkyPos = new BlockPos(pos.getX(), targetLevel.getMaxBuildHeight() - 1, pos.getZ());
                drawBeam(planetSkyPos, targetLevel, r, g, b, delay + 5, particleCount, delay);
            }
        }

        return delay;
    }
    private int silentBeamLogic(ServerLevel level, BlockPos pos, boolean isPowered, LaserBlockEntity laserBE) {
        boolean isOrbital = (laserBE.getLenseType() == 3);

        ServerLevel targetLevel = level;
        BlockPos targetPos = pos;

        if (isOrbital) {
            var surfaceKeyOpt = NorthstarDimensionLinker.getSurfaceDimension(level.dimension());
            if (surfaceKeyOpt.isPresent()) {
                ServerLevel surfLevel = level.getServer().getLevel(surfaceKeyOpt.get());
                if (surfLevel != null) {
                    targetLevel = surfLevel;
                    targetPos = new BlockPos(pos.getX(), targetLevel.getMaxBuildHeight() - 1, pos.getZ());
                }
            }
        }

        boolean currentIsOrbit = NorthstarDimensionLinker.isOrbit(targetLevel.dimension());

        BlockPos BreakingPos;
        if (isPowered) {
            BreakingPos = calcPosition(targetPos, targetLevel, laserBE, currentIsOrbit);
        } else {
            BreakingPos = null;
        }

        float ticks_to_wait = 0.0f;
        if (BreakingPos != null) {
            List<BlockPos> positions = findSircleBlocks(BreakingPos, getLenseRadius(laserBE.getLenseType(), currentIsOrbit));

            for (BlockPos position : positions) {
                if (position != null) {
                    BlockState break_state = targetLevel.getBlockState(position);
                    float hardness = break_state.getDestroySpeed(targetLevel, position);

                    if (break_state.canBeReplaced()) {
                        ticks_to_wait += 0.0f;
                    } else if (hardness < 0) {
                        ticks_to_wait = 0.0f;
                        break;
                    } else {
                        ticks_to_wait += hardness / 5;
                    }
                }
            }
        }

        return (ticks_to_wait == 0.0f) ? 5 : Math.max((int) ticks_to_wait, 1);
    }

    private BlockPos calcPosition(BlockPos pos, ServerLevel level, LaserBlockEntity laserBE, boolean isOrbit) {
        int y_offset = 0;
        int true_radius = Math.max(getLenseRadius(laserBE.getLenseType(), isOrbit), 1);

        List<Vec2i> vec2_positions = findSircleVec2(pos, true_radius);

        while (pos.getY() - (double) y_offset / 2 >= level.getMinBuildHeight()) {
            // Check for collision
            if (y_offset >= 2) {
                for (BlockPos new_pos : vecMath.convertVec2iListToBlockPosList(vec2_positions, pos.getY() - (y_offset / 2))) {
                    if (!level.getBlockState(new_pos).isAir()) {
                        return pos.below(y_offset / 2);
                    }
                }
            }

            y_offset += 1;
        }

        return null;
    }
    private void drawBeam(BlockPos pos, ServerLevel level, float r, float g, float b, int lifetime, int true_radius, int delay_ticks) {
        int y_offset = 0;
        int radius = 1;

        List<Vec2i> vec2_positions = findSircleVec2(pos, true_radius);

        while (pos.getY() - (double) y_offset / 2 >= level.getMinBuildHeight()) {
            if (y_offset >= 2) {
                for (BlockPos new_pos : vecMath.convertVec2iListToBlockPosList(vec2_positions, pos.getY() - (y_offset / 2))) {
                    if (!level.getBlockState(new_pos).isAir()) {
                        return;
                    }
                }
            }

            level.sendParticles(
                    new LaserParticleOptions(r, g, b, 1.0f, 3.0f * radius, lifetime),
                    pos.getX() + 0.5, pos.getY() - (double) y_offset / 2, pos.getZ() + 0.5,
                    4,
                    0.0, 0.0, 0.0,
                    0.05
            );
            DamageSuroundingEntities(
                    new BlockPos(pos.getX(), pos.getY() - (int) (y_offset / 2), pos.getZ()),
                    level, radius, delay_ticks
            );

            if (radius < true_radius) {
                radius += 1;
            } else if (radius > true_radius) {
                radius = true_radius;
            }

            y_offset += 1;
        }
    }

    private void DamageSuroundingEntities(BlockPos pos, ServerLevel level, int radius, int delay_ticks) {
        Iterable<Entity> iterable_entities = level.getAllEntities();
        //List<Entity> entities = new ArrayList<>();

        try {
            iterable_entities.forEach(entity -> {
                if (entity != null) {
                    double distance = Vector3i.distance(
                            pos.getX(), pos.getY(), pos.getZ(),
                            entity.getBlockX(), entity.getBlockY(), entity.getBlockZ()
                    );
                    if (distance <= radius) {
                        // 2.0 Damage per tick
                        entity.hurt(entity.damageSources().inFire(), Math.min(1.0f * delay_ticks, 10.0f));
                    }
                }
            });
        } catch (Exception e) {
            LOGGER.info("Error that stop damaging entity's: {}", e.toString());
        }

        /*for (int i = 0; i < entities.size(); i++) {
            if (i >= entities.size()) break;
            Entity entity = entities.get(i);

            if (entity != null) {
                double distance = Vector3i.distance(
                        pos.getX(), pos.getY(), pos.getZ(),
                        entity.getBlockX(), entity.getBlockY(), entity.getBlockZ()
                );
                if (distance <= radius) {
                    // 2.0 Damage per tick
                    entity.hurt(entity.damageSources().inFire(), Math.min(1.0f * delay_ticks, 10.0f));
                }
            }
        }*/
    }

    // Sircle block helpers
    private List<BlockPos> findSircleBlocks(BlockPos block_center, int radius) {
        if (radius == 1) return List.of(block_center);

        Vec2i center = vecMath.Vec3iToVec2i(vecMath.BlockPosToVec3i(block_center));

        return vecMath.convertVec2iListToBlockPosList(vecMath.drawSircle(center, radius), block_center.getY());
    }
    private List<Vec2i> findSircleVec2(BlockPos block_center, int radius) {
        Vec2i center = vecMath.Vec3iToVec2i(vecMath.BlockPosToVec3i(block_center));

        if (radius == 1) return List.of(center);

        return vecMath.drawSircle(center, radius);
    }

    // Item logic
    private ItemStack insertIntoInventory(IItemHandler handler, ItemStack stack) {
        for (int i = 0; i < handler.getSlots(); i++) {
            stack = handler.insertItem(i, stack, false);

            if (stack.isEmpty()) {
                break;
            }
        }
        return stack;
    }

    // Block Entity
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LaserBlockEntity(pos, state);
    }
}
