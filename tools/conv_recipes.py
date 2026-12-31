"""Converts decompiled TC4 ConfigRecipes (1.7 MCP source) into config/ConfigRecipes.java of the 1.12 port.
TC4 objects -> ResearchStacks.item/block("field") (AIR until the stage adds them; recipes with an AIR ingredient/output are
skipped by TC4Recipes/ThaumcraftApi guards and appear by themselves after re-running with the object present - no
re-conversion). Usage: conv_recipes.py <src> <dst>"""
import re, sys
src, dst = sys.argv[1], sys.argv[2]
t = open(src, encoding='utf-8').read()
body = t[t.index('public class ConfigRecipes {') + len('public class ConfigRecipes {'):t.rindex('}')]

def sub(pat, rep, flags=0, count_min=1):
    global body
    body, n = re.subn(pat, rep, body, flags=flags)
    assert n >= count_min, ('no match', pat)

# init(): wand + register sorters dropped
sub(r'public static void init\(\) \{.*?\n   \}\n', '''public static void init() {
      basicWand = ResearchStacks.wand("iron", "wood", false);
      initializeSmelting();
      initializeNormalRecipes();
      initializeArcaneRecipes();
      initializeInfusionRecipes();
      initializeInfusionEnchantmentRecipes();
      initializeAlchemyRecipes();
      initializeCompoundRecipes();
   }
''', flags=re.S)
sub(r'static ItemStack basicWand = [^;]*;', 'static ItemStack basicWand = ItemStack.EMPTY;')
sub(r'WandTriggerRegistry\.registerWandBlockTrigger\([^;]*;', '')  # WandTriggers.register() does it
# wand/sceptre recipes: ported with 6.1 classes
sub(r'ItemWandCasting\)basicWand\.getItem\(\)\)\.set\w+\([^;]*;', 'ItemWandCasting) basicWand.getItem()).isStaff(basicWand);', count_min=0)
sub(r'ArcaneWandRecipe wr = new ArcaneWandRecipe\(\);', 'IArcaneRecipe wr = new ArcaneWandRecipes.Wand();')
sub(r'ArcaneSceptreRecipe sr = new ArcaneSceptreRecipe\(\);', 'IArcaneRecipe sr = new ArcaneWandRecipes.Sceptre();')
sub(r'TC4Recipes\.add\(new Recipes(Void)?RobeArmorDyes\(\)\);', '// robe dyes: stage 10.2', count_min=0)
sub(r'GameRegistry\.addRecipe\(new Recipes(Void)?RobeArmorDyes\(\)\);', '// robe dyes: stage 10.2', count_min=0)
sub(r'InfusionRunicAugmentRecipe ra = new InfusionRunicAugmentRecipe\(\);\s*ThaumcraftApi\.getCraftingRecipes\(\)\.add\(ra\);', '// runic augment infusion: stage 7.3')
sub(r'Enchantment\.enchantmentsList\[ThaumcraftApi\.enchantRepair\]', 'TC4Enchantments.REPAIR')
sub(r'Enchantment\.enchantmentsList\[ThaumcraftApi\.enchantHaste\]', 'TC4Enchantments.HASTE')
sub(r'(?<![A-Za-z.])Config\.(wardedStone|allowMirrors)', r'TC4Config.\1')
sub(r'(?<![A-Za-z.])Enchantment\.([a-z]\w*)\b(?!\()', lambda m: 'net.minecraft.init.Enchantments.' + re.sub(r'([A-Z])', r'_\1', m.group(1)).upper(), count_min=0)
sub(r'\(\(IEssentiaContainerItem\)\w+\.getItem\(\)\)\.setAspects\(', 'TC4Recipes.setEssentia(', count_min=1)
sub(r'\.stackTagCompound\.', '.getTagCompound().')
sub(r'ConfigItems\.([a-z]\w*)', r'ResearchStacks.item("\1")')
sub(r'ConfigBlocks\.([a-z]\w*)', r'ResearchStacks.block("\1")')
sub(r'(?<![A-Za-z.])Blocks\.([a-z_0-9]+)\b', r'LegacyItems17.block("\1")')
sub(r'(?<![A-Za-z.])Items\.([a-z_0-9]+)\b', r'LegacyItems17.item("\1")')
sub(r'Config\.found(\w+?)(Ingot|Ore)\b', lambda m: 'ResearchStacks.found("%s%s")' % (m.group(2).lower(), m.group(1)))
sub(r'CraftingManager\.getInstance\(\)\s*\.addRecipe\(', 'TC4Recipes.shaped(')
sub(r'GameRegistry\.addShapedRecipe\(', 'TC4Recipes.shaped(')
sub(r'GameRegistry\.addRecipe\(', 'TC4Recipes.add(', count_min=0)
sub(r'GameRegistry\.addShapelessRecipe\(', 'TC4Recipes.shapeless(')
sub(r'GameRegistry\.addSmelting\(', 'TC4Recipes.smelting(')
sub(r'FurnaceRecipes\.instance\(\)\s*\.addSmeltingRecipe\(', 'TC4Recipes.smelting(')
sub(r'IRecipe rec = new ShapedOreRecipe\(res, params\);\s*CraftingManager\.getInstance\(\)\.getRecipeList\(\)\.add\(rec\);\s*return rec;', 'return TC4Recipes.shaped(res, params);', flags=re.S)
sub(r'IRecipe rec = new ShapelessOreRecipe\(res, params\);\s*CraftingManager\.getInstance\(\)\.getRecipeList\(\)\.add\(rec\);\s*return rec;', 'return TC4Recipes.shapeless(res, params);', flags=re.S)
sub(r'IRecipe rec = new ShapelessNBTOreRecipe\(res, params\);\s*CraftingManager\.getInstance\(\)\.getRecipeList\(\)\.add\(rec\);\s*return rec;', 'return TC4Recipes.shapelessNbt(res, params);', flags=re.S)
# TC4 iron nugget (itemNugget meta 0) -> vanilla iron nugget; its ingot <-> nugget recipes exist in vanilla
sub(r'\n[^\n]*ResearchStacks\.item\("itemNugget"\), 9, 0\)[^\n]*', '')
sub(r'\n[^\n]*LegacyItems17\.item\("iron_ingot"\)\), new Object\[\]\{"###", "###", "###", \'#\', new ItemStack\(ResearchStacks\.item\("itemNugget"\), 1, 0\)\}[^\n]*', '')
sub(r'ResearchStacks\.item\("itemNugget"\), (\d+), 0\)', r'LegacyItems17.item("iron_nugget"), \1, 0)', count_min=3)
hdr = '''package com.electrifiedded.thaumcraft4.config;

import com.electrifiedded.archaiclib.legacy.item.LegacyItems17;
import com.electrifiedded.thaumcraft4.api.ThaumcraftApi;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.api.aspects.IEssentiaContainerItem;
import com.electrifiedded.thaumcraft4.api.crafting.IArcaneRecipe;
import com.electrifiedded.thaumcraft4.crafting.ArcaneWandRecipes;
import com.electrifiedded.thaumcraft4.api.wands.WandCap;
import com.electrifiedded.thaumcraft4.api.wands.WandRod;
import com.electrifiedded.thaumcraft4.enchantment.TC4Enchantments;
import com.electrifiedded.thaumcraft4.crafting.TC4Recipes;
import com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting;
import com.electrifiedded.thaumcraft4.research.ResearchStacks;
import java.util.Arrays;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagInt;

/** All TC4 recipes (GENERATED by tools/conv_recipes.py from the 1.7 ConfigRecipes; do not edit by hand). */
@SuppressWarnings({"rawtypes", "unchecked", "unused"})
public class ConfigRecipes {'''
open(dst, 'w', encoding='utf-8').write(hdr + body + '}\n')
print('arcane', body.count('addArcaneCraftingRecipe'), 'infusion', body.count('addInfusionCraftingRecipe'))
