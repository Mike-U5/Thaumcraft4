package com.electrifiedded.thaumcraft4.items;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.oredict.OreDictionary;

/**
 * TC4 ItemNugget: nuggets 1 copper, 2 tin, 3 silver, 4 lead, 5 quicksilver, 6 thaumium, 7 void (0, iron, is replaced by the vanilla iron nugget);
 * native clusters 16 iron, 17 copper, 18 tin, 19 silver, 20 lead, 21 cinnabar, 31 gold.
 * Copper/tin/silver/lead show only when another mod provides the ingot (TC4 Config.foundXIngot).
 */
public class ItemNugget extends Item {
    @SideOnly(Side.CLIENT)
    public IIcon[] icon;

    public ItemNugget() {
        setMaxStackSize(64);
        setHasSubtypes(true);
        setMaxDamage(0);
        setCreativeTab(TC4Tab.TAB);
    }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister ir) {
        icon = new IIcon[64];
        icon[16] = ir.registerIcon("thaumcraft4:clusteriron");
        icon[5] = ir.registerIcon("thaumcraft4:nuggetquicksilver");
        icon[21] = ir.registerIcon("thaumcraft4:clustercinnabar");
        icon[6] = ir.registerIcon("thaumcraft4:nuggetthaumium");
        icon[7] = ir.registerIcon("thaumcraft4:nuggetvoid");
        icon[31] = ir.registerIcon("thaumcraft4:clustergold");
        icon[1] = ir.registerIcon("thaumcraft4:nuggetcopper");
        icon[17] = ir.registerIcon("thaumcraft4:clustercopper");
        icon[2] = ir.registerIcon("thaumcraft4:nuggettin");
        icon[18] = ir.registerIcon("thaumcraft4:clustertin");
        icon[3] = ir.registerIcon("thaumcraft4:nuggetsilver");
        icon[19] = ir.registerIcon("thaumcraft4:clustersilver");
        icon[4] = ir.registerIcon("thaumcraft4:nuggetlead");
        icon[20] = ir.registerIcon("thaumcraft4:clusterlead");
    }

    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) {
        return meta >= 0 && meta < icon.length ? icon[meta] : null;
    }

    public static boolean found(String ingot) {
        return !OreDictionary.getOres(ingot, false).isEmpty();
    }

    /** Every meta that exists; the creative tab hides missing metals, so the client bakes icons from this list. */
    public static final int[] ALL = {5, 21, 6, 7, 16, 31, 1, 17, 2, 18, 3, 19, 4, 20};

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (!isInCreativeTab(tab)) return;
        for (int m : new int[]{5, 21, 6, 7, 16, 31}) items.add(new ItemStack(this, 1, m));
        String[] metals = {"ingotCopper", "ingotTin", "ingotSilver", "ingotLead"};
        for (int i = 0; i < 4; i++) {
            if (found(metals[i])) {
                items.add(new ItemStack(this, 1, 1 + i));
                items.add(new ItemStack(this, 1, 17 + i));
            }
        }
    }

    @Override
    public String getTranslationKey(ItemStack stack) {
        return super.getTranslationKey() + "." + stack.getMetadata();
    }
}
