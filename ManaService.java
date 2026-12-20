package com.ultimatearcane.magic;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Server-authoritative mana pool for the first playable milestone. */
public final class ManaService {
    public static final int MAX_MANA = 100;
    private static final Map<UUID, Integer> MANA = new ConcurrentHashMap<>();
    private static long tickCounter;

    private ManaService() {}

    public static int get(ServerPlayerEntity player) {
        return MANA.computeIfAbsent(player.getUuid(), ignored -> MAX_MANA);
    }

    public static boolean spend(ServerPlayerEntity player, int amount) {
        int current = get(player);
        if (current < amount) return false;
        MANA.put(player.getUuid(), current - amount);
        return true;
    }

    public static void restore(ServerPlayerEntity player, int amount) {
        MANA.put(player.getUuid(), Math.min(MAX_MANA, get(player) + amount));
    }

    public static void tick(MinecraftServer server) {
        tickCounter++;
        if (tickCounter % 10 != 0) return;
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            restore(player, 2);
        }
        MANA.keySet().removeIf(uuid -> server.getPlayerManager().getPlayer(uuid) == null);
    }
}
