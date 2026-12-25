package ua.killfx;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.*;

public class KillFx implements ClientModInitializer {
    private static final List<Active> ACTIVE = new ArrayList<>();
    private static final Set<UUID> DEAD = new HashSet<>();
    private static final Map<UUID, Long> HIT = new HashMap<>();
    private static ClientLevel lastLevel;
    private static long ticks;

    private static class Active {
        final Effect effect; final Vec3 pos; int age;
        Active(Effect effect, Vec3 pos) { this.effect = effect; this.pos = pos; }
    }

    public static void play(Effect effect, Vec3 pos) {
        if (ACTIVE.size() < 8) ACTIVE.add(new Active(effect, pos)); // лимит ради FPS
    }

    @Override
    public void onInitializeClient() {
        Config.load();
        KeyMapping key = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "NeonFX меню", InputConstants.Type.KEYSYM, 344, KeyMapping.Category.MISC)); // Right Shift

        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide() && entity instanceof Player) HIT.put(entity.getUUID(), ticks);
            return InteractionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.consumeClick()) mc.setScreen(new MenuScreen());
            tick(mc);
        });
    }

    private static void tick(Minecraft mc) {
        if (mc.level != lastLevel) {
            lastLevel = mc.level;
            ACTIVE.clear(); DEAD.clear(); HIT.clear();
        }
        if (mc.level == null || mc.player == null || mc.isPaused()) return;
        ticks++;

        for (Player p : mc.level.players()) {
            UUID id = p.getUUID();
            if (!p.isDeadOrDying()) { DEAD.remove(id); continue; }
            if (!DEAD.add(id) || !Config.enabled || p == mc.player) continue;
            Long hit = HIT.remove(id);
            if (Config.onlyMine && (hit == null || ticks - hit > 100)) continue; // удар за 5 секунд
            play(Config.effect, p.position());
        }

        Iterator<Active> it = ACTIVE.iterator();
        while (it.hasNext()) {
            Active a = it.next();
            a.effect.tick(mc.level, a.pos, a.age++);
            if (a.age >= a.effect.duration) it.remove();
        }
    }
}
