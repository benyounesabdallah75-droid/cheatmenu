package com.example.cheatmenu;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;

/** The 26 functions. Toggles stay on until pressed again. */
public enum Cheat {
    FLY(true), GOD(true), NO_FALL(true), SPEED(true, MobEffects.MOVEMENT_SPEED, 2),
    JUMP(true, MobEffects.JUMP, 2), NIGHT_VISION(true, MobEffects.NIGHT_VISION, 0),
    WATER_BREATHING(true, MobEffects.WATER_BREATHING, 0), FIRE_RESISTANCE(true, MobEffects.FIRE_RESISTANCE, 0),
    HASTE(true, MobEffects.DIG_SPEED, 4), STRENGTH(true, MobEffects.DAMAGE_BOOST, 4),
    NO_HUNGER(true), INVISIBLE(true, MobEffects.INVISIBILITY, 0), MAGNET(true),
    HEAL(false), CLEAR_EFFECTS(false), DIAMONDS(false), NETHERITE(false), GOLDEN_APPLES(false),
    XP(false), REPAIR(false), DAY(false), NIGHT(false), CLEAR_WEATHER(false), RAIN(false),
    KILL_MONSTERS(false), TO_SURFACE(false);

    public final boolean toggle;
    public final Holder<MobEffect> effect;
    public final int amplifier;

    Cheat(boolean toggle) { this(toggle, null, 0); }

    Cheat(boolean toggle, Holder<MobEffect> effect, int amplifier) {
        this.toggle = toggle;
        this.effect = effect;
        this.amplifier = amplifier;
    }

    public String key() { return "cheat.cheatmenu." + name().toLowerCase(java.util.Locale.ROOT); }
}
