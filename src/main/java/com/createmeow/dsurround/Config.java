package com.createmeow.dsurround;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public class Config {

    public static class Common {
        // ========== 主开关 ==========
        public final ModConfigSpec.BooleanValue ENABLE_SOUNDS;

        // ========== 玩家状态音效 ==========
        public final ModConfigSpec.BooleanValue ENABLE_HEARTBEAT;
        public final ModConfigSpec.DoubleValue HEARTBEAT_THRESHOLD;
        public final ModConfigSpec.DoubleValue HEARTBEAT_VOLUME;

        public final ModConfigSpec.BooleanValue ENABLE_TUMMY;
        public final ModConfigSpec.DoubleValue TUMMY_THRESHOLD;
        public final ModConfigSpec.DoubleValue TUMMY_VOLUME;

        public final ModConfigSpec.BooleanValue ENABLE_JUMP_SOUND;
        public final ModConfigSpec.DoubleValue JUMP_VOLUME;

        // ========== 合成音效 ==========
        public final ModConfigSpec.BooleanValue ENABLE_CRAFTING_SOUND;
        public final ModConfigSpec.DoubleValue CRAFTING_VOLUME;

        // ========== 武器/工具切换音效 ==========
        public final ModConfigSpec.BooleanValue ENABLE_WEAPON_EQUIP;
        public final ModConfigSpec.BooleanValue ENABLE_EMPTY_SLOT_EQUIP;
        public final ModConfigSpec.DoubleValue WEAPON_EQUIP_VOLUME;

        public final ModConfigSpec.BooleanValue ENABLE_SWORD_EQUIP;
        public final ModConfigSpec.BooleanValue ENABLE_AXE_EQUIP;
        public final ModConfigSpec.BooleanValue ENABLE_TOOL_EQUIP;
        public final ModConfigSpec.BooleanValue ENABLE_BOW_EQUIP;
        public final ModConfigSpec.BooleanValue ENABLE_MACE_EQUIP;
        public final ModConfigSpec.BooleanValue ENABLE_TRIDENT_EQUIP;
        public final ModConfigSpec.BooleanValue ENABLE_POTION_EQUIP;
        public final ModConfigSpec.BooleanValue ENABLE_UTILITY_EQUIP;

        // ========== 武器/工具挥舞音效 ==========
        public final ModConfigSpec.BooleanValue ENABLE_WEAPON_SWING;
        public final ModConfigSpec.DoubleValue WEAPON_SWING_VOLUME;

        public final ModConfigSpec.BooleanValue ENABLE_SWORD_SWING;
        public final ModConfigSpec.BooleanValue ENABLE_BLUNT_SWING;
        public final ModConfigSpec.BooleanValue ENABLE_TRIDENT_SWING;

        public final ModConfigSpec.BooleanValue ENABLE_BOW_SOUNDS;
        public final ModConfigSpec.DoubleValue BOW_VOLUME;

        // ========== 盔甲走路音效 ==========
        public final ModConfigSpec.BooleanValue ENABLE_ARMOR_SOUNDS;
        public final ModConfigSpec.DoubleValue ARMOR_VOLUME;
        public final ModConfigSpec.IntValue ARMOR_INTERVAL;

        // ========== DynamicSurroundings 兼容性 ==========
        public final ModConfigSpec.BooleanValue AUTO_DISABLE_FOR_DS;
        public final ModConfigSpec.BooleanValue DS_LOADED;

        Common(ModConfigSpec.Builder builder) {
            builder.push("General");

            ENABLE_SOUNDS = builder
                    .comment("Enable/disable all sounds from this mod")
                    .define("enableSounds", true);

            builder.pop();

            // ========== 玩家状态音效 ==========
            builder.push("PlayerEffects");

            ENABLE_HEARTBEAT = builder
                    .comment("Enable heartbeat sound when health is low")
                    .define("enableHeartbeat", true);

            HEARTBEAT_THRESHOLD = builder
                    .comment("Health threshold (0.0-1.0) below which heartbeat will play")
                    .defineInRange("heartbeatThreshold", 0.4, 0.0, 1.0);

            HEARTBEAT_VOLUME = builder
                    .comment("Heartbeat sound volume (0.0-1.0)")
                    .defineInRange("heartbeatVolume", 0.5, 0.0, 1.0);

            ENABLE_TUMMY = builder
                    .comment("Enable tummy rumbling sound when hunger is low")
                    .define("enableTummy", true);

            TUMMY_THRESHOLD = builder
                    .comment("Hunger threshold (0.0-1.0) below which tummy sounds will play")
                    .defineInRange("tummyThreshold", 0.4, 0.0, 1.0);

            TUMMY_VOLUME = builder
                    .comment("Tummy sound volume (0.0-1.0)")
                    .defineInRange("tummyVolume", 0.5, 0.0, 1.0);

            ENABLE_JUMP_SOUND = builder
                    .comment("Enable jump sound effect")
                    .define("enableJumpSound", true);

            JUMP_VOLUME = builder
                    .comment("Jump sound volume (0.0-1.0)")
                    .defineInRange("jumpVolume", 0.5, 0.0, 1.0);

            builder.pop();

            // ========== 合成音效 ==========
            builder.push("Crafting");

            ENABLE_CRAFTING_SOUND = builder
                    .comment("Enable crafting sound effect")
                    .define("enableCraftingSound", true);

            CRAFTING_VOLUME = builder
                    .comment("Crafting sound volume (0.0-1.0)")
                    .defineInRange("craftingVolume", 0.5, 0.0, 1.0);

            builder.pop();

            // ========== 武器/工具切换音效 ==========
            builder.push("WeaponEquipSounds");

            ENABLE_WEAPON_EQUIP = builder
                    .comment("Master switch for weapon and tool switching/equip sounds")
                    .define("enableWeaponEquip", true);

            ENABLE_EMPTY_SLOT_EQUIP = builder
                    .comment("Enable sound when switching to empty slot or from empty slot")
                    .define("enableEmptySlotEquip", false);

            WEAPON_EQUIP_VOLUME = builder
                    .comment("Weapon/tool equip sound volume (0.0-1.0)")
                    .defineInRange("weaponEquipVolume", 0.5, 0.0, 1.0);

            builder.comment("Individual equip sound toggles").push("Types");

            ENABLE_SWORD_EQUIP = builder
                    .comment("Enable sword equip sound")
                    .define("swordEquip", true);

            ENABLE_AXE_EQUIP = builder
                    .comment("Enable axe equip sound (uses blunt draw)")
                    .define("axeEquip", true);

            ENABLE_TOOL_EQUIP = builder
                    .comment("Enable tool equip sound (pickaxe, shovel, hoe, shield)")
                    .define("toolEquip", true);

            ENABLE_BOW_EQUIP = builder
                    .comment("Enable bow/crossbow equip sound")
                    .define("bowEquip", true);

            ENABLE_MACE_EQUIP = builder
                    .comment("Enable mace equip sound (uses blunt draw)")
                    .define("maceEquip", true);

            ENABLE_TRIDENT_EQUIP = builder
                    .comment("Enable trident equip sound")
                    .define("tridentEquip", true);

            ENABLE_POTION_EQUIP = builder
                    .comment("Enable potion equip sound")
                    .define("potionEquip", true);

            ENABLE_UTILITY_EQUIP = builder
                    .comment("Enable other/misc item equip sound")
                    .define("utilityEquip", true);

            builder.pop(); // Types
            builder.pop(); // WeaponEquipSounds

            // ========== 武器/工具挥舞音效 ==========
            builder.push("WeaponSwingSounds");

            ENABLE_WEAPON_SWING = builder
                    .comment("Master switch for weapon and tool swing sounds")
                    .define("enableWeaponSwing", true);

            WEAPON_SWING_VOLUME = builder
                    .comment("Weapon/tool swing sound volume (0.0-1.0)")
                    .defineInRange("weaponSwingVolume", 0.5, 0.0, 1.0);

            builder.comment("Individual swing sound toggles").push("Types");

            ENABLE_SWORD_SWING = builder
                    .comment("Enable sword swing sound")
                    .define("swordSwing", true);

            ENABLE_BLUNT_SWING = builder
                    .comment("Enable blunt swing sound (axe, pickaxe, shovel, hoe, mace)")
                    .define("bluntSwing", true);

            ENABLE_TRIDENT_SWING = builder
                    .comment("Enable trident swing sound")
                    .define("tridentSwing", true);

            builder.pop(); // Types
            builder.pop(); // WeaponSwingSounds

            // ========== 弓箭音效 ==========
            builder.push("BowSounds");

            ENABLE_BOW_SOUNDS = builder
                    .comment("Enable bow pull and loose sounds")
                    .define("enableBowSounds", true);

            BOW_VOLUME = builder
                    .comment("Bow sound volume (0.0-1.0)")
                    .defineInRange("bowVolume", 0.5, 0.0, 1.0);

            builder.pop(); // BowSounds

            // ========== 盔甲走路音效 ==========
            builder.push("ArmorSounds");

            ENABLE_ARMOR_SOUNDS = builder
                    .comment("Enable armor walking sounds")
                    .define("enableArmorSounds", true);

            ARMOR_VOLUME = builder
                    .comment("Armor sound volume (0.0-1.0)")
                    .defineInRange("armorVolume", 0.5, 0.0, 1.0);

            ARMOR_INTERVAL = builder
                    .comment("Minimum interval between armor sounds (in ticks, 20 ticks = 1 second)")
                    .defineInRange("armorInterval", 18, 5, 100);

            builder.pop();

            // ========== DynamicSurroundings 兼容性 ==========
            builder.push("Compatibility");

            AUTO_DISABLE_FOR_DS = builder
                    .comment("Automatically disable features that conflict with official DynamicSurroundings mod")
                    .define("autoDisableForDS", true);

            DS_LOADED = builder
                    .comment("[Read Only] Whether DynamicSurroundings is currently loaded")
                    .define("dsLoaded", false);

            builder.pop();
        }
    }

    private static final ModConfigSpec commonSpec;
    public static final Common COMMON;

    static {
        final Pair<Common, ModConfigSpec> specPair = new ModConfigSpec.Builder().configure(Common::new);
        commonSpec = specPair.getRight();
        COMMON = specPair.getLeft();
    }

    public static void init() {
        // Config is registered in main mod class
    }

    public static ModConfigSpec getSpec() {
        return commonSpec;
    }
}