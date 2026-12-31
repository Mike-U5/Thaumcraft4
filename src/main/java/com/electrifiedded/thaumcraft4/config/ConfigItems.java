package com.electrifiedded.thaumcraft4.config;

import com.electrifiedded.archaiclib.legacy.registry.LegacyGameRegistry;
import com.electrifiedded.thaumcraft4.items.ItemNugget;
import com.electrifiedded.thaumcraft4.items.ItemNuggetEdible;
import com.electrifiedded.thaumcraft4.items.ItemResource;
import com.electrifiedded.thaumcraft4.items.ItemShard;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.wands.StaffRod;
import com.electrifiedded.thaumcraft4.api.wands.WandCap;
import com.electrifiedded.thaumcraft4.api.wands.WandRod;
import com.electrifiedded.thaumcraft4.items.wands.ItemWandCap;
import com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting;
import com.electrifiedded.thaumcraft4.items.wands.ItemWandRod;
import com.electrifiedded.thaumcraft4.items.wands.WandRodPrimalOnUpdate;
import com.electrifiedded.thaumcraft4.research.ResearchStacks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import java.util.Arrays;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/** TC4 ConfigItems: same field and registry names (lower-cased by 1.12), registered in preInit. */
public class ConfigItems {
    public static Item itemResource;
    public static Item itemShard;
    public static Item itemCrystalEssence;
    public static Item itemNugget;
    public static Item itemNuggetChicken;
    public static Item itemNuggetBeef;
    public static Item itemNuggetPork;
    public static Item itemNuggetFish;
    public static Item itemManaBean;
    public static Item itemThaumometer;
    public static Item itemLootbag;
    public static Item itemArcaneDoor;
    public static Item itemThaumonomicon;
    public static Item itemResearchNotes;
    public static Item itemInkwell, itemHandMirror;
    public static Item itemJarFilled, itemJarNode;
    public static Item itemWandCasting;
    public static Item itemWandCap;
    public static Item itemWandRod;
    public static Item itemFocusFire, itemFocusFrost, itemFocusPech, itemFocusPrimal, itemFocusShock, itemFocusHellbat, itemFocusExcavation, itemFocusPortableHole, itemFocusTrade, itemFocusWarding;
    public static Item itemWispEssence;
    public static Item itemEssence;
    public static Item itemZombieBrain;
    public static Item itemKey, itemResonator, itemSanityChecker, itemCompassStone, itemPrimalArrow, itemBucketDeath, itemBathSalts, itemSanitySoap, itemTripleMeatTreat;
    public static Item itemGolemPlacer, itemGolemBell, itemGolemDecoration, itemGolemCore, itemGolemUpgrade, itemTrunkSpawner;
    public static Item itemBottleTaint;
    public static Item itemEldritchObject;
    public static Item itemBaubleBlanks, itemAmuletVis, itemAmuletRunic, itemRingRunic, itemGirdleRunic, itemGirdleHover, itemFocusPouch;

    // stage 10.1/10.2 tools and armor
    public static Item itemGoggles, itemHelmetThaumium, itemChestThaumium, itemLegsThaumium, itemBootsThaumium, itemShovelThaumium, itemPickThaumium, itemAxeThaumium, itemSwordThaumium, itemHoeThaumium, itemBootsTraveller, itemHoverHarness, itemSwordElemental, itemShovelElemental, itemPickElemental, itemAxeElemental, itemHoeElemental, itemChestRobe, itemLegsRobe, itemBootsRobe, itemBowBone, itemHelmetFortress, itemChestFortress, itemLegsFortress, itemHelmetVoid, itemChestVoid, itemLegsVoid, itemBootsVoid, itemShovelVoid, itemPickVoid, itemAxeVoid, itemSwordVoid, itemHoeVoid, itemHelmetVoidRobe, itemChestVoidRobe, itemLegsVoidRobe, itemHelmetCultistRobe, itemChestCultistRobe, itemLegsCultistRobe, itemBootsCultist, itemHelmetCultistPlate, itemChestCultistPlate, itemLegsCultistPlate, itemHelmetCultistLeaderPlate, itemChestCultistLeaderPlate, itemLegsCultistLeaderPlate, itemSwordCrimson, itemPrimalCrusher;

