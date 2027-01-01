package com.example.cheatmenu;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Runs on the server side (including the built-in singleplayer server). */
public final class CheatHandler {
    private static final Map<UUID, EnumSet<Cheat>> ACTIVE = new HashMap<>();

    public static void handle(CheatPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;
        // Only the world owner or an operator may cheat.
        if (!player.server.isSingleplayerOwner(player.getGameProfile()) && !player.hasPermissions(2)) {
            player.displayClientMessage(Component.translatable("msg.cheatmenu.denied"), true);
            return;
        }
        if (payload.id() < 0 || payload.id() >= Cheat.values().length) return;
        Cheat cheat = Cheat.values()[payload.id()];
        if (cheat.toggle) {
            EnumSet<Cheat> set = ACTIVE.computeIfAbsent(player.getUUID(), k -> EnumSet.noneOf(Cheat.class));
            boolean on = set.add(cheat);
            if (!on) {
                set.remove(cheat);
                disable(player, cheat);
            }
            message(player, cheat, on ? "msg.cheatmenu.on" : "msg.cheatmenu.off");
        } else {
            run(player, cheat);
            message(player, cheat, "msg.cheatmenu.done");
        }
    }

    private static void message(ServerPlayer player, Cheat cheat, String state) {
        player.displayClientMessage(Component.translatable(cheat.key()).append(": ")
                .append(Component.translatable(state)), true);
    }

    private static void disable(ServerPlayer player, Cheat cheat) {
        if (cheat.effect != null) player.removeEffect(cheat.effect);
        boolean survival = !player.isCreative() && !player.isSpectator();
        if (cheat == Cheat.FLY && survival) {
            player.getAbilities().mayfly = false;
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
        }
        if (cheat == Cheat.GOD && survival) {
            player.getAbilities().invulnerable = false;
            player.onUpdateAbilities();
        }
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        EnumSet<Cheat> set = ACTIVE.get(player.getUUID());
        if (set == null) return;
        for (Cheat cheat : set) {
            if (cheat.effect != null) {
                MobEffectInstance current = player.getEffect(cheat.effect);
                if (current == null || current.getDuration() < 300) {
                    player.addEffect(new MobEffectInstance(cheat.effect, 400, cheat.amplifier, false, false));
                }
                continue;
            }
            switch (cheat) {
                case FLY -> {
                    if (!player.getAbilities().mayfly) {
                        player.getAbilities().mayfly = true;
                        player.onUpdateAbilities();
                    }
                }
                case GOD -> {
                    if (!player.getAbilities().invulnerable) {
                        player.getAbilities().invulnerable = true;
                        player.onUpdateAbilities();
                    }
                }
                case NO_FALL -> player.fallDistance = 0;
                case NO_HUNGER -> {
                    player.getFoodData().setFoodLevel(20);
                    player.getFoodData().setSaturation(5);
                }
                case MAGNET -> {
                    for (ItemEntity item : player.serverLevel().getEntitiesOfClass(
                            ItemEntity.class, player.getBoundingBox().inflate(10))) {
                        item.setNoPickUpDelay();
                        item.teleportTo(player.getX(), player.getY(), player.getZ());
                    }
                }
                default -> { }
            }
        }
    }

    private static void run(ServerPlayer player, Cheat cheat) {
        ServerLevel level = player.serverLevel();
        switch (cheat) {
            case HEAL -> {
                player.setHealth(player.getMaxHealth());
                player.getFoodData().setFoodLevel(20);
                player.clearFire();
            }
            case CLEAR_EFFECTS -> player.removeAllEffects();
            case DIAMONDS -> give(player, Items.DIAMOND, 64);
            case NETHERITE -> give(player, Items.NETHERITE_INGOT, 16);
            case GOLDEN_APPLES -> give(player, Items.ENCHANTED_GOLDEN_APPLE, 8);
            case XP -> player.giveExperienceLevels(30);
            case REPAIR -> {
                ItemStack held = player.getMainHandItem();
                if (held.isDamageableItem()) held.setDamageValue(0);
            }
            case DAY -> level.getServer().overworld().setDayTime(1000);
            case NIGHT -> level.getServer().overworld().setDayTime(13000);
            case CLEAR_WEATHER -> level.getServer().overworld().setWeatherParameters(12000, 0, false, false);
            case RAIN -> level.getServer().overworld().setWeatherParameters(0, 12000, true, false);
            case KILL_MONSTERS -> level.getEntitiesOfClass(Monster.class, player.getBoundingBox().inflate(32))
                    .forEach(Monster::kill);
            case TO_SURFACE -> {
                if (level.dimensionType().hasCeiling()) return;
                int x = player.getBlockX();
                int z = player.getBlockZ();
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
                if (y <= level.getMinBuildHeight()) return;
                player.fallDistance = 0;
                player.teleportTo(x + 0.5, y, z + 0.5);
            }
            default -> { }
        }
    }

    private static void give(ServerPlayer player, Item item, int count) {
        ItemStack stack = new ItemStack(item, count);
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }

    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        EnumSet<Cheat> set = ACTIVE.remove(player.getUUID());
        if (set != null) set.forEach(cheat -> disable(player, cheat));
    }
}
