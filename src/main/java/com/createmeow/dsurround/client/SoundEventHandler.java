package com.createmeow.dsurround.client;

import com.createmeow.dsurround.Config;
import com.createmeow.dsurround.ModSounds;
import com.createmeow.dsurround.dsurround;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Random;

/**
 * 客户端音效事件处理器
 * 负责监听玩家相关事件并播放自定义音效
 */
@EventBusSubscriber(modid = dsurround.MODID, value = Dist.CLIENT)
public class SoundEventHandler {

    private static final Random RANDOM = new Random();
    private static final Minecraft MINECRAFT = Minecraft.getInstance();

    // 状态跟踪
    private static boolean wasHurt = false;
    private static boolean wasHungry = false;
    private static int heartbeatCooldown = 0;
    private static int tummyCooldown = 0;
    private static int selectedSlot = -1;
    private static Item previousMainHandItem = null;
    private static Item previousOffHandItem = null;
    private static boolean wasUsingBow = false;
    private static int bowPullCooldown = 0;
    // 挥砍音效状态
    private static boolean wasSwinging = false;
    // 盔甲音效状态
    private static int armorSoundCooldown = 0;
    private static double lastX = Double.NaN;
    private static double lastZ = Double.NaN;
    private static boolean initialized = false;
    // 跳跃音效防重复冷却（ticks）
    private static int jumpSoundCooldown = 0;

    /**
     * 玩家Tick事件 - 主逻辑入口
     */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        // 确保只在客户端渲染线程上执行音效逻辑（防止与C2ME等多线程模组冲突）
        if (!MINECRAFT.isSameThread()) return;

        LocalPlayer player = MINECRAFT.player;
        if (player == null) return;

        // 初始化选中的物品栏和盔甲音效状态
        if (selectedSlot == -1) {
            selectedSlot = player.getInventory().selected;
            previousMainHandItem = player.getMainHandItem().isEmpty() ? null : player.getMainHandItem().getItem();
            previousOffHandItem = player.getOffhandItem().isEmpty() ? null : player.getOffhandItem().getItem();
        }
        if (!initialized) {
            lastX = player.getX();
            lastZ = player.getZ();
            initialized = true;
        }

        // 检查音效总开关
        if (!Config.ENABLE_SOUNDS.getAsBoolean()) return;

        // 处理心跳声
        handleHeartbeat(player);

        // 处理饥饿声
        handleTummy(player);

        // 处理武器/工具切换音效
        handleToolbarSwitch(player);

        // 处理弓箭音效
        handleBowSound(player);

        // 处理挥砍音效
        handleSwingSound(player);

        // 处理盔甲行走音效
        handleArmorSound(player);

