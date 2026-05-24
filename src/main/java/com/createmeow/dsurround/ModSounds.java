package com.createmeow.dsurround;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 注册所有自定义音效事件
 */
public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, dsurround.MODID);

    // 心跳声
    public static final DeferredHolder<SoundEvent, SoundEvent> HEARTBEAT =
            registerSound("heartbeat");

    // 饿肚子声
    public static final DeferredHolder<SoundEvent, SoundEvent> TUMMY =
            registerSound("tummy");

    // 跳跃音效
    public static final DeferredHolder<SoundEvent, SoundEvent> JUMP =
            registerSound("jump");

    // 制作音效
    public static final DeferredHolder<SoundEvent, SoundEvent> CRAFTING =
            registerSound("crafting");

    // 剑装备音效
    public static final DeferredHolder<SoundEvent, SoundEvent> SWORD_EQUIP =
            registerSound("sword.equip");

    // 剑挥舞音效
    public static final DeferredHolder<SoundEvent, SoundEvent> SWORD_SWING =
            registerSound("sword.swing");

    // 钝器装备音效
    public static final DeferredHolder<SoundEvent, SoundEvent> BLUNT_EQUIP =
            registerSound("blunt.equip");

    // 钝器挥舞音效
    public static final DeferredHolder<SoundEvent, SoundEvent> BLUNT_SWING =
            registerSound("blunt.swing");

    // 工具装备音效
    public static final DeferredHolder<SoundEvent, SoundEvent> TOOL_EQUIP =
            registerSound("tool.equip");

    // 杂项装备音效
    public static final DeferredHolder<SoundEvent, SoundEvent> UTILITY_EQUIP =
            registerSound("utility.equip");

    // 弓装备音效
    public static final DeferredHolder<SoundEvent, SoundEvent> BOW_EQUIP =
            registerSound("bow.equip");

    // 弓拉弦音效
    public static final DeferredHolder<SoundEvent, SoundEvent> BOW_PULL =
            registerSound("bow.pull");

    // 弓松开音效
    public static final DeferredHolder<SoundEvent, SoundEvent> BOW_LOOSE =
            registerSound("bow.loose");

    // 嗖嗖音效
    public static final DeferredHolder<SoundEvent, SoundEvent> SWOOSH =
            registerSound("swoosh");

    /**
     * 注册一个音效事件
     */
    private static DeferredHolder<SoundEvent, SoundEvent> registerSound(String name) {
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(dsurround.MODID, name)));
    }
}
