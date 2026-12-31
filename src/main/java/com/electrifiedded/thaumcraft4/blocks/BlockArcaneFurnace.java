package com.electrifiedded.thaumcraft4.blocks;

import com.electrifiedded.archaiclib.legacy.block.LegacyBlock;
import com.electrifiedded.archaiclib.legacy.block.LegacyMetaBlock;
import com.electrifiedded.archaiclib.v1710.api.block.ArchaicRenderPart;
import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.network.MsgBlockSparkle;
import com.electrifiedded.thaumcraft4.tiles.TileArcaneFurnace;
import com.electrifiedded.thaumcraft4.tiles.TileArcaneFurnaceNozzle;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.init.Blocks;
import net.minecraft.init.MobEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * TC4 blockArcaneFurnace: the Infernal Furnace, a 3x3x3 shell of obsidian / nether brick built by a wand around lava.
 * Metas 1-9 = the shell (connected textures by position in the shell, nozzles at 2/4/5/6/8), 0 = lava centre (TileArcaneFurnace),
 * 10 = the iron-bars side the products come out of. No item: the parts turn back into their plain blocks when broken.
 * <p>
 * Render key: shell blocks pack the icon index of each of the 6 sides (5 bits each, 28 = lava, 29 = none); the bars
 * block is {@link #BARS_FLAG} | direction of the lava centre (0 -x, 1 +x, 2 -z, 3 +z).
 */
public class BlockArcaneFurnace extends LegacyBlock {
    @SideOnly(Side.CLIENT) public IIcon[] icon;
    @SideOnly(Side.CLIENT) public IIcon lava, fire;
    static final int BARS_FLAG = 1 << 30;
    static final int LAVA = 28, NONE = 29;
    private static final float W10 = 0.625F;

    public BlockArcaneFurnace() {
        super(Material.ROCK);
        setHardness(10.0F);
        setResistance(500.0F);
        setLightLevel(0.2F);
        setStepSound(SoundType.STONE);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister ir) {
        icon = new IIcon[27];
        for (int a = 0; a < 27; a++) if (a != 8 && a != 24) icon[a] = ir.registerIcon("thaumcraft4:furnace" + a);
        lava = ir.registerIcon("minecraft:blocks/lava_still");
        fire = ir.registerIcon("minecraft:blocks/fire_layer_0");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) { return meta == 0 ? lava : icon[7]; }

    // ---- connected textures (TC4 calculateTexture) -------------------------------------------------------------

    private boolean isBars(IBlockAccess w, int x, int y, int z) {
        IBlockState s = w.getBlockState(new BlockPos(x, y, z));
        return s.getBlock() == this && LegacyMetaBlock.meta(s) == 10;
    }

    /** TC4 BlockUtils.isBlockTouchingOnSide(world, x, y, z, this, 10, side) */
    private boolean touchingBars(IBlockAccess w, int x, int y, int z, int side) {
        if (side > 3 && (isBars(w, x, y, z + 1) || isBars(w, x, y, z - 1) || isBars(w, x, y + 1, z + 1) || isBars(w, x, y + 1, z - 1)
                || isBars(w, x, y - 1, z + 1) || isBars(w, x, y - 1, z - 1))) return true;
        if (side > 1 && side < 4 && (isBars(w, x + 1, y, z) || isBars(w, x - 1, y, z) || isBars(w, x + 1, y + 1, z) || isBars(w, x - 1, y + 1, z)
                || isBars(w, x + 1, y - 1, z) || isBars(w, x - 1, y - 1, z))) return true;
        if (side > 1 && (isBars(w, x, y + 1, z) || isBars(w, x, y - 1, z))) return true;
        if (side == 0) return isBars(w, x, y - 1, z);
        if (side == 1) return isBars(w, x, y + 1, z);
        return false;
    }

    private int metaAt(IBlockAccess w, int x, int y, int z) { return LegacyMetaBlock.meta(w, new BlockPos(x, y, z)); }
    private boolean thisAt(IBlockAccess w, int x, int y, int z) { return w.getBlockState(new BlockPos(x, y, z)).getBlock() == this; }

    public int calculateLevel(IBlockAccess w, int x, int y, int z) {
        int meta = metaAt(w, x, y, z);
        int metaA = metaAt(w, x, y + 1, z);
        if (metaA == 10 || metaA == 0) metaA = meta;
        int metaB = metaAt(w, x, y - 1, z);
        if (metaB == 10 || metaB == 0) metaB = meta;
        boolean blockA = thisAt(w, x, y + 1, z), blockB = thisAt(w, x, y - 1, z);
        if (meta == metaA && meta == metaB && blockA && blockB) return 9;
        return meta != metaA || !blockA || meta == metaB && blockB ? 0 : 18;
    }

    /** icon index 0..26 of a side of a shell block, as TC4 calculateTexture picks it */
    private int textureIndex(IBlockAccess w, int x, int y, int z, int side) {
        int meta = metaAt(w, x, y, z);
        int level = calculateLevel(w, x, y, z);
        int add = touchingBars(w, x, y, z, side) ? 3 : 0;
        switch (side) {
            case 0, 1 -> {
                if (side == 1 && level == 18) {
                    switch (meta) {
                        case 2 -> { return 16; }
                        case 4 -> { return 17; }
                        case 6 -> { return 26; }
                        case 8 -> { return 25; }
                        default -> {}
                    }
                }
                if (add != 3) {
                    if (meta == 5) return 10;
                    int i = (meta - 1) % 3 + (meta - 1) / 3 * 9;
                    return i < 0 ? NONE : i;
                }
                return 6;
            }
            case 2 -> {
                switch (meta) {
                    case 1: return 2 + level + add;
                    case 2: return 1 + level + add;
                    case 3: return level + add;
                    default: return level != 9 ? 7 : 6;
                }
            }
            case 3 -> {
                switch (meta) {
                    case 7: return level + add;
                    case 8: return 1 + level + add;
                    case 9: return 2 + level + add;
                    default: return level != 9 ? 7 : 6;
                }
            }
            case 4 -> {
                switch (meta) {
                    case 1: return level + add;
                    case 4: return 1 + level + add;
                    case 7: return 2 + level + add;
                    default: return level != 9 ? 7 : 6;
                }
            }
            default -> {
                switch (meta) {
                    case 3: return 2 + level + add;
                    case 6: return 1 + level + add;
                    case 9: return level + add;
                    default: return level != 9 ? 7 : 6;
                }
            }
        }
    }

    @Override protected boolean hasWorldRenderKey() { return true; }

    @Override
    public IBlockState getExtendedState(IBlockState state, IBlockAccess w, BlockPos pos) {
        if (!(state instanceof IExtendedBlockState ext)) return state;
        int md = meta(state), x = pos.getX(), y = pos.getY(), z = pos.getZ();
        int key = 0;
        if (md == 10) {
            int dir = isCentre(w, x - 1, y, z) ? 0 : isCentre(w, x + 1, y, z) ? 1 : isCentre(w, x, y, z - 1) ? 2 : 3;
            key = BARS_FLAG | dir;
        } else if (md == 0) {
            for (int s = 0; s < 6; s++) key |= LAVA << (s * 5);
        } else {
            for (int s = 0; s < 6; s++) key |= Math.min(textureIndex(w, x, y, z, s), 31) << (s * 5);
        }
        return ext.withProperty(RENDER_KEY, key);
    }

    private boolean isCentre(IBlockAccess w, int x, int y, int z) { return thisAt(w, x, y, z) && metaAt(w, x, y, z) == 0; }

    @Override public int getArchaicBaseKey(int key) { return key; }

    @SideOnly(Side.CLIENT)
    private IIcon decode(int code) { return code == LAVA ? lava : code >= 0 && code < 27 ? icon[code] : null; }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getArchaicIcon(int side, int key) {
        if ((key & BARS_FLAG) != 0) return icon[13];
        return decode(key >> (side * 5) & 31);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public List<ArchaicRenderPart> getArchaicRenderParts(int key) {
        List<ArchaicRenderPart> parts = new ArrayList<>();
        if ((key & BARS_FLAG) == 0) {
            IIcon[] icons = new IIcon[6];
            for (int s = 0; s < 6; s++) icons[s] = decode(key >> (s * 5) & 31);
            parts.add(ArchaicRenderPart.box(new AxisAlignedBB(0, 0, 0, 1, 1, 1), icons));
            return parts;
        }
        // TC4 meta 10: three flat layers (bars, furnace15, fire) between the bars cell and the lava, facing outwards
        int dir = key & 3;
        IIcon[] layers = {icon[13], icon[15], fire};
        float[] near = {1 - W10, 0.2F, 0.1F};
        double t = 0.002;
        for (int i = 0; i < 3; i++) {
            double p = dir == 0 || dir == 2 ? near[i] : 1 - near[i];
            IIcon[] f = new IIcon[6];
            AxisAlignedBB bb;
            switch (dir) {
                case 0 -> { f[5] = layers[i]; bb = new AxisAlignedBB(p - t, 0, 0, p, 1, 1); }
                case 1 -> { f[4] = layers[i]; bb = new AxisAlignedBB(p, 0, 0, p + t, 1, 1); }
                case 2 -> { f[3] = layers[i]; bb = new AxisAlignedBB(0, 0, p - t, 1, 1, p); }
                default -> { f[2] = layers[i]; bb = new AxisAlignedBB(0, 0, p, 1, 1, p + t); }
            }
            parts.add(ArchaicRenderPart.box(bb, f));
        }
        return parts;
    }

    @Override @SideOnly(Side.CLIENT) public BlockRenderLayer getRenderLayer() { return BlockRenderLayer.CUTOUT; }

    // ---- shape ------------------------------------------------------------------------------------------------

    @Override public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {}
    @Override public EnumBlockRenderType getRenderType(IBlockState state) { return EnumBlockRenderType.MODEL; }
    @Override public boolean isOpaqueCube(IBlockState state) { return meta(state) != 10; }
    @Override public boolean isFullCube(IBlockState state) { return meta(state) != 10; }
    @Override public boolean isOpaqueCube() { return false; }
    @Override public boolean renderAsNormalBlock() { return false; }
    @Override public int getLightOpacity(IBlockState state, IBlockAccess world, BlockPos pos) { return meta(state) == 10 || meta(state) == 0 ? 0 : 255; }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) {
        return meta(state) != 0 && meta(state) != 10 ? BlockFaceShape.SOLID : BlockFaceShape.UNDEFINED;
    }

    @Override
    public boolean isSideSolid(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) { return meta(state) != 0; }

    @Override
    public int getLightValue(IBlockState state, IBlockAccess world, BlockPos pos) {
        int m = meta(state);
        return m == 0 || m == 10 ? 13 : super.getLightValue(state, world, pos);
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) { return FULL_BLOCK_AABB; }

    @Override
    public AxisAlignedBB getSelectedBoundingBox(IBlockState state, World world, BlockPos pos) {
        return (meta(state) == 0 ? new AxisAlignedBB(0, 0, 0, 1, 0.25, 1) : FULL_BLOCK_AABB).offset(pos);
    }

    @Override
    public void addCollisionBoxToList(IBlockState state, World world, BlockPos pos, AxisAlignedBB entityBox, List<AxisAlignedBB> list, Entity entity, boolean isActualState) {
        int md = meta(state);
        AxisAlignedBB box;
        if (md == 10) {
            int x = pos.getX(), y = pos.getY(), z = pos.getZ();
            box = isCentre(world, x - 1, y, z) ? new AxisAlignedBB(0, 0, 0, 0.5, 1, 1)
                    : isCentre(world, x + 1, y, z) ? new AxisAlignedBB(0.5, 0, 0, 1, 1, 1)
                    : isCentre(world, x, y, z - 1) ? new AxisAlignedBB(0, 0, 0, 1, 1, 0.5) : new AxisAlignedBB(0, 0, 0.5, 1, 1, 1);
        } else {
            box = md != 0 ? FULL_BLOCK_AABB : new AxisAlignedBB(0, 0, 0, 1, 0.25, 1);
        }
        addCollisionBoxToList(pos, entityBox, list, box);
    }

    // ---- behaviour ----------------------------------------------------------------------------------------------

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        BlockPos pos = new BlockPos(x, y, z);
        if (meta(world, pos) != 0) return;
        if (entity.posX < x + 0.3F) entity.motionX += 1.0E-4F;
        if (entity.posX > x + 0.7F) entity.motionX -= 1.0E-4F;
        if (entity.posZ < z + 0.3F) entity.motionZ += 1.0E-4F;
        if (entity.posZ > z + 0.7F) entity.motionZ -= 1.0E-4F;
        if (entity instanceof EntityItem ei) {
            entity.motionY = 0.025F;
            if (entity.onGround && !world.isRemote && world.getTileEntity(pos) instanceof TileArcaneFurnace taf && taf.addItemsToInventory(ei.getItem())) entity.setDead();
        } else if (entity instanceof EntityLivingBase && !entity.isImmuneToFire()) {
            entity.attackEntityFrom(DamageSource.LAVA, 3.0F);
            entity.setFire(10);
        }
    }

    /** put every part of the shell around (x,y,z) back as its plain block */
    private void restoreBlocks(World world, BlockPos c) {
        for (int yy = -1; yy <= 1; yy++)
            for (int xx = -1; xx <= 1; xx++)
                for (int zz = -1; zz <= 1; zz++) {
                    BlockPos p = c.add(xx, yy, zz);
                    IBlockState st = world.getBlockState(p);
                    if (st.getBlock() != this) continue;
                    Block b = Block.getBlockFromItem(getItemDropped(meta(st), world.rand, 0));
                    world.setBlockState(p, b.getDefaultState(), 3);
                    world.notifyNeighborsOfStateChange(p, world.getBlockState(p).getBlock(), true);
                }
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        BlockPos pos = new BlockPos(x, y, z);
        if (meta(world, pos) != 0 || world.isRemote) return;
        // every part must still be there, except the open top centre (TC4 stopped the scan at the centre column and so missed
        // the middle and top blocks south of it)
        for (int yy = -1; yy <= 1; yy++)
            for (int xx = -1; xx <= 1; xx++)
                for (int zz = -1; zz <= 1; zz++) {
                    if (yy == 1 && xx == 0 && zz == 0) continue;
                    if (world.getBlockState(pos.add(xx, yy, zz)).getBlock() != this) {
                        restoreBlocks(world, pos);
                        world.setBlockToAir(pos);
                        return;
                    }
                }
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        BlockPos pos = new BlockPos(x, y, z);
        if (meta == 0 && !world.isRemote && world.getTileEntity(pos) instanceof TileArcaneFurnace) {
            EntityBlaze blaze = new EntityBlaze(world);
            blaze.setLocationAndAngles(x + 0.5F, y + 1.0F, z + 0.5F, 0.0F, 0.0F);
            blaze.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, 6000, 2));
            blaze.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 12000, 0));
            world.spawnEntity(blaze);
        }
        if (meta == 0) restoreBlocks(world, pos);
        for (int yy = -1; yy <= 1; yy++)
            for (int xx = -1; xx <= 1; xx++)
                for (int zz = -1; zz <= 1; zz++) world.notifyNeighborsOfStateChange(pos.add(xx, yy, zz), this, true);
    }

    @Override
    public Item getItemDropped(int meta, Random rand, int fortune) {
        return meta == 0 ? net.minecraft.init.Items.AIR
                : meta == 10 ? Item.getItemFromBlock(Blocks.IRON_BARS)
                : meta % 2 != 0 && meta != 5 ? Item.getItemFromBlock(Blocks.NETHER_BRICK) : Item.getItemFromBlock(Blocks.OBSIDIAN);
    }

    @Override public int damageDropped(int meta) { return 0; }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World w, int x, int y, int z, Random r) {
        BlockPos pos = new BlockPos(x, y, z);
        if (meta(w, pos) == 0 && w.isAirBlock(pos.up())) {
            for (int a = 0; a < 3; a++)
                w.spawnParticle(EnumParticleTypes.SMOKE_LARGE, x + r.nextFloat(), y + 1.0F + r.nextFloat() * 0.5F, z + r.nextFloat(), 0.0, 0.0, 0.0);
        }
    }

    @Override public boolean hasTileEntity(IBlockState state) { int m = meta(state); return m == 0 || m == 2 || m == 4 || m == 5 || m == 6 || m == 8; }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        int m = meta(state);
        return m == 0 ? new TileArcaneFurnace() : m == 2 || m == 4 || m == 5 || m == 6 || m == 8 ? new TileArcaneFurnaceNozzle() : null;
    }

    @Override
    public boolean onBlockEventReceived(World world, int x, int y, int z, int id, int param) {
        BlockPos pos = new BlockPos(x, y, z);
        if (id == 1) {
            if (world.isRemote) MsgBlockSparkle.clientSparkle(world, pos, 16736256);
            return true;
        }
        TileEntity te = world.getTileEntity(pos);
        return te != null && te.receiveClientEvent(id, param);
    }

}
