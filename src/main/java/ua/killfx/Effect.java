package ua.killfx;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.*;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.concurrent.ThreadLocalRandom;

public enum Effect {
    LIGHTNING("Молния", "Разряд с неба и искры", 14),
    SOUL("Душа", "Душа улетает по спирали", 40),
    BLOOD("Кровь", "Брызги и капли", 8),
    FROST("Лёд", "Тело разлетается на осколки", 10),
    FIRE("Инферно", "Огненный столб и дым", 24),
    MELLSTROY("Меллстрой", "Денежный дождь: золото и изумруды", 50);

    public final String title, info;
    public final int duration;

    Effect(String title, String info, int duration) {
        this.title = title; this.info = info; this.duration = duration;
    }

    public void tick(ClientLevel level, Vec3 p, int t) {
        double x = p.x, y = p.y, z = p.z;
        switch (this) {
            case LIGHTNING -> {
                if (t == 0) {
                    sound(level, p, SoundEvents.LIGHTNING_BOLT_IMPACT, 1f, 1f);
                    sound(level, p, SoundEvents.LIGHTNING_BOLT_THUNDER, 0.6f, 1.2f);
                }
                if (t == 0 || t == 4) { // ломаная молния
                    double bx = x, bz = z;
                    for (double h = 0; h < 8; h += 0.6) {
                        double nx = bx + rnd(0.45), nz = bz + rnd(0.45);
                        for (int i = 0; i < 4; i++) {
                            double k = i / 4.0;
                            add(level, ParticleTypes.END_ROD, bx + (nx - bx) * k, y + h + 0.6 * k, bz + (nz - bz) * k, 0, 0, 0);
                        }
                        bx = nx; bz = nz;
                    }
                }
                for (int i = 0; i < n(6); i++)
                    add(level, ParticleTypes.ELECTRIC_SPARK, x, y + 0.2, z, rnd(1.2), rnd(0.6), rnd(1.2));
            }
            case SOUL -> {
                if (t == 0) sound(level, p, SoundEvents.BEACON_DEACTIVATE, 0.8f, 1.6f);
                double a = t * 0.45, r = 0.6 * (1 - t / 50.0), h = y + 0.3 + t * 0.08;
                add(level, ParticleTypes.SOUL_FIRE_FLAME, x + Math.cos(a) * r, h, z + Math.sin(a) * r, 0, 0.01, 0);
                add(level, ParticleTypes.SOUL_FIRE_FLAME, x - Math.cos(a) * r, h, z - Math.sin(a) * r, 0, 0.01, 0);
                if (t % 4 == 0) add(level, ParticleTypes.SOUL, x, h, z, 0, 0.06, 0);
            }
            case BLOOD -> {
                if (t == 0) sound(level, p, SoundEvents.PLAYER_HURT, 1f, 0.6f);
                if (t > 2) return;
                ParticleOptions drop = new BlockParticleOption(ParticleTypes.BLOCK,
                        net.minecraft.world.level.block.Blocks.REDSTONE_BLOCK.defaultBlockState());
                ParticleOptions mist = new DustParticleOptions(0x8A0303, 1.4f);
                for (int i = 0; i < n(25); i++) {
                    add(level, drop, x + rnd(0.3), y + 1 + rnd(0.6), z + rnd(0.3), rnd(3), rnd(3), rnd(3));
                    add(level, mist, x + rnd(0.7), y + 1 + rnd(0.8), z + rnd(0.7), 0, 0, 0);
                }
            }
            case FROST -> {
                if (t == 0) sound(level, p, SoundEvents.GLASS_BREAK, 1f, 0.8f);
                if (t == 0) {
                    ParticleOptions ice = new BlockParticleOption(ParticleTypes.BLOCK,
                            net.minecraft.world.level.block.Blocks.BLUE_ICE.defaultBlockState());
                    for (int i = 0; i < n(60); i++)
                        add(level, ice, x + rnd(0.3), y + 0.9 + rnd(0.9), z + rnd(0.3), rnd(2), rnd(2), rnd(2));
                }
                for (int i = 0; i < n(3); i++)
                    add(level, ParticleTypes.SNOWFLAKE, x + rnd(0.6), y + 1 + rnd(0.8), z + rnd(0.6), rnd(0.1), 0, rnd(0.1));
            }
            case FIRE -> {
                if (t == 0) sound(level, p, SoundEvents.FIRECHARGE_USE, 1f, 0.7f);
                for (int i = 0; i < n(5); i++)
                    add(level, ParticleTypes.FLAME, x + rnd(0.4), y + rnd(0.2), z + rnd(0.4), rnd(0.03), 0.08 + Math.random() * 0.12, rnd(0.03));
                if (t % 3 == 0) add(level, ParticleTypes.LARGE_SMOKE, x, y + 1.5, z, rnd(0.05), 0.07, rnd(0.05));
                if (t % 5 == 0) add(level, ParticleTypes.LAVA, x, y + 0.2, z, 0, 0, 0);
            }
            case MELLSTROY -> {
                if (t == 0) sound(level, p, SoundEvents.PLAYER_LEVELUP, 1f, 1f);
                if (t % 10 == 0) sound(level, p, SoundEvents.EXPERIENCE_ORB_PICKUP, 0.7f, 0.8f + t / 100f);
                ParticleOptions gold = new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.GOLD_INGOT));
                ParticleOptions cash = new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.EMERALD));
                for (int i = 0; i < n(3); i++) {
                    add(level, gold, x + rnd(2), y + 3 + rnd(0.5), z + rnd(2), rnd(0.05), 0, rnd(0.05));
                    add(level, cash, x + rnd(2), y + 3 + rnd(0.5), z + rnd(2), rnd(0.05), 0, rnd(0.05));
                }
                if (t % 5 == 0) add(level, ParticleTypes.TOTEM_OF_UNDYING, x, y + 1, z, rnd(0.6), 0.4, rnd(0.6));
            }
        }
    }

    /** случайное число от -s/2 до s/2 */
    private static double rnd(double s) { return (ThreadLocalRandom.current().nextDouble() - 0.5) * s; }

    /** количество частиц с учётом настройки качества */
    private static int n(int base) { return Math.max(1, base * Config.quality / 2); }

    private static void add(ClientLevel l, ParticleOptions o, double x, double y, double z, double vx, double vy, double vz) {
        l.addParticle(o, x, y, z, vx, vy, vz);
    }

    private static void sound(ClientLevel l, Vec3 p, SoundEvent s, float volume, float pitch) {
        l.playLocalSound(p.x, p.y, p.z, s, SoundSource.PLAYERS, volume, pitch, false);
    }
}