    public static WandCap WAND_CAP_IRON, WAND_CAP_COPPER, WAND_CAP_GOLD, WAND_CAP_SILVER, WAND_CAP_THAUMIUM, WAND_CAP_VOID;
    public static WandRod WAND_ROD_WOOD, WAND_ROD_GREATWOOD, WAND_ROD_OBSIDIAN, WAND_ROD_BLAZE, WAND_ROD_ICE, WAND_ROD_QUARTZ,
            WAND_ROD_BONE, WAND_ROD_REED, WAND_ROD_SILVERWOOD;
    public static StaffRod STAFF_ROD_GREATWOOD, STAFF_ROD_OBSIDIAN, STAFF_ROD_BLAZE, STAFF_ROD_ICE, STAFF_ROD_QUARTZ, STAFF_ROD_BONE,
            STAFF_ROD_REED, STAFF_ROD_SILVERWOOD, STAFF_ROD_PRIMAL;

    public static void init() {
        itemEldritchObject = reg(new com.electrifiedded.thaumcraft4.items.ItemEldritchObject().setTranslationKey("ItemEldritchObject"), "ItemEldritchObject");
        itemResource = reg(new ItemResource().setTranslationKey("ItemResource"), "ItemResource");
        itemCrystalEssence = reg(new com.electrifiedded.thaumcraft4.items.ItemCrystalEssence().setTranslationKey("ItemCrystalEssence"), "ItemCrystalEssence");
        itemShard = reg(new ItemShard().setTranslationKey("ItemShard"), "ItemShard");
        itemNugget = reg(new ItemNugget().setTranslationKey("ItemNugget"), "ItemNugget");
        itemNuggetChicken = reg(new ItemNuggetEdible("nuggetchicken").setTranslationKey("ItemNuggetChicken"), "ItemNuggetChicken");
        itemNuggetBeef = reg(new ItemNuggetEdible("nuggetbeef").setTranslationKey("ItemNuggetBeef"), "ItemNuggetBeef");
        itemNuggetPork = reg(new ItemNuggetEdible("nuggetpork").setTranslationKey("ItemNuggetPork"), "ItemNuggetPork");
        itemNuggetFish = reg(new ItemNuggetEdible("nuggetfish").setTranslationKey("ItemNuggetFish"), "ItemNuggetFish");
        itemManaBean = reg(new com.electrifiedded.thaumcraft4.items.ItemManaBean().setTranslationKey("ItemManaBean"), "ItemManaBean");
        itemThaumometer = reg(new com.electrifiedded.thaumcraft4.items.ItemThaumometer().setTranslationKey("ItemThaumometer"), "ItemThaumometer");
        itemArcaneDoor = reg(new com.electrifiedded.thaumcraft4.items.ItemArcaneDoor((com.electrifiedded.thaumcraft4.blocks.BlockArcaneDoor) ConfigBlocks.blockArcaneDoor).setTranslationKey("ItemArcaneDoor"), "ItemArcaneDoor");
        itemLootbag = reg(new com.electrifiedded.thaumcraft4.items.ItemLootBag().setTranslationKey("ItemLootBag"), "ItemLootBag");
        itemThaumonomicon = reg(new com.electrifiedded.thaumcraft4.items.ItemThaumonomicon().setTranslationKey("ItemThaumonomicon"), "ItemThaumonomicon");
        itemResearchNotes = reg(new com.electrifiedded.thaumcraft4.items.ItemResearchNotes().setTranslationKey("ItemResearchNotes"), "ItemResearchNotes");
        itemHandMirror = reg(new com.electrifiedded.thaumcraft4.items.ItemHandMirror().setTranslationKey("HandMirror"), "HandMirror");
        itemInkwell = reg(new com.electrifiedded.thaumcraft4.items.ItemInkwell().setTranslationKey("ItemInkwell"), "ItemInkwell");
        itemJarFilled = reg(new com.electrifiedded.thaumcraft4.items.ItemJarFilled().setTranslationKey("ItemJarFilled"), "ItemJarFilled");
        itemJarNode = reg(new com.electrifiedded.thaumcraft4.items.ItemJarNode().setTranslationKey("BlockJarNodeItem"), "BlockJarNodeItem");
        itemWandCasting = reg(new ItemWandCasting().setTranslationKey("WandCasting"), "WandCasting");
        itemWandCap = reg(new ItemWandCap().setTranslationKey("WandCap"), "WandCap");
        itemWandRod = reg(new ItemWandRod().setTranslationKey("WandRod"), "WandRod");
        itemWispEssence = reg(new com.electrifiedded.thaumcraft4.items.ItemWispEssence().setTranslationKey("ItemWispEssence"), "ItemWispEssence");
        itemEssence = reg(new com.electrifiedded.thaumcraft4.items.ItemEssence().setTranslationKey("ItemEssence"), "ItemEssence");
        itemZombieBrain = reg(new com.electrifiedded.thaumcraft4.items.ItemZombieBrain().setTranslationKey("ItemZombieBrain"), "ItemZombieBrain");
        itemBathSalts = reg(new com.electrifiedded.thaumcraft4.items.ItemBathSalts().setTranslationKey("ItemBathSalts"), "ItemBathSalts");
        itemSanitySoap = reg(new com.electrifiedded.thaumcraft4.items.ItemSanitySoap().setTranslationKey("ItemSanitySoap"), "ItemSanitySoap");
        itemTripleMeatTreat = reg(new com.electrifiedded.thaumcraft4.items.ItemTripleMeatTreat().setTranslationKey("TripleMeatTreat"), "TripleMeatTreat");
        itemTrunkSpawner = reg(new com.electrifiedded.thaumcraft4.entities.golems.ItemTrunkSpawner().setTranslationKey("TrunkSpawner"), "TrunkSpawner");
        itemGolemPlacer = reg(new com.electrifiedded.thaumcraft4.entities.golems.ItemGolemPlacer().setTranslationKey("ItemGolemPlacer"), "ItemGolemPlacer");
        itemGolemCore = reg(new com.electrifiedded.thaumcraft4.entities.golems.ItemGolemCore().setTranslationKey("ItemGolemCore"), "ItemGolemCore");
        itemGolemUpgrade = reg(new com.electrifiedded.thaumcraft4.entities.golems.ItemGolemUpgrade().setTranslationKey("ItemGolemUpgrade"), "ItemGolemUpgrade");
        itemGolemBell = reg(new com.electrifiedded.thaumcraft4.entities.golems.ItemGolemBell().setTranslationKey("GolemBell"), "GolemBell");
        itemGolemDecoration = reg(new com.electrifiedded.thaumcraft4.entities.golems.ItemGolemDecoration().setTranslationKey("ItemGolemDecoration"), "ItemGolemDecoration");
        itemBottleTaint = reg(new com.electrifiedded.thaumcraft4.items.ItemBottleTaint().setTranslationKey("ItemBottleTaint"), "ItemBottleTaint");
        itemKey = reg(new com.electrifiedded.thaumcraft4.items.ItemKey().setTranslationKey("ArcaneDoorKey"), "ArcaneDoorKey");
        itemResonator = reg(new com.electrifiedded.thaumcraft4.items.ItemResonator().setTranslationKey("ItemResonator"), "ItemResonator");
        itemSanityChecker = reg(new com.electrifiedded.thaumcraft4.items.ItemSanityChecker().setTranslationKey("ItemSanityChecker"), "ItemSanityChecker");
        itemCompassStone = reg(new com.electrifiedded.thaumcraft4.items.ItemCompassStone().setTranslationKey("ItemCompassStone"), "ItemCompassStone");
        itemPrimalArrow = reg(new com.electrifiedded.thaumcraft4.items.ItemPrimalArrow().setTranslationKey("ItemPrimalArrow"), "PrimalArrow");
        itemBucketDeath = reg(new com.electrifiedded.thaumcraft4.items.ItemBucketDeath().setTranslationKey("ItemBucketDeath"), "ItemBucketDeath");
        initWands();
        itemFocusFire = reg(new com.electrifiedded.thaumcraft4.items.wands.foci.ItemFocusFire().setTranslationKey("FocusFire"), "FocusFire");
        itemFocusFrost = reg(new com.electrifiedded.thaumcraft4.items.wands.foci.ItemFocusFrost().setTranslationKey("FocusFrost"), "FocusFrost");
        itemFocusPech = reg(new com.electrifiedded.thaumcraft4.items.wands.foci.ItemFocusPech().setTranslationKey("FocusPech"), "FocusPech");
        itemFocusPrimal = reg(new com.electrifiedded.thaumcraft4.items.wands.foci.ItemFocusPrimal().setTranslationKey("FocusPrimal"), "FocusPrimal");
        itemFocusShock = reg(new com.electrifiedded.thaumcraft4.items.wands.foci.ItemFocusShock().setTranslationKey("FocusShock"), "FocusShock");
        itemFocusHellbat = reg(new com.electrifiedded.thaumcraft4.items.wands.foci.ItemFocusHellbat().setTranslationKey("FocusHellbat"), "FocusHellbat");
        itemFocusExcavation = reg(new com.electrifiedded.thaumcraft4.items.wands.foci.ItemFocusExcavation().setTranslationKey("FocusExcavation"), "FocusExcavation");
        itemFocusPortableHole = reg(new com.electrifiedded.thaumcraft4.items.wands.foci.ItemFocusPortableHole().setTranslationKey("FocusPortableHole"), "FocusPortableHole");
        itemFocusTrade = reg(new com.electrifiedded.thaumcraft4.items.wands.foci.ItemFocusTrade().setTranslationKey("FocusTrade"), "FocusTrade");
        itemFocusWarding = reg(new com.electrifiedded.thaumcraft4.items.wands.foci.ItemFocusWarding().setTranslationKey("FocusWarding"), "FocusWarding");
        initBaubles();
        initGear();
    }

