package cn.jacksigxu.min3halla.datagen;

import cn.jacksigxu.min3halla.block.IceBucketBlock;
import cn.jacksigxu.min3halla.block.IngredientCanBlock;
import cn.jacksigxu.min3halla.block.drink.PlacedDrinkBlock;
import cn.jacksigxu.min3halla.block.entity.ShakerBlockEntity;
import cn.jacksigxu.min3halla.init.MHBlocks;
import cn.jacksigxu.min3halla.item.JiggerItem;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.DynamicLoot;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyBlockState;
import net.minecraft.world.level.storage.loot.functions.CopyNbtFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.InvertedLootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.nbt.ContextNbtProvider;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraftforge.fluids.capability.templates.FluidHandlerItemStack;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;
import java.util.Set;

public class ModBlockLootProvider extends BlockLootSubProvider {

    public ModBlockLootProvider() {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags());
    }

    @Override
    protected void generate() {
        this.dropSelf(MHBlocks.DRINK_MIXER.get());
        this.dropSelf(MHBlocks.AUTO_SHAKING_MACHINE.get());
        this.dropSelf(MHBlocks.RECIPE_PROJECTOR.get());
        this.dropSelf(MHBlocks.WINE_GLASS.get());
        this.dropWithBlockEntityNbt(MHBlocks.SHAKER.get(), ShakerBlockEntity.CONTENTS_TAG,
                BlockItem.BLOCK_ENTITY_TAG + "." + ShakerBlockEntity.CONTENTS_TAG);
        this.dropWithBlockEntityNbt(MHBlocks.MEASURING_CUP.get(), FluidHandlerItemStack.FLUID_NBT_KEY,
                FluidHandlerItemStack.FLUID_NBT_KEY);
        this.dropWithBlockEntityNbt(MHBlocks.JIGGER.get(), FluidHandlerItemStack.FLUID_NBT_KEY,
                FluidHandlerItemStack.FLUID_NBT_KEY, JiggerItem.SMALL_END_TAG);
        this.dropWithBlockEntityNbt(MHBlocks.INGREDIENT_TANK.get(), FluidHandlerItemStack.FLUID_NBT_KEY,
                FluidHandlerItemStack.FLUID_NBT_KEY);
        this.dropSelf(MHBlocks.FERMENT_BARREL.get());
        this.dropSelf(MHBlocks.EXTRACTOR.get());
        this.dropSelf(MHBlocks.BTC_FILLING_MACHINE.get());

        this.ingredientBlock(MHBlocks.BTC_CAN_BLOCK.get());
        this.ingredientBlock(MHBlocks.ADELHYDE_BLOCK.get());
        this.ingredientBlock(MHBlocks.BRONSON_EXTRACT_BLOCK.get());
        this.ingredientBlock(MHBlocks.FLANERGIDE_BLOCK.get());
        this.ingredientBlock(MHBlocks.KARMOTRINE_BLOCK.get());
        this.ingredientBlock(MHBlocks.POWDERED_DELTA_BLOCK.get());
        this.ingredientBlock(MHBlocks.HYPER_ACID_X_BLOCK.get());
        this.ingredientBlock(MHBlocks.GLITCH_LIQUID_BLOCK.get());

        this.dropSelf(MHBlocks.FRIED_RICE_BLOCK.get());
        this.dropSelf(MHBlocks.ERROR_DRINK_BLOCK.get());
        Block placedDrink = MHBlocks.PLACED_DRINK.get();
        this.add(placedDrink, LootTable.lootTable().withPool(this.applyExplosionCondition(placedDrink, LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1)).add(DynamicLoot.dynamicEntry(PlacedDrinkBlock.CONTENTS_DROP)))));

        this.dropSelf(MHBlocks.FAUCET.get());
        this.dropOther(MHBlocks.FAUCET_HANDLE.get(), MHBlocks.FAUCET.get());
        this.dropSelf(MHBlocks.WASTE_BIN.get());
        Block iceBucket = MHBlocks.ICE_BUCKET.get();
        var emptyBucket = LootItemBlockStatePropertyCondition.hasBlockStateProperties(iceBucket)
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(IceBucketBlock.ICE, 0));
        var copyIce = CopyBlockState.copyState(iceBucket).copy(IceBucketBlock.ICE)
                .when(InvertedLootItemCondition.invert(emptyBucket));
        this.add(iceBucket, LootTable.lootTable().withPool(this.applyExplosionCondition(iceBucket, LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(iceBucket).apply(copyIce)))));
    }

    private void dropWithBlockEntityNbt(Block block, String source, String target, String... additionalKeys) {
        var copy = CopyNbtFunction.copyData(ContextNbtProvider.BLOCK_ENTITY)
                .copy(source, target, CopyNbtFunction.MergeStrategy.REPLACE);
        for (String key : additionalKeys) {
            copy.copy(key, key, CopyNbtFunction.MergeStrategy.REPLACE);
        }
        var pool = LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(block).apply(copy));
        this.add(block, LootTable.lootTable().withPool(this.applyExplosionCondition(block, pool)));
    }

    public void ingredientBlock(Block block) {
        this.add(block, b -> LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F))
                        .add(this.applyExplosionDecay(block, LootItem.lootTableItem(b).apply(List.of(2, 3, 4),
                                count -> SetItemCountFunction.setCount(ConstantValue.exactly((float) count))
                                        .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(b).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(IngredientCanBlock.COUNT, count))))))
                )
        );
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return MHBlocks.BLOCKS.getEntries().stream().map(RegistryObject::get)::iterator;
    }
}
