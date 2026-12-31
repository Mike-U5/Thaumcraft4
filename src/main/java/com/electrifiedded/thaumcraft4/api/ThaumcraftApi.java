package com.electrifiedded.thaumcraft4.api;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;

/**
 * TC4 public API (object/entity aspect registry part). Keys are (Item, meta) like TC4; meta 32767 = any.
 * Recipe-based generation (stage 2.3) is plugged in through {@link #generator}.
 */
public final class ThaumcraftApi {
    public static final int WILDCARD = OreDictionary.WILDCARD_VALUE;

    public static final ConcurrentHashMap<List<Object>, AspectList> objectTags = new ConcurrentHashMap<>();
    public static final ConcurrentHashMap<List<Object>, int[]> groupedObjectTags = new ConcurrentHashMap<>();
    public static final ArrayList<EntityTags> scanEntities = new ArrayList<>();
    public static final ArrayList<com.electrifiedded.thaumcraft4.api.research.IScanEventHandler> scanEventhandlers = new ArrayList<>();

    public static void registerScanEventhandler(com.electrifiedded.thaumcraft4.api.research.IScanEventHandler h) {
        scanEventhandlers.add(h);
    }

    /** (item, meta) -&gt; generated aspects, or null. Installed by the crafting manager (stage 2.3). */
    public static BiFunction<Item, Integer, AspectList> generator = (i, m) -> null;

    static {
        AspectList.objectLookup = ThaumcraftApi::getObjectTags;
    }

    private ThaumcraftApi() {}

    private static List<Object> key(Item item, Object meta) { return Arrays.asList(item, meta); }

    public static boolean exists(Item item, int meta) {
        AspectList tmp = objectTags.get(key(item, meta));
        if (tmp == null) {
            tmp = objectTags.get(key(item, WILDCARD));
            if (meta == WILDCARD && tmp == null) {
                int index = 0;
                do {
                    tmp = objectTags.get(key(item, index));
                } while (++index < 16 && tmp == null);
            }
        }
        return tmp != null;
    }

    public static void registerObjectTag(ItemStack item, AspectList aspects) {
        if (item == null || item.isEmpty()) return;
        objectTags.put(key(item.getItem(), item.getMetadata()), aspects == null ? new AspectList() : aspects);
    }

    public static void registerObjectTag(ItemStack item, int[] meta, AspectList aspects) {
        if (item == null || item.isEmpty() || meta == null || meta.length == 0) return;
        objectTags.put(key(item.getItem(), meta[0]), aspects == null ? new AspectList() : aspects);
        for (int m : meta) groupedObjectTags.put(key(item.getItem(), m), meta);
    }

    public static void registerObjectTag(String oreDict, AspectList aspects) {
        AspectList a = aspects == null ? new AspectList() : aspects;
        for (ItemStack ore : OreDictionary.getOres(oreDict, false)) {
            if (!ore.isEmpty()) objectTags.put(key(ore.getItem(), ore.getMetadata()), a);
        }
    }

    /** Adds the given aspects to the recipe-generated ones (TC4 behaviour, including its no-op merge when tagged). */
    public static void registerComplexObjectTag(ItemStack item, AspectList aspects) {
        if (item == null || item.isEmpty()) return;
        if (!exists(item.getItem(), item.getMetadata())) {
            AspectList tmp = generator.apply(item.getItem(), item.getMetadata());
            if (tmp != null) for (Aspect tag : tmp.getAspects()) aspects.add(tag, tmp.getAmount(tag));
            registerObjectTag(item, aspects);
        } else {
            // TC4 merged tmp with itself here (a no-op): the explicit tags win, kept as is
            registerObjectTag(item, getObjectTags(item));
        }
    }

    /** Registered aspects of a stack (exact meta, meta group, wildcard, first of 0..15 for wildcard queries, generated). */
    public static AspectList getObjectTags(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return null;
        Item item = stack.getItem();
        int meta = stack.getMetadata();
        AspectList tmp = objectTags.get(key(item, meta));
        if (tmp != null) return tmp;
        int[] group = groupedObjectTags.get(key(item, meta));
        if (group != null && (tmp = objectTags.get(key(item, group[0]))) != null) return tmp;
        tmp = objectTags.get(key(item, WILDCARD));
        if (tmp == null && meta == WILDCARD) {
            int index = 0;
            do {
                tmp = objectTags.get(key(item, index));
            } while (++index < 16 && tmp == null);
        }
        if (tmp == null) tmp = generator.apply(item, meta);
        return tmp;
    }

    public static void registerEntityTag(String entityName, AspectList aspects, EntityTagsNBT... nbt) {
        scanEntities.add(new EntityTags(entityName, aspects, nbt));
    }