    /** TC4 ConfigItems baubles (10.3/10.4) + runic augmentation hooks. */
    private static void initBaubles() {
        itemBaubleBlanks = reg(new com.electrifiedded.thaumcraft4.items.baubles.ItemBaubleBlanks().setTranslationKey("ItemBaubleBlanks"), "ItemBaubleBlanks");
        itemAmuletVis = reg(new com.electrifiedded.thaumcraft4.items.baubles.ItemAmuletVis().setTranslationKey("ItemAmuletVis"), "ItemAmuletVis");
        itemAmuletRunic = reg(new com.electrifiedded.thaumcraft4.items.baubles.ItemAmuletRunic().setTranslationKey("ItemAmuletRunic"), "ItemAmuletRunic");
        itemRingRunic = reg(new com.electrifiedded.thaumcraft4.items.baubles.ItemRingRunic().setTranslationKey("ItemRingRunic"), "ItemRingRunic");
        itemGirdleRunic = reg(new com.electrifiedded.thaumcraft4.items.baubles.ItemGirdleRunic().setTranslationKey("ItemGirdleRunic"), "ItemGirdleRunic");
        itemGirdleHover = reg(new com.electrifiedded.thaumcraft4.items.baubles.ItemGirdleHover().setTranslationKey("ItemGirdleHover"), "ItemGirdleHover");
        itemFocusPouch = reg(new com.electrifiedded.thaumcraft4.items.baubles.ItemFocusPouch().setTranslationKey("FocusPouch"), "FocusPouch");
        com.electrifiedded.thaumcraft4.items.wands.WandManager.pouchSource = com.electrifiedded.thaumcraft4.items.baubles.ItemFocusPouch.SOURCE;
        com.electrifiedded.thaumcraft4.items.baubles.ItemAmuletVis.hook();
    }

