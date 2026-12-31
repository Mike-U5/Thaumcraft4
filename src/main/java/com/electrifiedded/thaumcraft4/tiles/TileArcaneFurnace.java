package com.electrifiedded.thaumcraft4.tiles;

import com.electrifiedded.thaumcraft4.api.TileThaumcraft;
import com.electrifiedded.thaumcraft4.api.ThaumcraftApi;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.visnet.VisNetHandler;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

/**
 * TC4 TileArcaneFurnace (blockArcaneFurnace meta 0, the lava centre of the Infernal Furnace): swallows items, smelts them
 * (140 ticks, 80 with fire vis; -20 per bellows up to 3), spits the product out of the iron-bars side and sometimes a bonus.
 */
public class TileArcaneFurnace extends TileThaumcraft {
    private NonNullList<ItemStack> stacks = NonNullList.withSize(32, ItemStack.EMPTY);
    public int furnaceCookTime;
    public int furnaceMaxCookTime;
    public int speedyTime;
    public int facingX = -5;
    public int facingZ = -5;

    @Override public boolean isTicking() { return true; }

    public int getSizeInventory() { return stacks.size(); }
    public ItemStack getStackInSlot(int i) { return stacks.get(i); }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        stacks = NonNullList.withSize(32, ItemStack.EMPTY);
        NBTTagList list = tag.getTagList("Items", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound t = list.getCompoundTagAt(i);
            int slot = t.getByte("Slot") & 255;
            if (slot < stacks.size()) stacks.set(slot, new ItemStack(t));
        }
        furnaceCookTime = tag.getShort("CookTime");
        speedyTime = tag.getShort("SpeedyTime");
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setShort("CookTime", (short) furnaceCookTime);
        tag.setShort("SpeedyTime", (short) speedyTime);
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < stacks.size(); i++) {
            if (stacks.get(i).isEmpty()) continue;
            NBTTagCompound t = new NBTTagCompound();
            t.setByte("Slot", (byte) i);
            stacks.get(i).writeToNBT(t);
            list.appendTag(t);
        }
        tag.setTag("Items", list);
        return tag;
    }

    @Override
    public void updateEntity() {
        if (facingX == -5) getFacing();
        if (world.isRemote) return;
        boolean cooked = false;
        if (furnaceCookTime > 0) {
            furnaceCookTime--;
            cooked = true;
        }
        if (cooked && speedyTime > 0) speedyTime--;
        if (speedyTime <= 0) speedyTime = VisNetHandler.drainVis(world, pos.getX(), pos.getY(), pos.getZ(), Aspect.FIRE, 5);
        if (furnaceMaxCookTime == 0) furnaceMaxCookTime = calcCookTime();
        if (furnaceCookTime > furnaceMaxCookTime) furnaceCookTime = furnaceMaxCookTime;
        if (furnaceCookTime == 0 && cooked) {
            for (int a = 0; a < stacks.size(); a++) {
                ItemStack in = stacks.get(a);
                if (in.isEmpty()) continue;
                ItemStack out = FurnaceRecipes.instance().getSmeltingResult(in);
                if (!out.isEmpty()) {
                    ejectItem(out.copy(), in);
                    world.addBlockEvent(pos, ConfigBlocks.blockArcaneFurnace, 3, 0);
                    in.shrink(1);
                    if (in.getCount() <= 0) stacks.set(a, ItemStack.EMPTY);
                    break;
                }
            }
        }
        if (furnaceCookTime == 0 && !cooked) {
            for (int a = 0; a < stacks.size(); a++) {
                if (!stacks.get(a).isEmpty() && canSmelt(a)) {
                    furnaceMaxCookTime = calcCookTime();
                    furnaceCookTime = furnaceMaxCookTime;
                    break;
                }
            }
        }
    }

    /** bellows two blocks away in line with the furnace (not above), nozzle pointing at it, up to 3 */
    private int getBellows() {
        int n = 0;
        for (EnumFacing dir : EnumFacing.VALUES) {
            if (dir == EnumFacing.UP) continue;
            BlockPos p = pos.offset(dir, 2);
            TileEntity t = world.getTileEntity(p);
            if (t instanceof TileBellows b && b.orientation == dir.getOpposite().getIndex() && !world.isBlockPowered(p)) n++;
        }
        return Math.min(3, n);
    }

    private int calcCookTime() { return (speedyTime > 0 ? 80 : 140) - 20 * getBellows(); }

    public boolean addItemsToInventory(ItemStack items) {
        for (int a = 0; a < stacks.size(); a++) {
            ItemStack s = stacks.get(a);
            if (!s.isEmpty() && ItemStack.areItemsEqual(s, items) && ItemStack.areItemStackTagsEqual(s, items) && s.getCount() + items.getCount() <= items.getMaxStackSize()) {
                s.grow(items.getCount());
                if (!canSmelt(a)) destroyItem(a);
                markDirty();
                return true;
            }
            if (s.isEmpty()) {
                stacks.set(a, items.copy());
                if (!canSmelt(a)) destroyItem(a);
                markDirty();
                return true;
            }
        }
        return false;
    }

    private void destroyItem(int slot) {
        stacks.set(slot, ItemStack.EMPTY);
        world.playSound(null, pos, SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.BLOCKS, 0.3F, 2.6F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.8F);
        if (world instanceof net.minecraft.world.WorldServer ws)
            ws.spawnParticle(EnumParticleTypes.LAVA, pos.getX() + world.rand.nextFloat(), pos.getY() + 1, pos.getZ() + world.rand.nextFloat(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    private void getFacing() {
        facingX = 0;
        facingZ = 0;
        if (isBars(pos.west())) facingX = -1;
        else if (isBars(pos.east())) facingX = 1;
        else if (isBars(pos.north())) facingZ = -1;
        else facingZ = 1;
    }

    private boolean isBars(BlockPos p) {
        return world.getBlockState(p).getBlock() == ConfigBlocks.blockArcaneFurnace
                && com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock.meta(world, p) == 10;
    }

    public void ejectItem(ItemStack items, ItemStack source) {
        if (items.isEmpty()) return;
        ItemStack original = items.copy();
        int bellows = getBellows();
        float lx = 0.5F + facingX * 1.2F, lz = 0.5F + facingZ * 1.2F;
        spawn(new EntityItem(world, pos.getX() + lx, pos.getY() + 0.4F, pos.getZ() + lz, items), 0.03F, 0.13F);
        ItemStack bonus0 = ThaumcraftApi.getSmeltingBonus(source);
        if (bonus0 != null) {
            int n = 0;
            if (bellows == 0) {
                if (world.rand.nextInt(4) == 0) n++;
            } else {
                for (int a = 0; a < bellows; a++) if (world.rand.nextFloat() < 0.44F) n++;
            }
            ItemStack bonus = bonus0.copy();
            bonus.setCount(n);
            if (n > 0) spawn(new EntityItem(world, pos.getX() + lx, pos.getY() + 0.4F, pos.getZ() + lz, bonus), 0.03F, 0.13F);
        }
        int count = items.getCount();
        float xp = FurnaceRecipes.instance().getSmeltingExperience(original);
        if (xp == 0.0F) count = 0;
        else if (xp < 1.0F) {
            int i = MathHelper.floor(count * xp);
            if (i < MathHelper.ceil(count * xp) && (float) Math.random() < count * xp - i) i++;
            count = i;
        }
        while (count > 0) {
            int split = EntityXPOrb.getXPSplit(count);
            count -= split;
            EntityXPOrb orb = new EntityXPOrb(world, pos.getX() + lx, pos.getY() + 0.4F, pos.getZ() + lz, split);
            orb.motionX = facingX == 0 ? (world.rand.nextFloat() - world.rand.nextFloat()) * 0.025F : facingX * 0.13F;
            orb.motionZ = facingZ == 0 ? (world.rand.nextFloat() - world.rand.nextFloat()) * 0.025F : facingZ * 0.13F;
            orb.motionY = 0.0;
            world.spawnEntity(orb);
        }
    }

    private void spawn(EntityItem e, float spread, float speed) {
        e.motionX = facingX == 0 ? (world.rand.nextFloat() - world.rand.nextFloat()) * spread : facingX * speed;
        e.motionZ = facingZ == 0 ? (world.rand.nextFloat() - world.rand.nextFloat()) * spread : facingZ * speed;
        e.motionY = 0.0;
        world.spawnEntity(e);
    }

    private boolean canSmelt(int slot) {
        ItemStack s = stacks.get(slot);
        return !s.isEmpty() && !FurnaceRecipes.instance().getSmeltingResult(s).isEmpty();
    }

    @Override
    public boolean receiveClientEvent(int id, int param) {
        if (id != 3) return super.receiveClientEvent(id, param);
        if (world.isRemote) {
            for (int a = 0; a < 5; a++) {
                world.spawnParticle(EnumParticleTypes.LAVA, pos.getX() + 0.5 + facingX * 0.6 + (world.rand.nextFloat() - 0.5F) * 0.3, pos.getY() + 0.5,
                        pos.getZ() + 0.5 + facingZ * 0.6 + (world.rand.nextFloat() - 0.5F) * 0.3, 0.0, 0.0, 0.0);
                world.playSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.BLOCK_LAVA_POP, SoundCategory.BLOCKS,
                        0.1F + world.rand.nextFloat() * 0.1F, 0.9F + world.rand.nextFloat() * 0.15F, false);
            }
        }
        return true;
    }
}