        // 更新冷却时间
        if (heartbeatCooldown > 0) heartbeatCooldown--;
        if (tummyCooldown > 0) tummyCooldown--;
        if (bowPullCooldown > 0) bowPullCooldown--;
        if (armorSoundCooldown > 0) armorSoundCooldown--;
        if (jumpSoundCooldown > 0) jumpSoundCooldown--;
    }

    /**
     * 玩家跳跃事件
     */
    @SubscribeEvent
    public static void onPlayerJump(LivingEvent.LivingJumpEvent event) {
        if (!(event.getEntity() instanceof LocalPlayer player)) return;
        if (jumpSoundCooldown > 0) return;

        if (!Config.ENABLE_SOUNDS.getAsBoolean()) return;
        if (!Config.ENABLE_JUMP_SOUND.getAsBoolean()) return;

        double volume = Config.JUMP_VOLUME.getAsDouble();
        playLocalSound(ModSounds.JUMP.get(), volume, 1.0f);
        jumpSoundCooldown = 60; // 1秒冷却，防止一次跳跃多次触发
    }

    /**
     * 玩家停止使用物品事件（用于弓箭松开音效）
     */
    @SubscribeEvent
    public static void onItemUseStop(LivingEntityUseItemEvent.Stop event) {
        if (!(event.getEntity() instanceof LocalPlayer player)) return;

        if (!Config.ENABLE_SOUNDS.getAsBoolean()) return;
        if (!Config.ENABLE_BOW_SOUNDS.getAsBoolean()) return;

        ItemStack stack = event.getItem();
        if (stack.getItem() instanceof BowItem) {
            double volume = Config.BOW_VOLUME.getAsDouble();
            playLocalSound(ModSounds.BOW_LOOSE.get(), volume, 1.0f);
        }
    }

    /**
     * 制作事件（监听玩家完成合成）
     */
    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (!(event.getEntity() instanceof LocalPlayer player)) return;

        if (!Config.ENABLE_SOUNDS.getAsBoolean()) return;
        if (!Config.ENABLE_CRAFTING_SOUND.getAsBoolean()) return;

        double volume = Config.CRAFTING_VOLUME.getAsDouble();
        playLocalSound(ModSounds.CRAFTING.get(), volume, 0.8f + RANDOM.nextFloat() * 0.4f);
    }

    /**
     * 处理心跳声（低血量时触发，血量越低频率越高）
     */
    private static void handleHeartbeat(LocalPlayer player) {
        if (!Config.ENABLE_HEARTBEAT.getAsBoolean()) return;

        // 创意模式不触发
        if (player.getAbilities().invulnerable) return;

        float maxHealth = player.getMaxHealth();
        float currentHealth = player.getHealth();
        double threshold = Config.HEARTBEAT_THRESHOLD.getAsDouble();

        // 判断是否低于阈值
        boolean isHurt = currentHealth <= maxHealth * threshold;

        if (isHurt && heartbeatCooldown <= 0) {
            // 计算血量百分比（0.0 - 1.0，越低越危险）
            float healthPercent = currentHealth / maxHealth;

            // 根据血量动态调整心跳间隔：血量越低，间隔越短
            // 阈值时（40%血量）：间隔 2 秒（40 ticks）
            // 0%血量时：间隔 0.5 秒（10 ticks）
            int minInterval = 10; // 最小间隔 0.5 秒
            int maxInterval = 40; // 最大间隔 2 秒
            int interval = (int) (maxInterval - (maxInterval - minInterval) * (1.0f - healthPercent / threshold));
            interval = Math.max(minInterval, Math.min(maxInterval, interval));

            // 播放心跳声
            double volume = Config.HEARTBEAT_VOLUME.getAsDouble();
            // 血量越低，音调越低
            float pitch = 0.8f + (float)(0.4f * (healthPercent / threshold));
            playLocalSound(ModSounds.HEARTBEAT.get(), volume, pitch);

            heartbeatCooldown = interval;
            wasHurt = true;
        } else if (!isHurt) {
            wasHurt = false;
        }
    }

    /**
     * 处理饥饿声（低饥饿值时触发）
     */
    private static void handleTummy(LocalPlayer player) {
        if (!Config.ENABLE_TUMMY.getAsBoolean()) return;

        // 创意模式不触发
        if (player.getAbilities().invulnerable) return;

        int foodLevel = player.getFoodData().getFoodLevel();
        int threshold = Config.TUMMY_THRESHOLD.getAsInt();

        // 判断是否低于阈值
        boolean isHungry = foodLevel <= threshold;

        if (isHungry && tummyCooldown <= 0) {
            // 播放肚子咕噜声
            double volume = Config.TUMMY_VOLUME.getAsDouble();
            playLocalSound(ModSounds.TUMMY.get(), volume, 0.8f + RANDOM.nextFloat() * 0.4f);

            // 饥饿值越低，播放越频繁
            // 饥饿值 0-2: 间隔 3-5 秒（60-100 ticks）
            // 饥饿值 3-5: 间隔 5-8 秒（100-160 ticks）
            // 饥饿值 6-8: 间隔 8-15 秒（160-300 ticks）
            int interval;
            if (foodLevel <= 2) {
                interval = 60 + RANDOM.nextInt(41); // 3-5 秒
            } else if (foodLevel <= 5) {
                interval = 100 + RANDOM.nextInt(61); // 5-8 秒
            } else {
                interval = 160 + RANDOM.nextInt(141); // 8-15 秒
            }

            tummyCooldown = interval;
            wasHungry = true;
        } else if (!isHungry) {
            wasHungry = false;
        }
    }

    /**
     * 处理武器/工具切换音效
     */
    private static void handleToolbarSwitch(LocalPlayer player) {
        if (!Config.ENABLE_WEAPON_SOUNDS.getAsBoolean()) return;

        int currentSlot = player.getInventory().selected;

        // 检测物品栏切换
        if (currentSlot != selectedSlot) {
            // 切换到新的物品栏，检查当前主手物品
            ItemStack mainHandStack = player.getMainHandItem();
            Item currentMainHand = mainHandStack.isEmpty() ? null : mainHandStack.getItem();

            // 即使是空物品栏也播放音效
            if (currentMainHand != null) {
                playEquipSound(currentMainHand, mainHandStack);
            } else {
                // 空物品栏播放通用音效
                playLocalSound(ModSounds.UTILITY_EQUIP.get(), Config.WEAPON_VOLUME.getAsDouble() * 0.3f, 0.8f + RANDOM.nextFloat() * 0.4f);
            }
        }

        // 检测副手物品切换
        ItemStack offHandStack = player.getOffhandItem();
        Item currentOffHand = offHandStack.isEmpty() ? null : offHandStack.getItem();
        if (currentOffHand != previousOffHandItem && currentOffHand != null) {
            playEquipSound(currentOffHand, offHandStack);
        }

        selectedSlot = currentSlot;
        previousMainHandItem = player.getMainHandItem().isEmpty() ? null : player.getMainHandItem().getItem();
        previousOffHandItem = currentOffHand;
    }

    /**
     * 播放装备音效
     */
    private static void playEquipSound(Item item, ItemStack stack) {
        if (item == null) return;

        double volume = Config.WEAPON_VOLUME.getAsDouble();

        if (item instanceof SwordItem) {
            playLocalSound(ModSounds.SWORD_EQUIP.get(), volume, 0.8f + RANDOM.nextFloat() * 0.4f);
        } else if (item instanceof DiggerItem || item instanceof ShieldItem) {
            playLocalSound(ModSounds.TOOL_EQUIP.get(), volume, 0.8f + RANDOM.nextFloat() * 0.4f);
        } else if (item instanceof BowItem || item instanceof CrossbowItem) {
            playLocalSound(ModSounds.BOW_EQUIP.get(), volume, 0.8f + RANDOM.nextFloat() * 0.4f);
        } else if (item instanceof ArmorItem) {
            playLocalSound(ModSounds.UTILITY_EQUIP.get(), volume, 0.8f + RANDOM.nextFloat() * 0.4f);
        } else if (item instanceof MaceItem) {
            // 重锤使用斧头音效
            playLocalSound(ModSounds.BLUNT_EQUIP.get(), volume, 0.8f + RANDOM.nextFloat() * 0.4f);
        } else if (item instanceof TridentItem) {
            // 三叉戟使用剑音效
            playLocalSound(ModSounds.SWORD_EQUIP.get(), volume, 0.8f + RANDOM.nextFloat() * 0.4f);
        } else {
            // 其他物品播放通用音效
            playLocalSound(ModSounds.UTILITY_EQUIP.get(), volume * 0.5f, 0.8f + RANDOM.nextFloat() * 0.4f);
        }
    }

    /**
     * 处理弓箭音效
     */
    private static void handleBowSound(LocalPlayer player) {
        if (!Config.ENABLE_BOW_SOUNDS.getAsBoolean()) return;

        ItemStack stack = player.getMainHandItem();
        boolean isUsingBow = stack.getItem() instanceof BowItem && player.isUsingItem();

        // 检测到开始拉弓
        if (isUsingBow && !wasUsingBow && bowPullCooldown <= 0) {
            double volume = Config.BOW_VOLUME.getAsDouble();
            playLocalSound(ModSounds.BOW_PULL.get(), volume, 0.8f + RANDOM.nextFloat() * 0.4f);
            bowPullCooldown = 20;
        }

        wasUsingBow = isUsingBow;
    }

    /**
     * 处理挥砍音效（当玩家挥动武器/工具且没有击中方块时播放）
     */
    private static void handleSwingSound(LocalPlayer player) {
        if (!Config.ENABLE_WEAPON_SOUNDS.getAsBoolean()) return;

        // 获取玩家当前的挥动进度 (attackAnim is a float in 1.21.1)
        float swingProgress = player.attackAnim;
        ItemStack mainHandStack = player.getMainHandItem();
        Item item = mainHandStack.isEmpty() ? null : mainHandStack.getItem();

        // 检测挥动动作：attackAnim 从 0 变为 > 0 表示开始挥动
        if (item != null && swingProgress > 0.0f && !wasSwinging) {
            // 使用射线检测判断是否击中方块
            double reach = MINECRAFT.gameMode.hasInfiniteItems() ? 6.0 : 4.5;
            HitResult hitResult = player.pick(reach, 1.0f, false);

            // 只有没有击中方块时才播放挥砍音效
            if (hitResult == null || hitResult.getType() != HitResult.Type.BLOCK) {
                double volume = Config.WEAPON_VOLUME.getAsDouble();
                SoundEvent swingSound = getSwingSound(item);
                if (swingSound != null) {
                    playLocalSound(swingSound, volume, 0.8f + RANDOM.nextFloat() * 0.4f);
                }
            }
        }

        wasSwinging = (swingProgress > 0.0f);
    }

    /**
     * 根据物品类型获取对应的挥砍音效
     * 原作设定：剑使用剑音效，所有其他工具（斧、镐、铲、锄）都使用钝器音效
     * 特殊武器：重锤使用斧头音效，三叉戟使用原版三叉戟铿锵音效
     */
    private static SoundEvent getSwingSound(Item item) {
        if (item instanceof SwordItem) {
            return ModSounds.SWORD_SWING.get();
        } else if (item instanceof AxeItem || item instanceof PickaxeItem || item instanceof ShovelItem || item instanceof HoeItem) {
            // 斧、镐、铲、锄都使用钝器音效
            return ModSounds.BLUNT_SWING.get();
        } else if (item instanceof MaceItem) {
            // 重锤使用钝器音效
            return ModSounds.BLUNT_SWING.get();
        } else if (item instanceof TridentItem) {
            // 三叉戟空挥使用原版三叉戟铿锵音效
            return SoundEvents.TRIDENT_THROW.value();
        }
        return null;
    }

    /**
     * 处理盔甲行走音效（根据穿戴的盔甲材质播放对应音效）
     */
    private static void handleArmorSound(LocalPlayer player) {
        if (!Config.ENABLE_ARMOR_SOUNDS.getAsBoolean()) return;

        // 只有在地面上且不在水中时才播放盔甲音效
        if (!player.onGround()) return;
        if (player.isInWaterOrBubble()) return;

        double dx = player.getX() - lastX;
        double dz = player.getZ() - lastZ;
        double distance = Math.sqrt(dx * dx + dz * dz);
        boolean isMoving = distance > 0.01;

        lastX = player.getX();
        lastZ = player.getZ();

        if (!isMoving) return;
        if (armorSoundCooldown > 0) return;

        EquipmentSlot[] armorSlots = {
                EquipmentSlot.HEAD,
                EquipmentSlot.CHEST,
                EquipmentSlot.LEGS,
                EquipmentSlot.FEET
        };

        int bestArmorTier = -1;

        for (EquipmentSlot slot : armorSlots) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.isEmpty()) continue;

            Item item = stack.getItem();
            if (!(item instanceof ArmorItem armorItem)) continue;

            int tier = getArmorTier(armorItem);
            if (tier > bestArmorTier) {
                bestArmorTier = tier;
            }
        }

        if (bestArmorTier >= 0) {
            SoundEvent armorSound = getArmorSoundByTier(bestArmorTier);
            if (armorSound != null) {
                double volume = Config.ARMOR_VOLUME.getAsDouble();
                float pitch = 0.9f + RANDOM.nextFloat() * 0.2f;
                playLocalSound(armorSound, volume, pitch);

                int interval = Config.ARMOR_INTERVAL.getAsInt();
                if (player.isSprinting()) {
                    interval = interval / 2;
                }
                armorSoundCooldown = interval;
            }
        }
    }

    /**
     * 获取盔甲材质的等级
     * 0: 皮革, 1: 锁链, 2: 金, 3: 铁, 4: 钻石, 5: 下界合金
     */
    private static int getArmorTier(ArmorItem armorItem) {
        Holder<SoundEvent> equipSound = armorItem.getEquipSound();

        if (equipSound.is(SoundEvents.ARMOR_EQUIP_LEATHER)) {
            return 0;
        } else if (equipSound.is(SoundEvents.ARMOR_EQUIP_CHAIN)) {
            return 1;
        } else if (equipSound.is(SoundEvents.ARMOR_EQUIP_GOLD)) {
            return 2;
        } else if (equipSound.is(SoundEvents.ARMOR_EQUIP_IRON)) {
            return 3;
        } else if (equipSound.is(SoundEvents.ARMOR_EQUIP_DIAMOND)) {
            return 4;
        } else if (equipSound.is(SoundEvents.ARMOR_EQUIP_NETHERITE)) {
            return 5;
        }

        return -1;
    }

    /**
     * 根据盔甲等级获取对应音效
     */
    private static SoundEvent getArmorSoundByTier(int tier) {
        return switch (tier) {
            case 0 -> SoundEvents.ARMOR_EQUIP_LEATHER.value();
            case 1 -> SoundEvents.ARMOR_EQUIP_CHAIN.value();
            case 2 -> SoundEvents.ARMOR_EQUIP_GOLD.value();
            case 3 -> SoundEvents.ARMOR_EQUIP_IRON.value();
            case 4 -> SoundEvents.ARMOR_EQUIP_DIAMOND.value();
            case 5 -> SoundEvents.ARMOR_EQUIP_NETHERITE.value();
            default -> null;
        };
    }

    /**
     * 播放音效的辅助方法 - 使用 playLocalSound 确保音效总是立即播放
     * 注意：此方法仅在 Dist.CLIENT 线程中调用，无需额外同步
     */
    private static void playLocalSound(SoundEvent sound, double volume, float pitch) {
        if (MINECRAFT.level != null && MINECRAFT.player != null) {
            MINECRAFT.level.playLocalSound(
                    MINECRAFT.player.getX(),
                    MINECRAFT.player.getY(),
                    MINECRAFT.player.getZ(),
                    sound,
                    SoundSource.PLAYERS,
                    (float) volume,
                    pitch,
                    false
            );
        }
    }
}
