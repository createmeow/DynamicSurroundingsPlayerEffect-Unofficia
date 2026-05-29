package com.createmeow.dsurround;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * 模组配置类
 */
public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // ========== 音效总开关 ==========
    public static final ModConfigSpec.BooleanValue ENABLE_SOUNDS = BUILDER
            .comment("是否启用所有自定义音效")
            .define("enableSounds", true);

    // ========== 心跳声配置 ==========
    public static final ModConfigSpec.BooleanValue ENABLE_HEARTBEAT = BUILDER
            .comment("是否启用低血量心跳声")
            .define("heartbeat.enable", true);

    public static final ModConfigSpec.DoubleValue HEARTBEAT_THRESHOLD = BUILDER
            .comment("触发心跳声的血量百分比阈值 (0.0 - 1.0)")
            .defineInRange("heartbeat.threshold", 0.4, 0.0, 1.0);

    public static final ModConfigSpec.DoubleValue HEARTBEAT_VOLUME = BUILDER
            .comment("心跳声音量 (0.0 - 1.0)")
            .defineInRange("heartbeat.volume", 1.0, 0.0, 1.0);

    // ========== 饥饿声配置 ==========
    public static final ModConfigSpec.BooleanValue ENABLE_TUMMY = BUILDER
            .comment("是否启用低饥饿值肚子咕噜声")
            .define("tummy.enable", true);

    public static final ModConfigSpec.IntValue TUMMY_THRESHOLD = BUILDER
            .comment("触发肚子咕噜声的饥饿值阈值 (0 - 20)")
            .defineInRange("tummy.threshold", 8, 0, 20);

    public static final ModConfigSpec.DoubleValue TUMMY_VOLUME = BUILDER
            .comment("肚子咕噜声音量 (0.0 - 1.0)")
            .defineInRange("tummy.volume", 1.0, 0.0, 1.0);

    // ========== 跳跃音效配置 ==========
    public static final ModConfigSpec.BooleanValue ENABLE_JUMP_SOUND = BUILDER
            .comment("是否启用跳跃音效")
            .define("jump.enable", true);

    public static final ModConfigSpec.DoubleValue JUMP_VOLUME = BUILDER
            .comment("跳跃音效音量 (0.0 - 1.0)")
            .defineInRange("jump.volume", 1.0, 0.0, 1.0);

    // ========== 武器/工具音效配置 ==========
    public static final ModConfigSpec.BooleanValue ENABLE_WEAPON_SOUNDS = BUILDER
            .comment("是否启用武器/工具相关音效")
            .define("weaponSounds.enable", true);

    public static final ModConfigSpec.DoubleValue WEAPON_VOLUME = BUILDER
            .comment("武器/工具音效音量 (0.0 - 1.0)")
            .defineInRange("weaponSounds.volume", 1.0, 0.0, 1.0);

    // ========== 弓箭音效配置 ==========
    public static final ModConfigSpec.BooleanValue ENABLE_BOW_SOUNDS = BUILDER
            .comment("是否启用弓箭音效")
            .define("bowSounds.enable", true);

    public static final ModConfigSpec.DoubleValue BOW_VOLUME = BUILDER
            .comment("弓箭音效音量 (0.0 - 1.0)")
            .defineInRange("bowSounds.volume", 1.0, 0.0, 1.0);

    // ========== 制作音效配置 ==========
    public static final ModConfigSpec.BooleanValue ENABLE_CRAFTING_SOUND = BUILDER
            .comment("是否启用制作音效")
            .define("crafting.enable", true);

    public static final ModConfigSpec.DoubleValue CRAFTING_VOLUME = BUILDER
            .comment("制作音效音量 (0.0 - 1.0)")
            .defineInRange("crafting.volume", 1.0, 0.0, 1.0);

    // ========== 盔甲音效配置 ==========
    public static final ModConfigSpec.BooleanValue ENABLE_ARMOR_SOUNDS = BUILDER
            .comment("是否启用盔甲行走音效")
            .define("armorSounds.enable", true);

    public static final ModConfigSpec.DoubleValue ARMOR_VOLUME = BUILDER
            .comment("盔甲音效音量 (0.0 - 1.0)")
            .defineInRange("armorSounds.volume", 0.8, 0.0, 1.0);

    public static final ModConfigSpec.IntValue ARMOR_INTERVAL = BUILDER
            .comment("盔甲音效播放间隔 (ticks, 10-40)")
            .defineInRange("armorSounds.interval", 18, 10, 40);

    // ========== 药水粒子配置 ==========
    public static final ModConfigSpec.BooleanValue HIDE_POTION_PARTICLES = BUILDER
            .comment("是否隐藏玩家药水粒子效果")
            .define("hidePotionParticles", false);

    static final ModConfigSpec SPEC = BUILDER.build();
}
