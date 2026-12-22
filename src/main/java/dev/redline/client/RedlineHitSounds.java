package dev.redline.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

/** Original hit sound effects downloaded and packaged by the build. */
public final class RedlineHitSounds {
    private static final Map<Integer, Float> LAST_HEALTH = new HashMap<>();
    private static final Map<Integer, Integer> LAST_HURT_TIME = new HashMap<>();
    // Targets explicitly attacked by the local player; damage from other players/world events is ignored.
    private static final Map<Integer, Integer> RECENT_LOCAL_ATTACKS = new HashMap<>();

    // One hit sound at a time, with a 300 ms minimum interval. Dropped triggers are never queued.
    private static final long COOLDOWN_NANOS = 300_000_000L;
    private static long nextAllowedPlayNanos = 0L;
    private static PositionedSoundInstance activeSound;

    private static final String[] STYLE_NAMES = {
            "UwU", "Metal Hit", "Vine Boom", "Bruh",
            "Metal Pipe", "Windows XP Error", "Roblox Oof", "Discord Ping",
            "Among Us", "Emotional Damage", "Airhorn", "Bonk",
            "GTA Wasted", "Fart", "Anime Wow", "To Be Continued",
            "Oh Baby A Triple", "Sad Violin", "John Cena", "Minecraft Critical", "Minecraft Anvil"
    };

    private static final SoundEvent[] SOUNDS = {
            sound("uwu"), sound("metal_hit"), sound("vine_boom"), sound("bruh"),
            sound("metal_pipe"), sound("windows_error"), sound("oof"), sound("discord"),
            sound("amongus"), sound("emotional_damage"), sound("airhorn"), sound("bonk"),
            sound("gta_wasted"), sound("fart"), sound("anime_wow"), sound("to_be_continued"),
            sound("triple"), sound("sad_violin"), sound("john_cena"),
            SoundEvent.of(Identifier.of("minecraft", "entity.player.attack.crit")),
            SoundEvent.of(Identifier.of("minecraft", "block.anvil.land"))
    };

    private static SoundEvent sound(String name) {
        return SoundEvent.of(Identifier.of("redlineclient", "hit." + name));
    }

    private RedlineHitSounds() {}

    public static void register() {
        LAST_HEALTH.clear();
        LAST_HURT_TIME.clear();
        RECENT_LOCAL_ATTACKS.clear();
        activeSound = null;
        nextAllowedPlayNanos = 0L;
    }

    public static void recordLocalAttack(Entity target, MinecraftClient client) {
        if (target == null || client == null || client.player == null) return;
        int id = target.getId();
        RECENT_LOCAL_ATTACKS.put(id, client.player.age);

        // Snapshot the target at attack time. Without this baseline, the first
        // damage update can be missed when the entity was not in the 16-block
        // polling set on the previous client tick.
        if (target instanceof LivingEntity living && !living.isRemoved()) {
            LAST_HEALTH.put(id, living.getHealth());
            LAST_HURT_TIME.put(id, living.hurtTime);
        }
    }

