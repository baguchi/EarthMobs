package baguchan.earthmobsmod.client;

import baguchan.earthmobsmod.EarthMobsMod;
import baguchan.earthmobsmod.api.IMoss;
import baguchan.earthmobsmod.api.IMuddyPig;
import baguchan.earthmobsmod.attachment.ShadowAttachment;
import baguchan.earthmobsmod.client.animation.ShakeAnimations;
import baguchan.earthmobsmod.client.model.*;
import baguchan.earthmobsmod.client.render.*;
import baguchan.earthmobsmod.client.render.layer.MossSheepLayer;
import baguchan.earthmobsmod.client.render.layer.MuddyPigFlowerLayer;
import baguchan.earthmobsmod.client.render.layer.MuddyPigMudLayer;
import baguchan.earthmobsmod.client.render.zombie.*;
import baguchan.earthmobsmod.fluid.MudFluid;
import baguchan.earthmobsmod.registry.ModCapability;
import baguchan.earthmobsmod.registry.ModEntities;
import baguchan.earthmobsmod.registry.ModFluids;
import baguchi.bagus_lib.client.event.RegisterBagusKeyframeEvents;
import com.google.common.reflect.TypeToken;
import net.minecraft.client.model.animal.chicken.BabyChickenModel;
import net.minecraft.client.model.animal.cow.BabyCowModel;
import net.minecraft.client.model.animal.cow.CowModel;
import net.minecraft.client.model.animal.pig.BabyPigModel;
import net.minecraft.client.model.animal.pig.PigModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.monster.zombie.ZombieModel;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.entity.PigRenderer;
import net.minecraft.client.renderer.entity.SheepRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.context.ContextKey;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

import java.util.function.Function;


@EventBusSubscriber(modid = EarthMobsMod.MODID, value = Dist.CLIENT)
public class ClientRegistrar {
    public static final ContextKey<ShadowAttachment> SHADOW = new ContextKey<>(Identifier.fromNamespaceAndPath(EarthMobsMod.MODID, "shadow"));
    public static final ContextKey<Float> SHAKE = new ContextKey<>(Identifier.fromNamespaceAndPath(EarthMobsMod.MODID, "shake"));

