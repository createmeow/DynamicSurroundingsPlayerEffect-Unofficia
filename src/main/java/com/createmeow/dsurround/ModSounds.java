package com.createmeow.dsurround;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, Constants.MOD_ID);

    // 武器/工具切换音效
    public static final DeferredHolder<SoundEvent, SoundEvent> SWORD_EQUIP =
            registerSound("sword.equip");
    public static final DeferredHolder<SoundEvent, SoundEvent> TOOL_EQUIP =
            registerSound("tool.equip");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLUNT_EQUIP =
            registerSound("blunt.equip");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOW_EQUIP =
            registerSound("bow.equip");
    public static final DeferredHolder<SoundEvent, SoundEvent> UTILITY_EQUIP =
            registerSound("utility.equip");
    public static final DeferredHolder<SoundEvent, SoundEvent> POTION_EQUIP =
            registerSound("potion.equip");

    // 挥动音效
    public static final DeferredHolder<SoundEvent, SoundEvent> SWORD_SWING =
            registerSound("sword.swing");
    public static final DeferredHolder<SoundEvent, SoundEvent> TOOL_SWING =
            registerSound("tool.swing");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLUNT_SWING =
            registerSound("blunt.swing");
    public static final DeferredHolder<SoundEvent, SoundEvent> SWOOSH =
            registerSound("swoosh");

    // 弓箭音效
    public static final DeferredHolder<SoundEvent, SoundEvent> BOW_PULL =
            registerSound("bow.pull");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOW_LOOSE =
            registerSound("bow.loose");

    // 玩家状态音效
    public static final DeferredHolder<SoundEvent, SoundEvent> HEARTBEAT =
            registerSound("player.heartbeat");
    public static final DeferredHolder<SoundEvent, SoundEvent> TUMMY =
            registerSound("player.tummy");
    public static final DeferredHolder<SoundEvent, SoundEvent> JUMP =
            registerSound("player.jump");

    // 合成音效
    public static final DeferredHolder<SoundEvent, SoundEvent> CRAFT_HAMMER =
            registerSound("player.crafthammer");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRAFT_SAND =
            registerSound("player.craftsand");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRAFT_SAW =
            registerSound("player.craftsaw");

    // 盔甲音效（仅用于走路效果，使用原版音效事件）
    // 不需要注册自定义音效，直接引用原版 SoundEvents

    private static DeferredHolder<SoundEvent, SoundEvent> registerSound(String name) {
        return SOUNDS.register(name,
                () -> SoundEvent.createVariableRangeEvent(
                        ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, name)));
    }
}