    public static void tick(MinecraftClient client) {
        if (client == null || client.player == null || client.world == null
                || !(RedlineConfig.hitSounds || RedlineConfig.hitParticles || RedlineConfig.damageIndicator || RedlineConfig.killEffect || RedlineConfig.comboCounter)) {
            LAST_HEALTH.clear();
            LAST_HURT_TIME.clear();
            RECENT_LOCAL_ATTACKS.clear();
            return;
        }

        for (LivingEntity entity : client.world.getEntitiesByClass(
                LivingEntity.class, client.player.getBoundingBox().expand(16.0),
                living -> living != client.player && !living.isRemoved())) {
            int id = entity.getId();
            float health = entity.getHealth();
            Float previousHealth = LAST_HEALTH.put(id, health);
            int hurtTime = entity.hurtTime;
            Integer previousHurtTime = LAST_HURT_TIME.put(id, hurtTime);

            // Play only on a fresh hurt-time edge or a confirmed health decrease.
            boolean tookHit = previousHurtTime != null && hurtTime > 0
                    && (previousHurtTime == 0 || hurtTime > previousHurtTime);
            boolean lostHealth = previousHealth != null && health < previousHealth - 0.01F;
            if (tookHit || lostHealth) {
                float damage = previousHealth == null ? 0.0F : Math.max(0.0F, previousHealth - health);
                if (RedlineConfig.hitParticles) {
                    for (int particle = 0; particle < 5; particle++) {
                        double angle = Math.PI * 2.0 * particle / 5.0;
                        client.particleManager.addParticle(net.minecraft.particle.ParticleTypes.CRIT,
                                entity.getX() + Math.cos(angle) * 0.25, entity.getY() + entity.getHeight() * 0.55,
                                entity.getZ() + Math.sin(angle) * 0.25, Math.cos(angle) * 0.08, 0.06, Math.sin(angle) * 0.08);
                    }
                }
                if (RedlineConfig.killEffect && previousHealth != null && previousHealth > 0.0F && health <= 0.0F) {
                    for (int particle = 0; particle < 18; particle++) {
                        double angle = Math.PI * 2.0 * particle / 18.0;
                        client.particleManager.addParticle(net.minecraft.particle.ParticleTypes.TOTEM_OF_UNDYING,
                                entity.getX(), entity.getY() + entity.getHeight() * 0.5, entity.getZ(),
                                Math.cos(angle) * 0.12, 0.10, Math.sin(angle) * 0.12);
                    }
                }
                Integer attackTick = RECENT_LOCAL_ATTACKS.get(id);
                boolean damagedByLocalPlayer = attackTick != null && client.player.age - attackTick >= 0
                        && client.player.age - attackTick <= 10;
                if (damagedByLocalPlayer) RedlineHud.recordConfirmedHit(damage);
                if (RedlineConfig.hitSounds && damagedByLocalPlayer) playSelected(client);
            }
        }

        RECENT_LOCAL_ATTACKS.entrySet().removeIf(entry -> client.player.age - entry.getValue() > 10
                || client.player.age - entry.getValue() < 0);

        if (LAST_HEALTH.size() > 512) {
            LAST_HEALTH.clear();
            LAST_HURT_TIME.clear();
        }
    }

    public static void playPreview() {
        // Preview must also work from menus where no player/world exists.
        playSelected(MinecraftClient.getInstance(), true);
    }

    public static String getStyleName() {
        return getStyleName(RedlineConfig.hitSoundStyle);
    }

    public static String getStyleName(int index) {
        return STYLE_NAMES[Math.floorMod(index, STYLE_NAMES.length)];
    }

    public static int getStyleCount() {
        return STYLE_NAMES.length;
    }

    private static void playSelected(MinecraftClient client) {
        playSelected(client, false);
    }

    private static void playSelected(MinecraftClient client, boolean preview) {
        if (client == null || client.getSoundManager() == null) return;
        int index = Math.floorMod(RedlineConfig.hitSoundStyle, SOUNDS.length);
        float volume = Math.max(0.0F, Math.min(1.0F, RedlineConfig.hitSoundVolume));
        if (volume <= 0.0F) return;

        long now = System.nanoTime();
        // A preview is an explicit user action: don't let the hit cooldown or
        // a previous clip silently swallow it. Normal combat sounds stay throttled.
        if (!preview) {
            if (activeSound != null && client.getSoundManager().isPlaying(activeSound)) return;
            if (now < nextAllowedPlayNanos) return;
        }

        // UI/master playback is independent of target distance and works in menus.
        activeSound = PositionedSoundInstance.ui(SOUNDS[index], 1.0F, volume);
        client.getSoundManager().play(activeSound);
        nextAllowedPlayNanos = now + COOLDOWN_NANOS;
    }
}