    public static final Identifier SHAKE_ANIMATION = Identifier.fromNamespaceAndPath(EarthMobsMod.MODID, "shake");
    private static final Function<Identifier, RenderType> ANIMATION_ENTITY = Util.memoize(
            texture -> {
                RenderSetup state = RenderSetup.nonOitBuilder(
                                RenderPipelines.entity(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.BREEZE_WIND, null))
                        )
                        .withTexture("Sampler0", texture)
                        .useLightmap()
                        .useOverlay()
                        .affectsCrumbling()
                        .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                        .createRenderSetup();
                return RenderType.create("entity_cutout_cull", state);
            }
    );

    /*public static final OitPipelineSet OIT_ANIMATION_ENTITY = OitPipelineSet.builder(
                    // A suffix for naming the pipeline.
                    EarthMobsMod.prefix("oit_animation_entity"),
                    // The basic builder for the three phases.
                    // Note that we pass in a snippet containing all of the
                    // non-phase isolated shader code.
                    RenderPipeline.builder(RenderPipelines.OIT_ENTITY_SNIPPET)
                            .withLocation(EarthMobsMod.prefix("pipeline/oit_animation_entity"))
                            .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
                            .withColorTargetState(ColorTargetState.DEFAULT)
                            .withCull(false)
            )
            // If we need to modify the pipeline, we can call:
            // - withDepthBoundsModifier
            // - withTransmittanceModifier
            // - withAccumulateModifier
            // In our case, our shader makes use of Sampler2 for the final color,
            // so it should be provided during the final phase (i.e., accumulate).
            .withAccumulateModifier(accumulate -> accumulate.withBindGroupLayout(BindGroupLayouts.SAMPLER2))
            .build();
*/

    private static final FluidModel.Unbaked MUD_MODEL = new FluidModel.Unbaked(
            new Material(EarthMobsMod.prefix("block/mud")),
            new Material(EarthMobsMod.prefix("block/flowing_mud")),
            null,
            null
    );

    public static void setup(FMLClientSetupEvent event) {

    }

    @SubscribeEvent
    public static void registerEntityRenders(EntityRenderersEvent.RegisterRenderers event) {

        event.registerEntityRenderer(ModEntities.CLUCK_SHROOM.get(), CluckShroomRender::new);
        event.registerEntityRenderer(ModEntities.FANCY_CHICKEN.get(), FancyChickenRenderer::new);
        event.registerEntityRenderer(ModEntities.WOOLY_COW.get(), WoolyCowRenderer::new);
        event.registerEntityRenderer(ModEntities.UMBRA_COW.get(), UmbraCowRenderer::new);

        event.registerEntityRenderer(ModEntities.TEACUP_PIG.get(), TeaCupPigRenderer::new);


        event.registerEntityRenderer(ModEntities.HORNED_SHEEP.get(), HornedSheepRenderer::new);
        event.registerEntityRenderer(ModEntities.HYPER_RABBIT.get(), HyperRabbitRenderer::new);
        event.registerEntityRenderer(ModEntities.ZOMBIFIED_RABBIT.get(), ZombifiedRabbitRenderer::new);
        event.registerEntityRenderer(ModEntities.HUSK_RABBIT.get(), HuskRabbitRenderer::new);

        event.registerEntityRenderer(ModEntities.MOOBLOOM.get(), MoobloomRenderer::new);
        event.registerEntityRenderer(ModEntities.MOOLIP.get(), MoolipRenderer::new);
        event.registerEntityRenderer(ModEntities.JUMBO_RABBIT.get(), JumboRabbitRenderer::new);
        event.registerEntityRenderer(ModEntities.ZOMBIFIED_PIG.get(), ZombifiedPigRenderer::new);

        event.registerEntityRenderer(ModEntities.MELON_GOLEM.get(), MelonGolemRenderer::new);

        event.registerEntityRenderer(ModEntities.BONE_SPIDER.get(), BoneSpiderRender::new);
        event.registerEntityRenderer(ModEntities.VILER_WITCH.get(), VilerWitchRenderer::new);
        event.registerEntityRenderer(ModEntities.BOULDERING_ZOMBIE.get(), BoulderingZombieRenderer::new);
        event.registerEntityRenderer(ModEntities.LOBBER_ZOMBIE.get(), LobberZombieRenderer::new);

        event.registerEntityRenderer(ModEntities.BOULDERING_DROWNED.get(), BoulderingDrownedRenderer::new);
        event.registerEntityRenderer(ModEntities.LOBBER_DROWNED.get(), LobberDrownedRenderer::new);

        event.registerEntityRenderer(ModEntities.TROPICAL_SLIME.get(), TropicalSlimeRenderer::new);
        event.registerEntityRenderer(ModEntities.SKELETON_WOLF.get(), SkeletonWolfRenderer::new);
        event.registerEntityRenderer(ModEntities.WITHER_SKELETON_WOLF.get(), WitherSkeletonWolfRenderer::new);
        event.registerEntityRenderer(ModEntities.MAGMA_COW.get(), MagmaCowRenderer::new);
        event.registerEntityRenderer(ModEntities.FURNACE_GOLEM.get(), FurnaceGolemRenderer::new);
        event.registerEntityRenderer(ModEntities.JOLLY_LLAMA.get(), JollyLlamaRenderer::new);

        event.registerEntityRenderer(ModEntities.SMELLY_EGG.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.FANCY_EGG.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.BONE_SHARD.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.STRAY_BONE_SHARD.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.MELON_SEED.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.ZOMBIE_FLESH.get(), ThrownItemRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayerDefinition(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ModModelLayers.CLUCK_SHROOM, CluckShroomModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.FANCY_CHICKEN, FancyChickenModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.CLUCK_SHROOM_BABY, BabyChickenModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.FANCY_CHICKEN_BABY, BabyChickenModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.HORNED_SHEEP, HornedSheepModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.HORNED_SHEEP_BABY, BabyHornedSheepModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.HORNED_SHEEP_UNDERCOAT, HornedSheepModel::createUnderLayer);
        event.registerLayerDefinition(ModModelLayers.HORNED_SHEEP_BABY_UNDERCOAT, () -> HornedSheepModel.createUnderLayer().apply(BabyHornedSheepModel.BABY_TRANSFORMER));
        event.registerLayerDefinition(ModModelLayers.WOOLY_COW, WoolyCowModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.WOOLY_COW_BABY, () -> WoolyCowModel.createBodyLayer().apply(WoolyCowModel.BABY_TRANSFORMER));
        event.registerLayerDefinition(ModModelLayers.HYPER_RABBIT, HyperRabbitModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.HYPER_RABBIT_BABY, () -> HyperRabbitModel.createBodyLayer().apply(HyperRabbitModel.BABY_TRANSFORMER));
        event.registerLayerDefinition(ModModelLayers.JUMBO_RABBIT, AdultJumboRabbitModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.JUMBO_RABBIT_BABY, BabyJumboRabbitModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.TEACUP_PIG, TeaCupPigModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.MUDDY_PIG, () -> MuddyPigModel.createBodyLayer(CubeDeformation.NONE));
        event.registerLayerDefinition(ModModelLayers.MUDDY_PIG_BABY, () -> BabyPigModel.createBodyLayer(CubeDeformation.NONE));
        event.registerLayerDefinition(ModModelLayers.BONE_SPIDER, BoneSpiderModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.STRAY_BONE_SPIDER, BoneSpiderModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.VILER_WITCH, VilerWitchModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.MAGMA_COW, MagmaCowModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.MAGMA_COW_BABY, () -> MagmaCowModel.createBodyLayer().apply(CowModel.BABY_TRANSFORMER));
        event.registerLayerDefinition(ModModelLayers.MAGMA_COW_GLOW, MagmaCowModel::createAnimateBodyLayer);
        event.registerLayerDefinition(ModModelLayers.FURNACE_GOLEM, FurnaceGolemModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.JOLLY_LLAMA, JollyLlamaModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.MOOBLOOM, MoobloomModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.MOOBLOOM_BABY, BabyCowModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.SKELETON_WOLF, SkeletonWolfRenderer::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.SKELETON_WOLF_BABY, () -> SkeletonWolfRenderer.createBodyLayer().apply(SkeletonWolfRenderer.BABY_TRANSFORMER));
        event.registerLayerDefinition(ModModelLayers.TROPICAL_SLIME, TropicalSlimeRenderer::createInnerBodyLayer);
        event.registerLayerDefinition(ModModelLayers.TROPICAL_SLIME_STABLE, TropicalSlimeRenderer::createStableInnerBodyLayer);

        LayerDefinition layerDefinition = BoulderingZombieModel.createBodyLayer();
        LayerDefinition layerDefinition2 = LobberZombieModel.createBodyLayer();
        LayerDefinition layerDefinition3 = BoulderingDrownedModel.createBodyLayer(CubeDeformation.NONE);
        LayerDefinition layerDefinition4 = LobberDrownedModel.createBodyLayer(CubeDeformation.NONE);
        event.registerLayerDefinition(ModModelLayers.BOULDERING_ZOMBIE, () -> layerDefinition);
        event.registerLayerDefinition(ModModelLayers.LOBBER_ZOMBIE, () -> layerDefinition2);
        event.registerLayerDefinition(ModModelLayers.BOULDERING_DROWNED, () -> layerDefinition3);
        event.registerLayerDefinition(ModModelLayers.LOBBER_DROWNED, () -> layerDefinition4);
        event.registerLayerDefinition(ModModelLayers.BOULDERING_ZOMBIE_BABY, () -> layerDefinition.apply(ZombieModel.BABY_TRANSFORMER));
        event.registerLayerDefinition(ModModelLayers.LOBBER_ZOMBIE_BABY, () -> layerDefinition2.apply(ZombieModel.BABY_TRANSFORMER));
        event.registerLayerDefinition(ModModelLayers.BOULDERING_DROWNED_BABY, () -> layerDefinition3.apply(ZombieModel.BABY_TRANSFORMER));
        event.registerLayerDefinition(ModModelLayers.LOBBER_DROWNED_BABY, () -> layerDefinition4.apply(ZombieModel.BABY_TRANSFORMER));
        event.registerLayerDefinition(ModModelLayers.BOULDERING_DROWNED_OUTER, () -> BoulderingDrownedModel.createBodyLayer(new CubeDeformation(0.25F)));
        event.registerLayerDefinition(ModModelLayers.LOBBER_DROWNED_OUTER, () -> LobberDrownedModel.createBodyLayer(new CubeDeformation(0.25F)));
        event.registerLayerDefinition(ModModelLayers.BOULDERING_DROWNED_OUTER_BABY, () -> BoulderingDrownedModel.createBodyLayer(new CubeDeformation(0.25F)).apply(ZombieModel.BABY_TRANSFORMER));
        event.registerLayerDefinition(ModModelLayers.LOBBER_DROWNED_OUTER_BABY, () -> LobberDrownedModel.createBodyLayer(new CubeDeformation(0.25F)).apply(ZombieModel.BABY_TRANSFORMER));
    }

    @SubscribeEvent
    public static void registerClientExtension(RegisterClientExtensionsEvent event) {
        event.registerFluid(new MudFluid.MudRender(), ModFluids.MUD.get());
    }

    @SubscribeEvent
    public static void registerPipeline(RegisterRenderPipelinesEvent event) {
    }

    @SubscribeEvent
    public static void fluidModelEvent(RegisterFluidModelsEvent event) {
        event.register(ModFluids.MUD.get(), MUD_MODEL);
    }


    @SubscribeEvent
    public static void registerEntityRenders(EntityRenderersEvent.AddLayers event) {
        event.getEntityTypes().forEach(entityType -> {
            if (event.getRenderer(entityType) instanceof PigRenderer r) {
                ((PigRenderer) r).addLayer(new MuddyPigMudLayer((PigRenderer) r, event.getEntityModels()));
                ((PigRenderer) r).addLayer(new MuddyPigFlowerLayer((PigRenderer) r, event.getEntityModels()));
            }
            if (event.getRenderer(entityType) instanceof SheepRenderer r) {
                ((SheepRenderer) r).addLayer(new MossSheepLayer((SheepRenderer) r, event.getEntityModels()));
            }
        });

    }

    @SubscribeEvent
    public static void registerLayerData(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(PigRenderer.class, (pig, renderState) -> {
            if (pig instanceof IMuddyPig muddy) {
                renderState.setRenderData(MuddyPigMudLayer.IS_MUD, muddy.isMuddy());
                renderState.setRenderData(SHAKE, muddy.getBodyRollScale(renderState.partialTick));
            }
            if (pig instanceof IMuddyPig sheared) {
                renderState.setRenderData(MuddyPigMudLayer.IS_SHEARED, sheared.isSheared());
                renderState.setRenderData(MuddyPigFlowerLayer.FLOWER_DYE, sheared.getColor());
            }
        });
        event.registerEntityModifier(TeaCupPigRenderer.class, (pig, renderState) -> {
            if (pig instanceof IMuddyPig muddy) {
                renderState.setRenderData(MuddyPigMudLayer.IS_MUD, muddy.isMuddy());
                renderState.setRenderData(SHAKE, muddy.getBodyRollScale(renderState.partialTick));
            }
            if (pig instanceof IMuddyPig sheared) {
                renderState.setRenderData(MuddyPigMudLayer.IS_SHEARED, sheared.isSheared());
                renderState.setRenderData(MuddyPigFlowerLayer.FLOWER_DYE, sheared.getColor());
            }
        });
        event.registerEntityModifier(SheepRenderer.class, (sheep, renderState) -> {
            if (sheep instanceof IMoss moss) {
                renderState.setRenderData(MossSheepLayer.MOSS, moss.isMoss());

            }
        });
		/*event.registerEntityModifier(TypeToken.of(AvatarRenderer.class), (player, renderState) -> {
			if (player.getData(ModCapability.SHADOW_ATTACH.get()) != null) {
				renderState.setRenderData(SHADOW, player.getData(ModCapability.SHADOW_ATTACH.get()));

			}
		});*/
        event.registerEntityModifier(TypeToken.of(HyperRabbitRenderer.class), (player, renderState) -> {
            if (player.getData(ModCapability.SHADOW_ATTACH.get()) != null) {
                renderState.setRenderData(SHADOW, player.getData(ModCapability.SHADOW_ATTACH.get()));

            }
        });
    }

    @SubscribeEvent
    public static void registerKeyFrame(RegisterBagusKeyframeEvents event) {
        if (event.getModel() instanceof PigModel) {
            event.addAnimationKeyframe(SHAKE_ANIMATION, ShakeAnimations.shake.bake(event.getModel().root()));
        }
    }
}