package cn.jacksigxu.min3halla.block.entity;

import cn.jacksigxu.min3halla.block.RecipeProjectorBlock;
import cn.jacksigxu.min3halla.init.MHBlockEntityTypes;
import cn.jacksigxu.min3halla.recipe.ProjectorRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class RecipeProjectorBlockEntity extends BlockEntity {
    private int page;
    private boolean bottled;
    private boolean hasPage;
    private String ownerName = "";

    public RecipeProjectorBlockEntity(BlockPos pos, BlockState state) {
        super(MHBlockEntityTypes.RECIPE_PROJECTOR.get(), pos, state);
    }

    public int page() { return page; }
    public boolean bottled() { return bottled; }
    public boolean hasPage() { return hasPage; }
    public String owner() { return ownerName; }
    public boolean active() { return !isRemoved() && !getBlockState().getValue(RecipeProjectorBlock.POWERED); }

    public void setOwner(String name) {
        if (ownerName.equals(name)) return;
        ownerName = name;
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    public void select(boolean bottles, int index) {
        if (level == null || level.isClientSide || !active()) return;
        var catalog = ProjectorRecipes.read(level);
        setPage(!catalog.list(bottles).isEmpty(), bottles, catalog.checkedPage(bottles, index));
    }

    public void clearPage() {
        setPage(false, false, 0);
    }

    private void setPage(boolean selected, boolean bottles, int index) {
        bottles = selected && bottles;
        if (hasPage == selected && bottled == bottles && page == index) return;
        hasPage = selected;
        bottled = bottles;
        page = index;
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level == null || level.isClientSide) return;
        RecipeProjectorBlock.updatePower(level, worldPosition, getBlockState());
        if (hasPage && active()) select(bottled, page);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Page", page);
        tag.putBoolean("Bottled", bottled);
        tag.putBoolean("HasPage", hasPage);
        tag.putString("Owner", ownerName);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        hasPage = tag.getBoolean("HasPage");
        bottled = hasPage && tag.getBoolean("Bottled");
        page = hasPage ? Math.max(0, tag.getInt("Page")) : 0;
        ownerName = tag.getString("Owner");
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).inflate(0.95, 0, 0.95).expandTowards(0, 1.8, 0);
    }
}