    public static class EntityTags {
        /** 1.7 entity name as TC4 registered it ("Zombie", "Thaumcraft.Wisp"); resolve with LegacyEntityNames */
        public final String entityName;
        public final EntityTagsNBT[] nbts;
        public final AspectList aspects;

        public EntityTags(String entityName, AspectList aspects, EntityTagsNBT... nbts) {
            this.entityName = entityName;
            this.nbts = nbts;
            this.aspects = aspects;
        }
    }

    public static class EntityTagsNBT {
        public final String name;
        public final Object value;

        public EntityTagsNBT(String name, Object value) {
            this.name = name;
            this.value = value;
        }
    }

    /** TC4 addLootBagItem: weight in the given bag types (0 common, 1 uncommon, 2 rare); none = common. */
    public static void addLootBagItem(ItemStack item, int weight, int... bagTypes) {
        if (item == null || item.isEmpty()) return;
        if (bagTypes == null || bagTypes.length == 0) {
            com.electrifiedded.thaumcraft4.api.internal.WeightedRandomLoot.lootBagCommon.add(new com.electrifiedded.thaumcraft4.api.internal.WeightedRandomLoot(item, weight));
            return;
        }
        for (int rarity : bagTypes) {
            java.util.List<com.electrifiedded.thaumcraft4.api.internal.WeightedRandomLoot> l = switch (rarity) {
                case 0 -> com.electrifiedded.thaumcraft4.api.internal.WeightedRandomLoot.lootBagCommon;
                case 1 -> com.electrifiedded.thaumcraft4.api.internal.WeightedRandomLoot.lootBagUncommon;
                case 2 -> com.electrifiedded.thaumcraft4.api.internal.WeightedRandomLoot.lootBagRare;
                default -> null;
            };
            if (l != null) l.add(new com.electrifiedded.thaumcraft4.api.internal.WeightedRandomLoot(item, weight));
        }
    }

    // ---------------------------------------------------------------- recipes (TC4 craftingRecipes)
    private static final ArrayList<Object> craftingRecipes = new ArrayList<>();
    /** (itemId, meta) -&gt; {researchKey, page} or NONE. TC4 keyed this by int[] (never hit); fixed to a list key. */
    private static final java.util.HashMap<List<Integer>, Object[]> keyCache = new java.util.HashMap<>();
    private static final Object[] NONE = new Object[0];
    private static final java.util.HashMap<Object, Integer> warpMap = new java.util.HashMap<>();

    public static List<Object> getCraftingRecipes() { return craftingRecipes; }

    /** True when an output or ingredient is a (not yet ported) AIR object - such recipes are skipped, TC4 had no such case. */
    public static boolean missing(Object o) {
        if (o == null) return false;
        if (o instanceof ItemStack) return ((ItemStack) o).isEmpty();
        if (o instanceof net.minecraft.item.Item) return o == net.minecraft.init.Items.AIR;
        if (o instanceof net.minecraft.block.Block) return o == net.minecraft.init.Blocks.AIR;
        if (o instanceof Object[]) { for (Object x : (Object[]) o) if (missing(x)) return true; }
        return false;
    }

    private static final java.util.LinkedHashMap<Object, ItemStack> smeltingBonus = new java.util.LinkedHashMap<>();

    /** TC4 addSmeltingBonus: key = ore dictionary name or ItemStack (smelted input); value = bonus stack; its count is ignored, the furnace rolls it.
     *  TC4 registers count 0, which 1.12 treats as empty (getItem() = air, copy() = EMPTY), so the entry is stored with count 1. */
    public static void addSmeltingBonus(Object in, ItemStack out) {
        int count = out.getCount();
        out.setCount(1);
        ItemStack bonus = out.copy();
        out.setCount(count);
        if (missing(bonus) || (in instanceof ItemStack && missing(in))) return;
        smeltingBonus.put(in instanceof ItemStack ? ((ItemStack) in).copy() : in, bonus);
    }

    public static java.util.Map<Object, ItemStack> getSmeltingBonuses() { return smeltingBonus; }

    /** TC4 getSmeltingBonus: bonus for a smelted input (exact item+meta, wildcard meta, then its ore dictionary names); null = none. */
    public static ItemStack getSmeltingBonus(ItemStack in) {
        if (in == null || in.isEmpty()) return null;
        for (java.util.Map.Entry<Object, ItemStack> e : smeltingBonus.entrySet()) {
            if (e.getKey() instanceof ItemStack k && k.getItem() == in.getItem()
                    && (k.getMetadata() == in.getMetadata() || k.getMetadata() == net.minecraftforge.oredict.OreDictionary.WILDCARD_VALUE)) return e.getValue();
        }
        for (int id : net.minecraftforge.oredict.OreDictionary.getOreIDs(in)) {
            ItemStack out = smeltingBonus.get(net.minecraftforge.oredict.OreDictionary.getOreName(id));
            if (out != null) return out;
        }
        return null;
    }

