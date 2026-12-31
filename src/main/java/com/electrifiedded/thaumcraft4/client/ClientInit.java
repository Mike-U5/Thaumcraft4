package com.electrifiedded.thaumcraft4.client;

import com.electrifiedded.archaiclib.legacy.client.LegacyItemIcons;
import com.electrifiedded.archaiclib.v1710.api.item.ArchaicItem;
import com.electrifiedded.thaumcraft4.Reference;
import com.electrifiedded.thaumcraft4.config.ConfigBlocks;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import com.electrifiedded.thaumcraft4.items.ItemNugget;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class ClientInit {
    private ClientInit() {}

    /** preInit, after the items exist: 1.7 icon code -> generated item models. */
    public static void preInit() {
        // stage 14.3 FX hooks (client only)
        com.electrifiedded.thaumcraft4.items.ItemThaumometer.runesFx = com.electrifiedded.thaumcraft4.client.fx.TC4Fx::blockRunes;
        com.electrifiedded.thaumcraft4.tiles.TileNode.hungryFx = (w, from, node, state) -> {
            com.electrifiedded.thaumcraft4.client.fx.TC4Fx.blockBit(w, from.getX() + w.rand.nextFloat(), from.getY() + w.rand.nextFloat(),
                    from.getZ() + w.rand.nextFloat(), node.getX() + 0.5, node.getY() + 0.5, node.getZ() + 0.5, state, from);
        };
        com.electrifiedded.thaumcraft4.items.wands.foci.ItemFocusExcavation.beamFx = new com.electrifiedded.thaumcraft4.items.wands.foci.ItemFocusExcavation.BeamFx() {
            final java.util.HashMap<String, com.electrifiedded.thaumcraft4.client.fx.TC4Beam> beams = new java.util.HashMap<>();
            @Override public void beam(net.minecraft.entity.player.EntityPlayer p, double x, double y, double z, int impact) {
                beams.put(p.getName(), com.electrifiedded.thaumcraft4.client.fx.TC4Beam.wand(p.world, p, x, y, z, 2, 65382, false, impact > 0 ? 2.0F : 0.0F, beams.get(p.getName()), impact));
            }
        };
        com.electrifiedded.thaumcraft4.tiles.TileArcaneBore.beamFx = (b, x, y, z, impact) -> {
            net.minecraft.util.math.BlockPos bp = b.getPos();
            b.beam1 = com.electrifiedded.thaumcraft4.client.fx.TC4Beam.bore(b.getWorld(), bp.getX() + 0.5, bp.getY() + 0.5, bp.getZ() + 0.5, x, y, z, 1, 65382, true, impact > 0 ? 2.0F : 0.0F,
                    (com.electrifiedded.thaumcraft4.client.fx.TC4Beam) b.beam1, impact);
            b.beam2 = com.electrifiedded.thaumcraft4.client.fx.TC4Beam.bore(b.getWorld(), bp.getX() + 0.5, bp.getY() + 0.5, bp.getZ() + 0.5, x, y, z, 2, 16746581, false, impact > 0 ? 2.0F : 0.0F,
                    (com.electrifiedded.thaumcraft4.client.fx.TC4Beam) b.beam2, impact);
        };
        com.electrifiedded.thaumcraft4.client.gui.GuiResearchBrowser.openRecipe = com.electrifiedded.thaumcraft4.client.gui.GuiResearchRecipe::open;
        // full 1.7 item renderers before bakeAll (they get the builtin model)
        com.electrifiedded.archaiclib.v1710.api.client.ArchaicMinecraftForgeClient.registerItemRenderer(
                ConfigItems.itemThaumometer, new com.electrifiedded.thaumcraft4.client.item.ItemThaumometerRenderer());
        model(ConfigItems.itemThaumometer, 0, ConfigItems.itemThaumometer.getRegistryName(), "inventory");
        com.electrifiedded.archaiclib.v1710.api.client.ArchaicMinecraftForgeClient.registerItemRenderer(
                ConfigItems.itemWandCasting, new com.electrifiedded.thaumcraft4.client.item.ItemWandRenderer());
        { // wands use many metas (0/9/54/128/staves): one model for all
            net.minecraft.client.renderer.block.model.ModelResourceLocation mrl =
                    new net.minecraft.client.renderer.block.model.ModelResourceLocation(ConfigItems.itemWandCasting.getRegistryName(), "inventory");
            net.minecraftforge.client.model.ModelLoader.setCustomMeshDefinition(ConfigItems.itemWandCasting, st -> mrl);
            net.minecraftforge.client.model.ModelLoader.registerItemVariants(ConfigItems.itemWandCasting, mrl);
        }
        com.electrifiedded.archaiclib.v1710.api.client.ArchaicMinecraftForgeClient.registerItemRenderer(
                net.minecraft.item.Item.getItemFromBlock(ConfigBlocks.blockTable), new com.electrifiedded.thaumcraft4.client.tile.BlockTableItemRenderer());
        com.electrifiedded.archaiclib.v1710.api.client.ArchaicMinecraftForgeClient.registerItemRenderer(
                ConfigItems.itemJarFilled, new com.electrifiedded.thaumcraft4.client.tile.ItemJarFilledRenderer());
        for (int m : new int[]{0, 3}) model(ConfigItems.itemJarFilled, m, ConfigItems.itemJarFilled.getRegistryName(), "inventory");
        com.electrifiedded.archaiclib.v1710.api.client.ArchaicMinecraftForgeClient.registerItemRenderer(
                ConfigItems.itemJarNode, new com.electrifiedded.thaumcraft4.client.tile.ItemJarNodeRenderer());
        model(ConfigItems.itemJarNode, 0, ConfigItems.itemJarNode.getRegistryName(), "inventory");
        com.electrifiedded.archaiclib.v1710.api.client.ArchaicMinecraftForgeClient.registerItemRenderer(
                net.minecraft.item.Item.getItemFromBlock(ConfigBlocks.blockAiry), new com.electrifiedded.thaumcraft4.client.tile.ItemNodeRenderer());
        com.electrifiedded.archaiclib.v1710.api.client.ArchaicMinecraftForgeClient.registerItemRenderer(
                ConfigItems.itemTrunkSpawner, new com.electrifiedded.thaumcraft4.client.item.ItemTrunkSpawnerRenderer());
        model(ConfigItems.itemTrunkSpawner, 0, ConfigItems.itemTrunkSpawner.getRegistryName(), "inventory");
        LegacyItemIcons.bakeAll(Reference.MOD_ID);
        // Sinister Stone meta 1 (active icon) is only a research icon, not a creative sub item: bakeAll skipped it (null texture in the Thaumonomicon)
        ArchaicItem.registerMetaTexture(ConfigItems.itemCompassStone, 1, Reference.MOD_ID + ":sinister_stone_active");
        for (int m = 3; m <= 8; m++) // primal rings are crafted only (no creative entry)
            ArchaicItem.registerMetaTextureLayers(ConfigItems.itemBaubleBlanks, m, Reference.MOD_ID + ":bauble_ring_iron");
        // research notes have no creative tab: bake the metas that occur (unknown 24/42, discovery 64)
        for (int m : new int[]{24, 42, 64}) {
            String base = m < 64 ? "researchnotes" : "discovery";
            ArchaicItem.registerMetaTextureLayers(ConfigItems.itemResearchNotes, m,
                    Reference.MOD_ID + ":" + base, Reference.MOD_ID + ":" + base + "overlay");
        }
        for (Object[] r : new Object[][]{
                {com.electrifiedded.thaumcraft4.tiles.TileEldritchAltar.class, new com.electrifiedded.thaumcraft4.client.tile.TileEldritchCapRenderer("textures/models/obelisk_cap_altar.png")},
                {com.electrifiedded.thaumcraft4.tiles.TileEldritchCap.class, new com.electrifiedded.thaumcraft4.client.tile.TileEldritchCapRenderer("textures/models/obelisk_cap.png")},
                {com.electrifiedded.thaumcraft4.tiles.TileEldritchObelisk.class, new com.electrifiedded.thaumcraft4.client.tile.TileEldritchObeliskRenderer()},
                {com.electrifiedded.thaumcraft4.tiles.TileEldritchLock.class, new com.electrifiedded.thaumcraft4.client.tile.TileEldritchLockRenderer()},
                {com.electrifiedded.thaumcraft4.tiles.TileEldritchNothing.class, new com.electrifiedded.thaumcraft4.client.tile.TileEldritchNothingRenderer()},
                {com.electrifiedded.thaumcraft4.tiles.TileEldritchPortal.class, new com.electrifiedded.thaumcraft4.client.tile.TileEldritchPortalRenderer()},
                {com.electrifiedded.thaumcraft4.tiles.TileEldritchCrabSpawner.class, new com.electrifiedded.thaumcraft4.client.tile.TileEldritchCrabSpawnerRenderer()}})
            bindEldritch((Class) r[0], (net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer) r[1]);
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileEtherealBloom.class, new com.electrifiedded.thaumcraft4.client.tile.TileEtherealBloomRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileTable.class, new com.electrifiedded.thaumcraft4.client.tile.TileTableRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileResearchTable.class, new com.electrifiedded.thaumcraft4.client.tile.TileResearchTableRenderer());
        com.electrifiedded.thaumcraft4.TC4GuiHandler.CLIENT.put(com.electrifiedded.thaumcraft4.blocks.BlockTable.GUI_RESEARCH_TABLE, (p, w, te) ->
                te instanceof com.electrifiedded.thaumcraft4.tiles.TileResearchTable t ? new com.electrifiedded.thaumcraft4.client.gui.GuiResearchTable(p, t) : null);
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileArcaneWorkbench.class, new com.electrifiedded.thaumcraft4.client.tile.TileArcaneWorkbenchRenderer());
        com.electrifiedded.thaumcraft4.TC4GuiHandler.CLIENT.put(com.electrifiedded.thaumcraft4.blocks.BlockTable.GUI_ARCANE_WORKBENCH, (p, w, te) ->
                te instanceof com.electrifiedded.thaumcraft4.tiles.TileArcaneWorkbench t ? new com.electrifiedded.thaumcraft4.client.gui.GuiArcaneWorkbench(p.inventory, t) : null);
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileDeconstructionTable.class, new com.electrifiedded.thaumcraft4.client.tile.TileDeconstructionTableRenderer());
        com.electrifiedded.thaumcraft4.TC4GuiHandler.CLIENT.put(com.electrifiedded.thaumcraft4.blocks.BlockTable.GUI_DECONSTRUCTION_TABLE, (p, w, te) ->
                te instanceof com.electrifiedded.thaumcraft4.tiles.TileDeconstructionTable t ? new com.electrifiedded.thaumcraft4.client.gui.GuiDeconstructionTable(p.inventory, t) : null);
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileBellows.class, new com.electrifiedded.thaumcraft4.client.tile.TileBellowsRenderer());
        com.electrifiedded.archaiclib.v1710.api.client.ArchaicMinecraftForgeClient.registerItemRenderer(
                net.minecraft.item.Item.getItemFromBlock(ConfigBlocks.blockWoodenDevice), new com.electrifiedded.thaumcraft4.client.tile.BlockWoodenDeviceItemRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileAlchemyFurnaceAdvanced.class, new com.electrifiedded.thaumcraft4.client.tile.TileAlchemyFurnaceAdvancedRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileCrucible.class, new com.electrifiedded.thaumcraft4.client.tile.TileCrucibleRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileVisRelay.class, new com.electrifiedded.thaumcraft4.client.tile.TileVisRelayRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileMagicWorkbenchCharger.class, new com.electrifiedded.thaumcraft4.client.tile.TileMagicWorkbenchChargerRenderer());
        com.electrifiedded.archaiclib.v1710.api.client.ArchaicMinecraftForgeClient.registerItemRenderer(
                net.minecraft.item.Item.getItemFromBlock(ConfigBlocks.blockMetalDevice), new com.electrifiedded.thaumcraft4.client.tile.BlockMetalDeviceItemRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TilePedestal.class, new com.electrifiedded.thaumcraft4.client.tile.TilePedestalRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileInfusionPillar.class, new com.electrifiedded.thaumcraft4.client.tile.TileInfusionPillarRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileInfusionMatrix.class, new com.electrifiedded.thaumcraft4.client.tile.TileInfusionMatrixRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileJarBrain.class, new com.electrifiedded.thaumcraft4.client.tile.TileJarBrainRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileJarNode.class, new com.electrifiedded.thaumcraft4.client.tile.TileNodeRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileWandPedestal.class, new com.electrifiedded.thaumcraft4.client.tile.TileWandPedestalRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileNodeStabilizer.class, new com.electrifiedded.thaumcraft4.client.tile.TileNodeStabilizerRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileNodeConverter.class, new com.electrifiedded.thaumcraft4.client.tile.TileNodeStabilizerRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileFluxScrubber.class, new com.electrifiedded.thaumcraft4.client.tile.TileFluxScrubberRenderer());
        com.electrifiedded.archaiclib.v1710.api.client.ArchaicMinecraftForgeClient.registerItemRenderer(
                net.minecraft.item.Item.getItemFromBlock(ConfigBlocks.blockStoneDevice), new com.electrifiedded.thaumcraft4.client.tile.BlockStoneDeviceItemRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileJarFillable.class, new com.electrifiedded.thaumcraft4.client.tile.TileJarRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileJarFillableVoid.class, new com.electrifiedded.thaumcraft4.client.tile.TileJarRenderer());
        com.electrifiedded.archaiclib.v1710.api.client.ArchaicMinecraftForgeClient.registerItemRenderer(
                net.minecraft.item.Item.getItemFromBlock(ConfigBlocks.blockJar), new com.electrifiedded.thaumcraft4.client.tile.ItemJarFilledRenderer());
        com.electrifiedded.thaumcraft4.TC4GuiHandler.CLIENT.put(com.electrifiedded.thaumcraft4.blocks.BlockStoneDevice.GUI_ALCHEMY_FURNACE, (p, w, te) ->
                te instanceof com.electrifiedded.thaumcraft4.tiles.TileAlchemyFurnace t ? new com.electrifiedded.thaumcraft4.client.gui.GuiAlchemyFurnace(p.inventory, t) : null);
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileCentrifuge.class, new com.electrifiedded.thaumcraft4.client.tile.TileCentrifugeRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileEssentiaReservoir.class, new com.electrifiedded.thaumcraft4.client.tile.TileEssentiaReservoirRenderer());
        com.electrifiedded.archaiclib.v1710.api.client.ArchaicMinecraftForgeClient.registerItemRenderer(
                net.minecraft.item.Item.getItemFromBlock(ConfigBlocks.blockEssentiaReservoir), new com.electrifiedded.thaumcraft4.client.tile.ReservoirItemRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileArcaneBore.class, new com.electrifiedded.thaumcraft4.client.tile.TileArcaneBoreRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileArcaneBoreBase.class, new com.electrifiedded.thaumcraft4.client.tile.TileArcaneBoreRenderer.Base());
        com.electrifiedded.thaumcraft4.TC4GuiHandler.CLIENT.put(com.electrifiedded.thaumcraft4.blocks.BlockWoodenDevice.GUI_BORE, (p, w, te) ->
                te instanceof com.electrifiedded.thaumcraft4.tiles.TileArcaneBore t ? new com.electrifiedded.thaumcraft4.client.gui.GuiArcaneBore(p.inventory, t) : null);
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileBanner.class, new com.electrifiedded.thaumcraft4.client.tile.TileBannerRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileChestHungry.class, new com.electrifiedded.thaumcraft4.client.tile.TileChestHungryRenderer());
        com.electrifiedded.archaiclib.v1710.api.client.ArchaicMinecraftForgeClient.registerItemRenderer(
                net.minecraft.item.Item.getItemFromBlock(ConfigBlocks.blockChestHungry), new com.electrifiedded.thaumcraft4.client.tile.TileChestHungryRenderer.ItemRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileFocalManipulator.class, new com.electrifiedded.thaumcraft4.client.tile.TileFocalManipulatorRenderer());
        com.electrifiedded.thaumcraft4.TC4GuiHandler.CLIENT.put(com.electrifiedded.thaumcraft4.blocks.BlockStoneDevice.GUI_SPA, (p, w, te) ->
                te instanceof com.electrifiedded.thaumcraft4.tiles.TileSpa t ? new com.electrifiedded.thaumcraft4.client.gui.GuiSpa(p.inventory, t) : null);
        com.electrifiedded.thaumcraft4.TC4GuiHandler.CLIENT.put(com.electrifiedded.thaumcraft4.blocks.BlockStoneDevice.GUI_FOCAL_MANIPULATOR, (p, w, te) ->
                te instanceof com.electrifiedded.thaumcraft4.tiles.TileFocalManipulator t ? new com.electrifiedded.thaumcraft4.client.gui.GuiFocalManipulator(p.inventory, t) : null);
        com.electrifiedded.thaumcraft4.TC4GuiHandler.CLIENT.put(com.electrifiedded.thaumcraft4.blocks.BlockMetalDevice.GUI_THAUMATORIUM, (p, w, te) ->
                te instanceof com.electrifiedded.thaumcraft4.tiles.TileThaumatorium t ? new com.electrifiedded.thaumcraft4.client.gui.GuiThaumatorium(p.inventory, t) : null);
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileThaumatorium.class, new com.electrifiedded.thaumcraft4.client.tile.TileThaumatoriumRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileEssentiaCrystalizer.class, new com.electrifiedded.thaumcraft4.client.tile.TileEssentiaCrystalizerRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileAlembic.class, new com.electrifiedded.thaumcraft4.client.tile.TileAlembicRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileTubeValve.class, new com.electrifiedded.thaumcraft4.client.tile.TileTubeRenderers.Valve());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileTubeBuffer.class, new com.electrifiedded.thaumcraft4.client.tile.TileTubeRenderers.Buffer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileTubeOneway.class, new com.electrifiedded.thaumcraft4.client.tile.TileTubeRenderers.Oneway());
        com.electrifiedded.thaumcraft4.client.gui.GuiResearchBrowser.hasScribeStuff = com.electrifiedded.thaumcraft4.research.ResearchNotes::hasScribeStuff;
        com.electrifiedded.thaumcraft4.client.gui.GuiResearchBrowser.researchSlot = com.electrifiedded.thaumcraft4.research.ResearchNotes::getResearchSlot;
        ClientMobs.preInit();
        net.minecraftforge.fml.client.registry.RenderingRegistry.registerEntityRenderingHandler(
                com.electrifiedded.thaumcraft4.entities.EntityFallingTaint.class, com.electrifiedded.thaumcraft4.client.entity.RenderFallingTaint::new);
        net.minecraftforge.fml.client.registry.RenderingRegistry.registerEntityRenderingHandler(
                com.electrifiedded.thaumcraft4.entities.EntitySpecialItem.class, com.electrifiedded.thaumcraft4.client.entity.RenderSpecialItem::new);
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileNode.class, new com.electrifiedded.thaumcraft4.client.tile.TileNodeRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileManaPod.class, new com.electrifiedded.thaumcraft4.client.tile.TileManaPodRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileCrystal.class, new com.electrifiedded.thaumcraft4.client.tile.TileCrystalRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileEldritchCrystal.class, new com.electrifiedded.thaumcraft4.client.tile.TileEldritchCrystalRenderer());
        com.electrifiedded.archaiclib.v1710.api.client.ArchaicMinecraftForgeClient.registerItemRenderer(
                net.minecraft.item.Item.getItemFromBlock(ConfigBlocks.blockCrystal), new com.electrifiedded.thaumcraft4.client.tile.BlockCrystalItemRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileMirror.class, new com.electrifiedded.thaumcraft4.client.tile.TileMirrorRenderer());
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.electrifiedded.thaumcraft4.tiles.TileMirrorEssentia.class, new com.electrifiedded.thaumcraft4.client.tile.TileMirrorRenderer());
        com.electrifiedded.archaiclib.v1710.api.client.ArchaicMinecraftForgeClient.registerItemRenderer(
                net.minecraft.item.Item.getItemFromBlock(ConfigBlocks.blockMirror), new com.electrifiedded.thaumcraft4.client.tile.BlockMirrorItemRenderer());
        com.electrifiedded.thaumcraft4.TC4GuiHandler.CLIENT.put(com.electrifiedded.thaumcraft4.items.ItemHandMirror.GUI_HAND_MIRROR, (p, w, te) ->
                new com.electrifiedded.thaumcraft4.client.gui.GuiHandMirror(p.inventory, w));
        com.electrifiedded.thaumcraft4.TC4GuiHandler.CLIENT.put(com.electrifiedded.thaumcraft4.items.armor.ItemHoverHarness.GUI_HARNESS, (p, w, te) ->
                new com.electrifiedded.thaumcraft4.client.gui.GuiHoverHarness(p.inventory, w));
        com.electrifiedded.thaumcraft4.TC4GuiHandler.CLIENT.put(com.electrifiedded.thaumcraft4.items.baubles.ItemFocusPouch.GUI_POUCH, (p, w, te) ->
                new com.electrifiedded.thaumcraft4.client.gui.GuiFocusPouch(p.inventory, w));
        com.electrifiedded.thaumcraft4.blocks.BlockCrystal.sparkFx = (w, x, y, z, c) -> {
            java.awt.Color col = new java.awt.Color(c);
            com.electrifiedded.thaumcraft4.client.fx.TC4Particles.spark(w, x, y, z, 0.2F + w.rand.nextFloat() * 0.1F, col.getRed() / 255.0F, col.getGreen() / 255.0F, col.getBlue() / 255.0F, 0.8F);
        };
        com.electrifiedded.thaumcraft4.items.armor.Hover.isLocalPlayer = p -> p == net.minecraft.client.Minecraft.getMinecraft().player;
        com.electrifiedded.thaumcraft4.client.lib.TC4Keys.install();
        com.electrifiedded.thaumcraft4.items.ItemThaumonomicon.openBook = () ->
                net.minecraft.client.Minecraft.getMinecraft().displayGuiScreen(new com.electrifiedded.thaumcraft4.client.gui.GuiResearchBrowser());
        com.electrifiedded.thaumcraft4.items.ItemThaumometer.isLocalPlayer = p -> p == net.minecraft.client.Minecraft.getMinecraft().player;
        com.electrifiedded.thaumcraft4.client.lib.ClientNotifications.install();
        // metals hidden from the tab while no other mod has the ingot still need their models
        ItemNugget nugget = (ItemNugget) ConfigItems.itemNugget;
        String[] n = {"nuggetcopper", "nuggettin", "nuggetsilver", "nuggetlead"};
        String[] c = {"clustercopper", "clustertin", "clustersilver", "clusterlead"};
        for (int i = 0; i < 4; i++) {
            ArchaicItem.registerMetaTexture(nugget, 1 + i, Reference.MOD_ID + ":" + n[i]);
            ArchaicItem.registerMetaTexture(nugget, 17 + i, Reference.MOD_ID + ":" + c[i]);
        }
        // vanilla-class blocks with generated JSON (tools/gen_models.py)
        for (net.minecraft.block.Block b : new net.minecraft.block.Block[]{ConfigBlocks.blockStairsArcaneStone, ConfigBlocks.blockStairsEldritch,
                ConfigBlocks.blockStairsGreatwood, ConfigBlocks.blockStairsSilverwood}) {
            model(net.minecraft.item.Item.getItemFromBlock(b), 0, b.getRegistryName(), "facing=east,half=bottom,shape=straight");
        }
        for (net.minecraft.block.Block b : new net.minecraft.block.Block[]{ConfigBlocks.blockSlabStone, ConfigBlocks.blockSlabWood}) {
            for (int i = 0; i < 2; i++) model(net.minecraft.item.Item.getItemFromBlock(b), i, b.getRegistryName(), "half=bottom,type=" + i);
        }
        // fluids: forge:fluid in the world, flat sprite as item
        for (net.minecraft.block.Block b : new net.minecraft.block.Block[]{ConfigBlocks.blockFluxGoo, ConfigBlocks.blockFluxGas,
                ConfigBlocks.blockFluidPure, ConfigBlocks.blockFluidDeath}) {
            model(net.minecraft.item.Item.getItemFromBlock(b), 0, b.getRegistryName(), "inventory");
        }
    }

    private static void model(net.minecraft.item.Item item, int meta, net.minecraft.util.ResourceLocation rl, String variant) {
        net.minecraftforge.client.model.ModelLoader.setCustomModelResourceLocation(item, meta,
                new net.minecraft.client.renderer.block.model.ModelResourceLocation(rl, variant));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void bindEldritch(Class c, net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer r) {
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(c, r);
    }
}