    /** TC4 ConfigItems tools + armor (same unlocalized/registry names). */
    private static void initGear() {
        itemGoggles = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemGoggles(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.armorMatSpecial, 4, 0).setTranslationKey("ItemGoggles"), "ItemGoggles");
        itemHelmetThaumium = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemThaumiumArmor(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.armorMatThaumium, 2, 0).setTranslationKey("ItemHelmetThaumium"), "ItemHelmetThaumium");
        itemChestThaumium = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemThaumiumArmor(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.armorMatThaumium, 2, 1).setTranslationKey("ItemChestplateThaumium"), "ItemChestplateThaumium");
        itemLegsThaumium = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemThaumiumArmor(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.armorMatThaumium, 2, 2).setTranslationKey("ItemLeggingsThaumium"), "ItemLeggingsThaumium");
        itemBootsThaumium = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemThaumiumArmor(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.armorMatThaumium, 2, 3).setTranslationKey("ItemBootsThaumium"), "ItemBootsThaumium");
        itemShovelThaumium = reg(new com.electrifiedded.thaumcraft4.items.equipment.ItemThaumiumShovel(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.toolMatThaumium).setTranslationKey("ItemShovelThaumium"), "ItemShovelThaumium");
        itemPickThaumium = reg(new com.electrifiedded.thaumcraft4.items.equipment.ItemThaumiumPickaxe(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.toolMatThaumium).setTranslationKey("ItemPickThaumium"), "ItemPickThaumium");
        itemAxeThaumium = reg(new com.electrifiedded.thaumcraft4.items.equipment.ItemThaumiumAxe(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.toolMatThaumium).setTranslationKey("ItemAxeThaumium"), "ItemAxeThaumium");
        itemSwordThaumium = reg(new com.electrifiedded.thaumcraft4.items.equipment.ItemThaumiumSword(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.toolMatThaumium).setTranslationKey("ItemSwordThaumium"), "ItemSwordThaumium");
        itemHoeThaumium = reg(new com.electrifiedded.thaumcraft4.items.equipment.ItemThaumiumHoe(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.toolMatThaumium).setTranslationKey("ItemHoeThaumium"), "ItemHoeThaumium");
        itemBootsTraveller = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemBootsTraveller(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.armorMatSpecial, 4, 3).setTranslationKey("BootsTraveller"), "BootsTraveller");
        itemHoverHarness = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemHoverHarness(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.armorMatSpecial, 1, 1).setTranslationKey("HoverHarness"), "HoverHarness");
        com.electrifiedded.thaumcraft4.enchantment.TC4Enchantments.hasteExtra = st -> st.getItem() == itemHoverHarness;
        itemSwordElemental = reg(new com.electrifiedded.thaumcraft4.items.equipment.ItemElementalSword(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.toolMatElemental).setTranslationKey("ItemSwordElemental"), "ItemSwordElemental");
        itemShovelElemental = reg(new com.electrifiedded.thaumcraft4.items.equipment.ItemElementalShovel(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.toolMatElemental).setTranslationKey("ItemShovelElemental"), "ItemShovelElemental");
        itemPickElemental = reg(new com.electrifiedded.thaumcraft4.items.equipment.ItemElementalPickaxe(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.toolMatElemental).setTranslationKey("ItemPickaxeElemental"), "ItemPickaxeElemental");
        itemAxeElemental = reg(new com.electrifiedded.thaumcraft4.items.equipment.ItemElementalAxe(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.toolMatElemental).setTranslationKey("ItemAxeElemental"), "ItemAxeElemental");
        itemHoeElemental = reg(new com.electrifiedded.thaumcraft4.items.equipment.ItemElementalHoe(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.toolMatElemental).setTranslationKey("ItemHoeElemental"), "ItemHoeElemental");
        itemChestRobe = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemRobeArmor(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.armorMatSpecial, 1, 1).setTranslationKey("ItemChestplateRobe"), "ItemChestplateRobe");
        itemLegsRobe = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemRobeArmor(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.armorMatSpecial, 2, 2).setTranslationKey("ItemLeggingsRobe"), "ItemLeggingsRobe");
        itemBootsRobe = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemRobeArmor(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.armorMatSpecial, 1, 3).setTranslationKey("ItemBootsRobe"), "ItemBootsRobe");
        itemBowBone = reg(new com.electrifiedded.thaumcraft4.items.equipment.ItemBowBone().setTranslationKey("ItemBowBone"), "ItemBowBone");
        itemHelmetFortress = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemFortressArmor(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.armorMatThaumiumFortress, 4, 0).setTranslationKey("ItemHelmetFortress"), "ItemHelmetFortress");
        itemChestFortress = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemFortressArmor(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.armorMatThaumiumFortress, 4, 1).setTranslationKey("ItemChestplateFortress"), "ItemChestplateFortress");
        itemLegsFortress = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemFortressArmor(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.armorMatThaumiumFortress, 4, 2).setTranslationKey("ItemLeggingsFortress"), "ItemLeggingsFortress");
        itemHelmetVoid = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemVoidArmor(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.armorMatVoid, 2, 0).setTranslationKey("ItemHelmetVoid"), "ItemHelmetVoid");
        itemChestVoid = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemVoidArmor(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.armorMatVoid, 2, 1).setTranslationKey("ItemChestplateVoid"), "ItemChestplateVoid");
        itemLegsVoid = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemVoidArmor(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.armorMatVoid, 2, 2).setTranslationKey("ItemLeggingsVoid"), "ItemLeggingsVoid");
        itemBootsVoid = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemVoidArmor(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.armorMatVoid, 2, 3).setTranslationKey("ItemBootsVoid"), "ItemBootsVoid");
        itemShovelVoid = reg(new com.electrifiedded.thaumcraft4.items.equipment.ItemVoidShovel(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.toolMatVoid).setTranslationKey("ItemShovelVoid"), "ItemShovelVoid");
        itemPickVoid = reg(new com.electrifiedded.thaumcraft4.items.equipment.ItemVoidPickaxe(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.toolMatVoid).setTranslationKey("ItemPickVoid"), "ItemPickVoid");
        itemAxeVoid = reg(new com.electrifiedded.thaumcraft4.items.equipment.ItemVoidAxe(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.toolMatVoid).setTranslationKey("ItemAxeVoid"), "ItemAxeVoid");
        itemSwordVoid = reg(new com.electrifiedded.thaumcraft4.items.equipment.ItemVoidSword(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.toolMatVoid).setTranslationKey("ItemSwordVoid"), "ItemSwordVoid");
        itemHoeVoid = reg(new com.electrifiedded.thaumcraft4.items.equipment.ItemVoidHoe(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.toolMatVoid).setTranslationKey("ItemHoeVoid"), "ItemHoeVoid");
        itemHelmetVoidRobe = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemVoidRobeArmor(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.armorMatVoid, 4, 0).setTranslationKey("ItemHelmetVoidRobe"), "ItemHelmetVoidFortress");
        itemChestVoidRobe = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemVoidRobeArmor(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.armorMatVoid, 4, 1).setTranslationKey("ItemChestplateVoidRobe"), "ItemChestplateVoidFortress");
        itemLegsVoidRobe = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemVoidRobeArmor(com.electrifiedded.thaumcraft4.api.ThaumcraftApi.armorMatVoid, 4, 2).setTranslationKey("ItemLeggingsVoidRobe"), "ItemLeggingsVoidFortress");
        itemHelmetCultistRobe = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemCultistArmor(com.electrifiedded.thaumcraft4.items.armor.ItemCultistArmor.Kind.ROBE, net.minecraft.item.ItemArmor.ArmorMaterial.IRON, 4, 0).setTranslationKey("ItemHelmetCultistRobe"), "ItemHelmetCultistRobe");
        itemChestCultistRobe = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemCultistArmor(com.electrifiedded.thaumcraft4.items.armor.ItemCultistArmor.Kind.ROBE, net.minecraft.item.ItemArmor.ArmorMaterial.IRON, 4, 1).setTranslationKey("ItemChestplateCultistRobe"), "ItemChestplateCultistRobe");
        itemLegsCultistRobe = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemCultistArmor(com.electrifiedded.thaumcraft4.items.armor.ItemCultistArmor.Kind.ROBE, net.minecraft.item.ItemArmor.ArmorMaterial.IRON, 4, 2).setTranslationKey("ItemLeggingsCultistRobe"), "ItemLeggingsCultistRobe");
        itemBootsCultist = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemCultistArmor(com.electrifiedded.thaumcraft4.items.armor.ItemCultistArmor.Kind.BOOTS, net.minecraft.item.ItemArmor.ArmorMaterial.IRON, 4, 3).setTranslationKey("ItemBootsCultist"), "ItemBootsCultist");
        itemHelmetCultistPlate = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemCultistArmor(com.electrifiedded.thaumcraft4.items.armor.ItemCultistArmor.Kind.PLATE, net.minecraft.item.ItemArmor.ArmorMaterial.IRON, 4, 0).setTranslationKey("ItemHelmetCultistPlate"), "ItemHelmetCultistPlate");
        itemChestCultistPlate = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemCultistArmor(com.electrifiedded.thaumcraft4.items.armor.ItemCultistArmor.Kind.PLATE, net.minecraft.item.ItemArmor.ArmorMaterial.IRON, 4, 1).setTranslationKey("ItemChestplateCultistPlate"), "ItemChestplateCultistPlate");
        itemLegsCultistPlate = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemCultistArmor(com.electrifiedded.thaumcraft4.items.armor.ItemCultistArmor.Kind.PLATE, net.minecraft.item.ItemArmor.ArmorMaterial.IRON, 4, 2).setTranslationKey("ItemLeggingsCultistPlate"), "ItemLeggingsCultistPlate");
        itemHelmetCultistLeaderPlate = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemCultistArmor(com.electrifiedded.thaumcraft4.items.armor.ItemCultistArmor.Kind.LEADER, com.electrifiedded.thaumcraft4.api.ThaumcraftApi.armorMatThaumiumFortress, 4, 0).setTranslationKey("ItemHelmetCultistLeaderPlate"), "ItemHelmetCultistLeaderPlate");
        itemChestCultistLeaderPlate = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemCultistArmor(com.electrifiedded.thaumcraft4.items.armor.ItemCultistArmor.Kind.LEADER, com.electrifiedded.thaumcraft4.api.ThaumcraftApi.armorMatThaumiumFortress, 4, 1).setTranslationKey("ItemChestplateCultistLeaderPlate"), "ItemChestplateCultistLeaderPlate");
        itemLegsCultistLeaderPlate = reg(new com.electrifiedded.thaumcraft4.items.armor.ItemCultistArmor(com.electrifiedded.thaumcraft4.items.armor.ItemCultistArmor.Kind.LEADER, com.electrifiedded.thaumcraft4.api.ThaumcraftApi.armorMatThaumiumFortress, 4, 2).setTranslationKey("ItemLeggingsCultistLeaderPlate"), "ItemLeggingsCultistLeaderPlate");
        itemSwordCrimson = reg(new com.electrifiedded.thaumcraft4.items.equipment.ItemCrimsonSword().setTranslationKey("ItemSwordCrimson"), "ItemSwordCrimson");
        itemPrimalCrusher = reg(new com.electrifiedded.thaumcraft4.items.equipment.ItemPrimalCrusher(com.electrifiedded.thaumcraft4.items.equipment.ItemPrimalCrusher.material).setTranslationKey("ItemPrimalCrusher"), "ItemPrimalCrusher");
    }

    /** TC4 ConfigItems wand caps/rods (copper/silver caps only when the ingot exists: {@link #postInit()}). */
    private static void initWands() {
        WAND_CAP_IRON = new WandCap("iron", 1.1F, new ItemStack(itemWandCap, 1, 0), 1);
        WAND_CAP_GOLD = new WandCap("gold", 1.0F, new ItemStack(itemWandCap, 1, 1), 3);
        WAND_CAP_THAUMIUM = new WandCap("thaumium", 0.9F, new ItemStack(itemWandCap, 1, 2), 6);
        WAND_CAP_VOID = new WandCap("void", 0.8F, new ItemStack(itemWandCap, 1, 7), 9);
        WAND_ROD_WOOD = new WandRod("wood", 25, new ItemStack(Items.STICK), 1);
        WAND_ROD_GREATWOOD = new WandRod("greatwood", 50, new ItemStack(itemWandRod, 1, 0), 3);
        WAND_ROD_OBSIDIAN = new WandRod("obsidian", 75, new ItemStack(itemWandRod, 1, 1), 6, new WandRodPrimalOnUpdate(Aspect.EARTH));
        WAND_ROD_BLAZE = new WandRod("blaze", 75, new ItemStack(itemWandRod, 1, 6), 6, new WandRodPrimalOnUpdate(Aspect.FIRE));
        WAND_ROD_ICE = new WandRod("ice", 75, new ItemStack(itemWandRod, 1, 3), 6, new WandRodPrimalOnUpdate(Aspect.WATER));
        WAND_ROD_QUARTZ = new WandRod("quartz", 75, new ItemStack(itemWandRod, 1, 4), 6, new WandRodPrimalOnUpdate(Aspect.ORDER));
        WAND_ROD_BONE = new WandRod("bone", 75, new ItemStack(itemWandRod, 1, 7), 6, new WandRodPrimalOnUpdate(Aspect.ENTROPY));
        WAND_ROD_REED = new WandRod("reed", 75, new ItemStack(itemWandRod, 1, 5), 6, new WandRodPrimalOnUpdate(Aspect.AIR));
        WAND_ROD_SILVERWOOD = new WandRod("silverwood", 100, new ItemStack(itemWandRod, 1, 2), 9);
        WAND_ROD_BLAZE.setGlowing(true);
        STAFF_ROD_GREATWOOD = new StaffRod("greatwood", 125, new ItemStack(itemWandRod, 1, 50), 8);
        STAFF_ROD_OBSIDIAN = new StaffRod("obsidian", 175, new ItemStack(itemWandRod, 1, 51), 14, new WandRodPrimalOnUpdate(Aspect.EARTH));
        STAFF_ROD_BLAZE = new StaffRod("blaze", 175, new ItemStack(itemWandRod, 1, 56), 14, new WandRodPrimalOnUpdate(Aspect.FIRE));
        STAFF_ROD_ICE = new StaffRod("ice", 175, new ItemStack(itemWandRod, 1, 53), 14, new WandRodPrimalOnUpdate(Aspect.WATER));
        STAFF_ROD_QUARTZ = new StaffRod("quartz", 175, new ItemStack(itemWandRod, 1, 54), 14, new WandRodPrimalOnUpdate(Aspect.ORDER));
        STAFF_ROD_BONE = new StaffRod("bone", 175, new ItemStack(itemWandRod, 1, 57), 14, new WandRodPrimalOnUpdate(Aspect.ENTROPY));
        STAFF_ROD_REED = new StaffRod("reed", 175, new ItemStack(itemWandRod, 1, 55), 14, new WandRodPrimalOnUpdate(Aspect.AIR));
        STAFF_ROD_SILVERWOOD = new StaffRod("silverwood", 250, new ItemStack(itemWandRod, 1, 52), 24);
        STAFF_ROD_PRIMAL = new StaffRod("primal", 250, new ItemStack(itemWandRod, 1, 100), 32, new WandRodPrimalOnUpdate());
        STAFF_ROD_PRIMAL.setRunes(true);
        STAFF_ROD_BLAZE.setGlowing(true);
    }

    /** TC4 ConfigItems.postInit: copper/silver caps exist only if another mod adds the ingot. Before ConfigResearch.init. */
    public static void postInit() {
        if (WAND_CAP_COPPER == null && ResearchStacks.found("ingotCopper"))
            WAND_CAP_COPPER = new WandCap("copper", 1.1F, Arrays.asList(Aspect.ORDER, Aspect.ENTROPY), 1.0F, new ItemStack(itemWandCap, 1, 3), 2);
        if (WAND_CAP_SILVER == null && ResearchStacks.found("ingotSilver"))
            WAND_CAP_SILVER = new WandCap("silver", 1.0F, Arrays.asList(Aspect.AIR, Aspect.EARTH, Aspect.FIRE, Aspect.WATER), 0.95F,
                    new ItemStack(itemWandCap, 1, 4), 4);
    }

    private static Item reg(Item item, String name) {
        return LegacyGameRegistry.registerItem(item, name);
    }

    /** TC4 ConfigItems ore dictionary block (entries for objects of later stages are added with them). */
    public static void registerOres() {
        String[] infused = {"Air", "Fire", "Water", "Earth", "Order", "Entropy"};
        OreDictionary.registerOre("oreCinnabar", new ItemStack(ConfigBlocks.blockCustomOre, 1, 0));
        for (int i = 0; i < 6; i++) {
            OreDictionary.registerOre("oreInfused" + infused[i], new ItemStack(ConfigBlocks.blockCustomOre, 1, i + 1));
            OreDictionary.registerOre("shard" + infused[i], new ItemStack(itemShard, 1, i));
        }
        OreDictionary.registerOre("oreAmber", new ItemStack(ConfigBlocks.blockCustomOre, 1, 7));
        OreDictionary.registerOre("quicksilver", new ItemStack(itemResource, 1, 3));
        OreDictionary.registerOre("gemAmber", new ItemStack(itemResource, 1, 6));
        String[] nug = {"Iron", "Copper", "Tin", "Silver", "Lead"};
        for (int i = 0; i < 5; i++) {
            if (i > 0) OreDictionary.registerOre("nugget" + nug[i], new ItemStack(itemNugget, 1, i)); // iron: vanilla nugget, registered by Forge
            OreDictionary.registerOre("cluster" + nug[i], new ItemStack(itemNugget, 1, 16 + i));
        }
        OreDictionary.registerOre("nuggetThaumium", new ItemStack(itemNugget, 1, 6));
        OreDictionary.registerOre("nuggetVoid", new ItemStack(itemNugget, 1, 7));
        OreDictionary.registerOre("nuggetQuicksilver", new ItemStack(itemResource, 1, 3));
        OreDictionary.registerOre("nuggetGold", new ItemStack(itemResource, 1, 18));
        OreDictionary.registerOre("ingotThaumium", new ItemStack(itemResource, 1, 2));
        OreDictionary.registerOre("ingotVoid", new ItemStack(itemResource, 1, 16));
        OreDictionary.registerOre("clusterCinnabar", new ItemStack(itemNugget, 1, 21));
        OreDictionary.registerOre("clusterGold", new ItemStack(itemNugget, 1, 31));
        OreDictionary.registerOre("logWood", new ItemStack(ConfigBlocks.blockMagicalLog, 1, 0));
        OreDictionary.registerOre("logWood", new ItemStack(ConfigBlocks.blockMagicalLog, 1, 1));
        OreDictionary.registerOre("plankWood", new ItemStack(ConfigBlocks.blockWoodenDevice, 1, 6));
        OreDictionary.registerOre("plankWood", new ItemStack(ConfigBlocks.blockWoodenDevice, 1, 7));
        OreDictionary.registerOre("slabWood", new ItemStack(ConfigBlocks.blockSlabWood, 1, 0));
        OreDictionary.registerOre("slabWood", new ItemStack(ConfigBlocks.blockSlabWood, 1, 1));
        OreDictionary.registerOre("treeSapling", new ItemStack(ConfigBlocks.blockCustomPlant, 1, 0));
        OreDictionary.registerOre("treeSapling", new ItemStack(ConfigBlocks.blockCustomPlant, 1, 1));
    }
}