    public static com.electrifiedded.thaumcraft4.api.crafting.ShapedArcaneRecipe addArcaneCraftingRecipe(String research, ItemStack result, AspectList aspects, Object... recipe) {
        if (missing(result) || missing(recipe)) return null;
        com.electrifiedded.thaumcraft4.api.crafting.ShapedArcaneRecipe r = new com.electrifiedded.thaumcraft4.api.crafting.ShapedArcaneRecipe(research, result, aspects, recipe);
        craftingRecipes.add(r);
        return r;
    }

    public static com.electrifiedded.thaumcraft4.api.crafting.ShapelessArcaneRecipe addShapelessArcaneCraftingRecipe(String research, ItemStack result, AspectList aspects, Object... recipe) {
        if (missing(result) || missing(recipe)) return null;
        com.electrifiedded.thaumcraft4.api.crafting.ShapelessArcaneRecipe r = new com.electrifiedded.thaumcraft4.api.crafting.ShapelessArcaneRecipe(research, result, aspects, recipe);
        craftingRecipes.add(r);
        return r;
    }

    public static com.electrifiedded.thaumcraft4.api.crafting.InfusionRecipe addInfusionCraftingRecipe(String research, Object result, int instability, AspectList aspects, ItemStack input, ItemStack[] recipe) {
        if (!(result instanceof ItemStack) && !(result instanceof Object[])) return null;
        if (missing(result) || missing(input) || missing(recipe)) return null;
        com.electrifiedded.thaumcraft4.api.crafting.InfusionRecipe r = new com.electrifiedded.thaumcraft4.api.crafting.InfusionRecipe(research, result, instability, aspects, input, recipe);
        craftingRecipes.add(r);
        return r;
    }

    public static com.electrifiedded.thaumcraft4.api.crafting.InfusionEnchantmentRecipe addInfusionEnchantmentRecipe(String research, net.minecraft.enchantment.Enchantment enchantment, int instability, AspectList aspects, ItemStack[] recipe) {
        if (missing(recipe)) return null;
        com.electrifiedded.thaumcraft4.api.crafting.InfusionEnchantmentRecipe r = new com.electrifiedded.thaumcraft4.api.crafting.InfusionEnchantmentRecipe(research, enchantment, instability, aspects, recipe);
        craftingRecipes.add(r);
        return r;
    }

    public static com.electrifiedded.thaumcraft4.api.crafting.InfusionRecipe getInfusionRecipe(ItemStack res) {
        for (Object r : craftingRecipes)
            if (r instanceof com.electrifiedded.thaumcraft4.api.crafting.InfusionRecipe) {
                Object o = ((com.electrifiedded.thaumcraft4.api.crafting.InfusionRecipe) r).getRecipeOutput();
                if (o instanceof ItemStack && ((ItemStack) o).isItemEqual(res)) return (com.electrifiedded.thaumcraft4.api.crafting.InfusionRecipe) r;
            }
        return null;
    }

    public static com.electrifiedded.thaumcraft4.api.crafting.CrucibleRecipe addCrucibleRecipe(String key, ItemStack result, Object catalyst, AspectList tags) {
        if (missing(result) || missing(catalyst)) return null;
        com.electrifiedded.thaumcraft4.api.crafting.CrucibleRecipe rc = new com.electrifiedded.thaumcraft4.api.crafting.CrucibleRecipe(key, result, catalyst, tags);
        craftingRecipes.add(rc);
        return rc;
    }

    public static com.electrifiedded.thaumcraft4.api.crafting.CrucibleRecipe getCrucibleRecipe(ItemStack stack) {
        for (Object r : craftingRecipes)
            if (r instanceof com.electrifiedded.thaumcraft4.api.crafting.CrucibleRecipe && ((com.electrifiedded.thaumcraft4.api.crafting.CrucibleRecipe) r).getRecipeOutput().isItemEqual(stack))
                return (com.electrifiedded.thaumcraft4.api.crafting.CrucibleRecipe) r;
        return null;
    }

    public static com.electrifiedded.thaumcraft4.api.crafting.CrucibleRecipe getCrucibleRecipeFromHash(int hash) {
        for (Object r : craftingRecipes)
            if (r instanceof com.electrifiedded.thaumcraft4.api.crafting.CrucibleRecipe && ((com.electrifiedded.thaumcraft4.api.crafting.CrucibleRecipe) r).hash == hash)
                return (com.electrifiedded.thaumcraft4.api.crafting.CrucibleRecipe) r;
        return null;
    }

