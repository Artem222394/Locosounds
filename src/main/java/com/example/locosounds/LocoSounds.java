package com.example.locosounds;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(LocoSounds.ID)
public class LocoSounds {
    public static final String ID = "locosounds";

    static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    static final DeferredRegister<BlockEntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ID);
    static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, ID);

    public static final DeferredBlock<SoundBlock> GROUND = block("ground_train_sound", false);
    public static final DeferredBlock<SoundBlock> METRO = block("metro_train_sound", true);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SoundBlockEntity>> ENTITY =
            ENTITIES.register("sound", () -> BlockEntityType.Builder
                    .of(SoundBlockEntity::new, GROUND.get(), METRO.get()).build(null));

    public static final Set GROUND_SET = new Set("ground");
    public static final Set METRO_SET = new Set("metro");

    /** Три слоя звука: качение (скорость), тяга (газ), тормоз. */
    public static class Set {
        public final DeferredHolder<SoundEvent, SoundEvent> roll, motor, brake;

        Set(String prefix) {
            roll = sound(prefix + "_roll");
            motor = sound(prefix + "_motor");
            brake = sound(prefix + "_brake");
        }
    }

    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(ID, name)));
    }

    private static DeferredBlock<SoundBlock> block(String name, boolean metro) {
        DeferredBlock<SoundBlock> block = BLOCKS.register(name, () -> new SoundBlock(
                BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.METAL), metro));
        ITEMS.registerSimpleBlockItem(block);
        return block;
    }

    public LocoSounds(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        SOUNDS.register(bus);
        bus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey() == CreativeModeTabs.REDSTONE_BLOCKS) {
                event.accept(GROUND.get());
                event.accept(METRO.get());
            }
        });
    }
}
