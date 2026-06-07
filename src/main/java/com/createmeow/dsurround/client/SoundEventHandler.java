package com.createmeow.dsurround.client;

import com.createmeow.dsurround.Config;
import com.createmeow.dsurround.Constants;
import com.createmeow.dsurround.ModSounds;
import com.createmeow.dsurround.dsurround;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.bus.api.SubscribeEvent;

import java.util.Random;

public class SoundEventHandler {

    private static final Minecraft MINECRAFT = Minecraft.getInstance();
    private static final Random RANDOM = new Random();

    // 物品切换追踪
    private int previousSelectedSlot = -1;
    private ItemStack previousMainHand = ItemStack.EMPTY;

    // 冷却
    private int armorSoundCooldown = 0;
    private int jumpSoundCooldown = 0;

    // 位置追踪（盔甲走路）
    private double lastX = 0;
    private double lastZ = 0;

    // 弓箭拉弦状态
    private int bowPullTick = 0;
    private boolean wasBowDrawn = false;

    // 挥舞检测
    private boolean wasSwinging = false;
    private boolean armorInitialized = false;

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof LocalPlayer player)) return;
        if (MINECRAFT.level == null) return;

        // 递减冷却
        if (armorSoundCooldown > 0) armorSoundCooldown--;
        if (jumpSoundCooldown > 0) jumpSoundCooldown--;

        if (!Config.COMMON.ENABLE_SOUNDS.getAsBoolean()) return;

        // 处理心跳
        handleHeartbeat(player);

        // 处理饥饿
        handleTummy(player);

        // 处理跳跃（已改为 LivingJumpEvent）

        // 处理物品切换
        handleToolbarSwitch(player);

        // 处理武器挥舞
        handleSwingSound(player);

        // 处理盔甲走路音效
        handleArmorSound(player);
    }

    // ==================== 心跳音效 ====================
    private void handleHeartbeat(LocalPlayer player) {
        if (!Config.COMMON.ENABLE_HEARTBEAT.getAsBoolean()) return;

        float health = player.getHealth();
        float maxHealth = player.getMaxHealth();
        float healthRatio = health / maxHealth;

        boolean shouldPlay = healthRatio < (float) (double) Config.COMMON.HEARTBEAT_THRESHOLD.get();

        if (shouldPlay) {
            // 血量越低频率越高
            float t = healthRatio / (float) (double) Config.COMMON.HEARTBEAT_THRESHOLD.get();
            int interval = 20 + (int) (80 * Math.min(t, 1.0f));

            // 使用 tick 计数器，在 tick 中播放
            if (player.tickCount % interval == 0) {
                double volume = Config.COMMON.HEARTBEAT_VOLUME.getAsDouble();
                playLocalSound(ModSounds.HEARTBEAT.get(), volume, 1.0f);
            }
        }
    }

    // ==================== 饥饿音效 ====================
    private void handleTummy(LocalPlayer player) {
        if (!Config.COMMON.ENABLE_TUMMY.getAsBoolean()) return;

        FoodData foodData = player.getFoodData();
        int foodLevel = foodData.getFoodLevel();
        float foodRatio = foodLevel / 20.0f;

        boolean shouldPlay = foodRatio < (float) (double) Config.COMMON.TUMMY_THRESHOLD.get();

        if (shouldPlay) {
            float t = foodRatio / (float) (double) Config.COMMON.TUMMY_THRESHOLD.get();
            int interval = 40 + (int) (160 * Math.min(t, 1.0f));

            if (player.tickCount % interval == 0) {
                double volume = Config.COMMON.TUMMY_VOLUME.getAsDouble();
                playLocalSound(ModSounds.TUMMY.get(), volume, 1.0f);
            }
        }
    }

    // ==================== 跳跃音效（使用 LivingJumpEvent 事件，与上一版一致）====================
    @SubscribeEvent
    public void onPlayerJump(LivingEvent.LivingJumpEvent event) {
        if (!(event.getEntity() instanceof LocalPlayer player)) return;
        if (!Config.COMMON.ENABLE_JUMP_SOUND.getAsBoolean()) return;
        if (shouldDisableForDS()) return;
        if (jumpSoundCooldown > 0) return;

        double volume = Config.COMMON.JUMP_VOLUME.getAsDouble();
        playLocalSound(ModSounds.JUMP.get(), volume, 1.0f);
        jumpSoundCooldown = 5; // 冷却防止重复触发
    }

    // ==================== 物品切换音效 ====================
    private void handleToolbarSwitch(LocalPlayer player) {
        if (!Config.COMMON.ENABLE_WEAPON_EQUIP.getAsBoolean()) return;
        if (shouldDisableForDS()) return;

        int currentSlot = player.getInventory().selected;

        // 使用槽位检测（与上一版一致），槽位变化一定表示切换
        if (currentSlot != previousSelectedSlot) {
            previousSelectedSlot = currentSlot;

            ItemStack current = player.getMainHandItem();
            if (current.isEmpty()) {
                // 切换到空槽：受 ENABLE_EMPTY_SLOT_EQUIP 控制
                if (Config.COMMON.ENABLE_EMPTY_SLOT_EQUIP.getAsBoolean()) {
                    playEquipSound(null, current);
                }
            } else {
                playEquipSound(current.getItem(), current);
            }
            // 更新 previousMainHand 供其他逻辑使用
            previousMainHand = current.copy();
        }
    }

    // ==================== 武器挥舞音效 ====================
    private void handleSwingSound(LocalPlayer player) {
        if (!Config.COMMON.ENABLE_WEAPON_SWING.getAsBoolean()) return;
        if (shouldDisableForDS()) return;

        float swingProgress = player.getAttackAnim(0);
        ItemStack mainHandStack = player.getMainHandItem();

        // 检测挥动动作：getAttackAnim 从 0 变为 > 0 表示开始挥动
        if (!mainHandStack.isEmpty() && swingProgress > 0.0f && !wasSwinging) {
            // 使用射线检测判断是否击中方块（与上一版行为一致）
            double reach = MINECRAFT.gameMode.hasInfiniteItems() ? 6.0 : 4.5;
            HitResult hitResult = player.pick(reach, 1.0f, false);

            // 只有没有击中方块时才播放挥砍音效
            if (hitResult == null || hitResult.getType() != HitResult.Type.BLOCK) {
                Item item = mainHandStack.getItem();
                SoundEvent swingSound = getSwingSound(item);
                if (swingSound != null) {
                    double volume = Config.COMMON.WEAPON_SWING_VOLUME.getAsDouble() * 1.5;
                    playLocalSound(swingSound, volume, 0.8f + RANDOM.nextFloat() * 0.4f);
                }
            }
        }

        wasSwinging = (swingProgress > 0.0f);
    }

    /**
     * 根据物品类型获取对应的挥砍音效（与上一版一致）
     * 原作设定：剑使用剑音效，所有其他工具（镐、斧、铲、锄）都使用钝器音效
     * 同时检查各个类型的独立开关
     */
    private static SoundEvent getSwingSound(Item item) {
        if (item instanceof SwordItem) {
            if (!Config.COMMON.ENABLE_SWORD_SWING.getAsBoolean()) return null;
            return ModSounds.SWORD_SWING.get();
        } else if (item instanceof AxeItem || item instanceof PickaxeItem || item instanceof ShovelItem || item instanceof HoeItem) {
            // 斧、镐、铲、锄都使用钝器音效（与上一版一致）
            if (!Config.COMMON.ENABLE_BLUNT_SWING.getAsBoolean()) return null;
            return ModSounds.BLUNT_SWING.get();
        } else if (item instanceof MaceItem) {
            if (!Config.COMMON.ENABLE_BLUNT_SWING.getAsBoolean()) return null;
            return ModSounds.BLUNT_SWING.get();
        } else if (item instanceof TridentItem) {
            if (!Config.COMMON.ENABLE_TRIDENT_SWING.getAsBoolean()) return null;
            return SoundEvents.TRIDENT_THROW.value();
        }
        return null;
    }

    // ==================== 盔甲走路音效 ====================
    private void handleArmorSound(LocalPlayer player) {
        if (!Config.COMMON.ENABLE_ARMOR_SOUNDS.getAsBoolean()) return;
        if (shouldDisableForDS()) return;
        if (armorSoundCooldown > 0) return;
        if (!player.onGround()) return;
        if (player.isInWaterOrBubble()) return;
        if (player.isSpectator()) return;

        // 首次运行时初始化位置，避免在 spawn 时触发音效
        if (!armorInitialized) {
            lastX = player.getX();
            lastZ = player.getZ();
            armorInitialized = true;
            return;
        }

        double dx = player.getX() - lastX;
        double dz = player.getZ() - lastZ;
        double distance = Math.sqrt(dx * dx + dz * dz);

        boolean isMoving = distance > 0.01;
        lastX = player.getX();
        lastZ = player.getZ();

        if (!isMoving) return;

        // 检测盔甲
        EquipmentSlot[] armorSlots = {
                EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET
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
                double volume = Config.COMMON.ARMOR_VOLUME.getAsDouble();
                float pitch = 0.9f + RANDOM.nextFloat() * 0.2f;

                // 疾跑时频率更高
                int interval = Config.COMMON.ARMOR_INTERVAL.get();
                if (player.isSprinting()) {
                    interval = Math.max(interval / 2, 5);
                }
                armorSoundCooldown = interval;

                playLocalSound(armorSound, volume, pitch);
            }
        }
    }

    private static int getArmorTier(ArmorItem armorItem) {
        SoundEvent equipSound = armorItem.getEquipSound().value();
        String path = equipSound.getLocation().getPath();

        if (path.contains("leather")) return 0;
        if (path.contains("chain")) return 1;
        if (path.contains("gold")) return 2;
        if (path.contains("iron")) return 3;
        if (path.contains("diamond")) return 4;
        if (path.contains("netherite")) return 5;

        return -1;
    }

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

    // ==================== 弓箭音效 ====================
    @SubscribeEvent
    public void onBowStart(LivingEntityUseItemEvent.Start event) {
        if (!(event.getEntity() instanceof LocalPlayer)) return;
        if (!Config.COMMON.ENABLE_BOW_SOUNDS.getAsBoolean()) return;
        if (shouldDisableForDS()) return;

        ItemStack stack = event.getItem();
        if (stack.getItem() instanceof BowItem || stack.getItem() instanceof CrossbowItem) {
            wasBowDrawn = true;
            bowPullTick = 0;
        }
    }

    @SubscribeEvent
    public void onBowTick(LivingEntityUseItemEvent.Tick event) {
        if (!(event.getEntity() instanceof LocalPlayer)) return;
        if (!Config.COMMON.ENABLE_BOW_SOUNDS.getAsBoolean()) return;
        if (shouldDisableForDS()) return;

        ItemStack stack = event.getItem();
        if (stack.getItem() instanceof BowItem || stack.getItem() instanceof CrossbowItem) {
            bowPullTick++;
            // 每 5 tick 播放一次拉弦音
            if (bowPullTick % 5 == 0) {
                double volume = Config.COMMON.BOW_VOLUME.getAsDouble();
                int useDuration = event.getDuration();
                int maxDuration = stack.getUseDuration(event.getEntity());
                float progress = 1.0f - (float) useDuration / maxDuration;
                float pitch = 0.5f + progress * 0.5f;
                playLocalSound(ModSounds.BOW_PULL.get(), volume * 0.6, pitch);
            }
        }
    }

    @SubscribeEvent
    public void onBowStop(LivingEntityUseItemEvent.Stop event) {
        if (!(event.getEntity() instanceof LocalPlayer)) return;
        if (!Config.COMMON.ENABLE_BOW_SOUNDS.getAsBoolean()) return;
        if (shouldDisableForDS()) return;

        ItemStack stack = event.getItem();
        if (stack.getItem() instanceof BowItem || stack.getItem() instanceof CrossbowItem) {
            if (wasBowDrawn) {
                wasBowDrawn = false;
                double volume = Config.COMMON.BOW_VOLUME.getAsDouble();
                int useDuration = event.getDuration();
                int maxDuration = stack.getUseDuration(event.getEntity());
                float progress = 1.0f - (float) useDuration / maxDuration;
                // 松弦音效
                playLocalSound(ModSounds.BOW_LOOSE.get(), volume, 0.8f + progress * 0.4f);
            }
        }
    }

    // ==================== 合成音效 ====================
    @SubscribeEvent
    public void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (!(event.getEntity() instanceof LocalPlayer player)) return;
        if (!Config.COMMON.ENABLE_CRAFTING_SOUND.getAsBoolean()) return;

        double volume = Config.COMMON.CRAFTING_VOLUME.getAsDouble();

        // 随机选择三种合成音效之一
        SoundEvent[] craftingSounds = {
                ModSounds.CRAFT_HAMMER.get(),
                ModSounds.CRAFT_SAND.get(),
                ModSounds.CRAFT_SAW.get()
        };
        SoundEvent sound = craftingSounds[RANDOM.nextInt(craftingSounds.length)];

        playLocalSound(sound, volume, 0.8f + RANDOM.nextFloat() * 0.4f);
    }

    // ==================== 播放音效工具方法 ====================
    private static void playLocalSound(SoundEvent sound, double volume, float pitch) {
        if (MINECRAFT.level == null || MINECRAFT.player == null) return;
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

    // ==================== 物品分类播放音效 ====================
    private static void playEquipSound(Item item, ItemStack stack) {
        double volume = Config.COMMON.WEAPON_EQUIP_VOLUME.getAsDouble();

        if (item == null) {
            // 空槽切换（已由 handleToolbarSwitch 中的 ENABLE_EMPTY_SLOT_EQUIP 控制，这里直接返回）
            return;
        }

        if (item instanceof SwordItem) {
            if (!Config.COMMON.ENABLE_SWORD_EQUIP.getAsBoolean()) return;
            playLocalSound(ModSounds.SWORD_EQUIP.get(), volume, 0.8f + RANDOM.nextFloat() * 0.4f);
        } else if (item instanceof AxeItem) {
            // 斧子使用钝器音效 (blunt_draw)
            if (!Config.COMMON.ENABLE_AXE_EQUIP.getAsBoolean()) return;
            playLocalSound(ModSounds.BLUNT_EQUIP.get(), volume, 0.8f + RANDOM.nextFloat() * 0.4f);
        } else if (item instanceof PickaxeItem || item instanceof ShovelItem || item instanceof HoeItem || item instanceof ShieldItem) {
            if (!Config.COMMON.ENABLE_TOOL_EQUIP.getAsBoolean()) return;
            playLocalSound(ModSounds.TOOL_EQUIP.get(), volume, 0.8f + RANDOM.nextFloat() * 0.4f);
        } else if (item instanceof BowItem || item instanceof CrossbowItem) {
            if (!Config.COMMON.ENABLE_BOW_EQUIP.getAsBoolean()) return;
            playLocalSound(ModSounds.BOW_EQUIP.get(), volume, 0.8f + RANDOM.nextFloat() * 0.4f);
        } else if (item instanceof MaceItem) {
            if (!Config.COMMON.ENABLE_MACE_EQUIP.getAsBoolean()) return;
            playLocalSound(ModSounds.BLUNT_EQUIP.get(), volume, 0.8f + RANDOM.nextFloat() * 0.4f);
        } else if (item instanceof TridentItem) {
            if (!Config.COMMON.ENABLE_TRIDENT_EQUIP.getAsBoolean()) return;
            playLocalSound(ModSounds.SWORD_EQUIP.get(), volume, 0.8f + RANDOM.nextFloat() * 0.4f);
        } else if (item instanceof net.minecraft.world.item.PotionItem) {
            // 药水 slosh 音源录制电平偏低，提高音量
            if (!Config.COMMON.ENABLE_POTION_EQUIP.getAsBoolean()) return;
            playLocalSound(ModSounds.POTION_EQUIP.get(), volume * 4.0, 0.8f + RANDOM.nextFloat() * 0.4f);
        } else {
            if (!Config.COMMON.ENABLE_UTILITY_EQUIP.getAsBoolean()) return;
            playLocalSound(ModSounds.UTILITY_EQUIP.get(), volume * 0.5f, 0.8f + RANDOM.nextFloat() * 0.4f);
        }
    }

    // ==================== DynamicSurroundings 检测 ====================
    private static boolean shouldDisableForDS() {
        return Config.COMMON.AUTO_DISABLE_FOR_DS.getAsBoolean() && DynamicSurroundingsDetector.isDSLoaded();
    }
}