    /** Thaumonomicon page that teaches this item: {researchKey, pageIndex}, only if the player knows that research. */
    public static Object[] getCraftingRecipeKey(net.minecraft.entity.player.EntityPlayer player, ItemStack stack) {
        if (stack == null || stack.isEmpty()) return null;
        List<Integer> key = Arrays.asList(Item.getIdFromItem(stack.getItem()), stack.getMetadata());
        Object[] cached = keyCache.get(key);
        if (cached == null) {
            cached = findRecipeKey(stack);
            keyCache.put(key, cached);
        }
        if (cached == NONE) return null;
        return ThaumcraftApiHelper.isResearchComplete(player, (String) cached[0]) ? cached : null;
    }

    private static Object[] findRecipeKey(ItemStack stack) {
        Object[] found = null;
        for (com.electrifiedded.thaumcraft4.api.research.ResearchCategoryList rcl : com.electrifiedded.thaumcraft4.api.research.ResearchCategories.researchCategories.values())
            for (com.electrifiedded.thaumcraft4.api.research.ResearchItem ri : rcl.research.values()) {
                if (ri.getPages() == null) continue;
                for (int a = 0; a < ri.getPages().length; a++) {
                    com.electrifiedded.thaumcraft4.api.research.ResearchPage page = ri.getPages()[a];
                    if (page.recipe instanceof com.electrifiedded.thaumcraft4.api.crafting.CrucibleRecipe[]) {
                        for (com.electrifiedded.thaumcraft4.api.crafting.CrucibleRecipe cr : (com.electrifiedded.thaumcraft4.api.crafting.CrucibleRecipe[]) page.recipe)
                            if (found == null && cr.getRecipeOutput().isItemEqual(stack)) found = new Object[]{ri.key, a};
                    } else if (page.recipeOutput != null && page.recipeOutput.isItemEqual(stack)) {
                        return new Object[]{ri.key, a};
                    }
                }
            }
        return found == null ? NONE : found;
    }

    // ---------------------------------------------------------------- warp
    public static void addWarpToItem(ItemStack craftresult, int amount) { warpMap.put(Arrays.asList(craftresult.getItem(), craftresult.getMetadata()), amount); }
    public static void addWarpToResearch(String research, int amount) { warpMap.put(research, amount); }

    public static int getWarp(Object in) {
        if (in instanceof ItemStack) {
            Integer w = warpMap.get(Arrays.asList(((ItemStack) in).getItem(), ((ItemStack) in).getMetadata()));
            return w == null ? 0 : w;
        }
        if (in instanceof String) { Integer w = warpMap.get(in); return w == null ? 0 : w; }
        return 0;
    }

    // TC4 ThaumcraftApi tool/armor materials (1.7 reduction order: helmet, chest, legs, boots)
    public static final net.minecraft.item.Item.ToolMaterial toolMatThaumium = net.minecraftforge.common.util.EnumHelper.addToolMaterial("THAUMIUM", 3, 400, 7.0F, 2.0F, 22);
    public static final net.minecraft.item.Item.ToolMaterial toolMatVoid = net.minecraftforge.common.util.EnumHelper.addToolMaterial("VOID", 4, 150, 8.0F, 3.0F, 10);
    public static final net.minecraft.item.Item.ToolMaterial toolMatElemental = net.minecraftforge.common.util.EnumHelper.addToolMaterial("THAUMIUM_ELEMENTAL", 3, 1500, 10.0F, 3.0F, 18);
    public static final net.minecraft.item.ItemArmor.ArmorMaterial armorMatThaumium = com.electrifiedded.archaiclib.legacy.item.LegacyArmor.material("THAUMIUM", "thaumcraft4:thaumium", 25, new int[]{2, 6, 5, 2}, 25);
    public static final net.minecraft.item.ItemArmor.ArmorMaterial armorMatSpecial = com.electrifiedded.archaiclib.legacy.item.LegacyArmor.material("SPECIAL", "thaumcraft4:special", 25, new int[]{1, 3, 2, 1}, 25);
    public static final net.minecraft.item.ItemArmor.ArmorMaterial armorMatThaumiumFortress = com.electrifiedded.archaiclib.legacy.item.LegacyArmor.material("FORTRESS", "thaumcraft4:fortress", 40, new int[]{3, 7, 6, 3}, 25);
    public static final net.minecraft.item.ItemArmor.ArmorMaterial armorMatVoid = com.electrifiedded.archaiclib.legacy.item.LegacyArmor.material("VOID", "thaumcraft4:void", 10, new int[]{3, 7, 6, 3}, 10);
    public static final net.minecraft.item.ItemArmor.ArmorMaterial armorMatVoidFortress = com.electrifiedded.archaiclib.legacy.item.LegacyArmor.material("VOIDFORTRESS", "thaumcraft4:voidfortress", 18, new int[]{4, 8, 7, 4}, 10);
}
