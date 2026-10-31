package com.hakimo.encore.player;

import com.hakimo.encore.ENCORE;
import com.hakimo.encore.run.RunDimension;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.Set;

public class PlayerBackupManager {

    public static void registerEvents() {
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            ENCORE.LOGGER.info("AFTER_RESPAWN : joueur={}, sauvegarde présente={}",
                    newPlayer.getName().getString(), newPlayer.hasAttached(ModAttachments.PORTAL_BACKUP));
            if (newPlayer.hasAttached(ModAttachments.PORTAL_BACKUP)) {
                restore(newPlayer);
                ENCORE.LOGGER.info("{} a été ramené automatiquement après sa mort en run.", newPlayer.getName().getString());
            }
        });
    }

    public static boolean enterRun(ServerPlayer player, Block exitPortal) {
        MinecraftServer server = player.getServer();
        ServerLevel runLevel = server.getLevel(RunDimension.KEY);
        if (runLevel == null) {
            ENCORE.LOGGER.error("Dimension de run {} introuvable : entrée annulée.", RunDimension.KEY.location());
            return false;
        }

        saveAndClear(player);
        RunDimension.prepareArrival(runLevel, exitPortal);
        teleport(player, runLevel, RunDimension.ARRIVAL_X, RunDimension.ARRIVAL_Y, RunDimension.ARRIVAL_Z,
                RunDimension.ARRIVAL_YAW, 0.0f);
        return true;
    }

    public static void restore(ServerPlayer player) {
        if (!player.hasAttached(ModAttachments.PORTAL_BACKUP)) {
            return;
        }

        PlayerBackup backup = player.getAttached(ModAttachments.PORTAL_BACKUP);
        Inventory inventory = player.getInventory();

        for (int i = 0; i < backup.mainItems().size(); i++) {
            inventory.items.set(i, backup.mainItems().get(i));
        }
        for (int i = 0; i < backup.armorItems().size(); i++) {
            inventory.armor.set(i, backup.armorItems().get(i));
        }
        for (int i = 0; i < backup.offhandItems().size(); i++) {
            inventory.offhand.set(i, backup.offhandItems().get(i));
        }

        player.experienceLevel = backup.experienceLevel();
        player.experienceProgress = backup.experienceProgress();
        player.totalExperience = backup.totalExperience();

        player.removeAttached(ModAttachments.PORTAL_BACKUP);

        MinecraftServer server = player.getServer();
        ServerLevel origin = server.getLevel(backup.dimension());
        if (origin == null) {
            ENCORE.LOGGER.warn("Dimension d'origine {} introuvable, retour dans l'Overworld.", backup.dimension().location());
            origin = server.overworld();
        }
        teleport(player, origin, backup.x(), backup.y(), backup.z(), backup.yaw(), backup.pitch());
    }

    private static void saveAndClear(ServerPlayer player) {
        Inventory inventory = player.getInventory();

        PlayerBackup backup = new PlayerBackup(
                List.copyOf(inventory.items),
                List.copyOf(inventory.armor),
                List.copyOf(inventory.offhand),
                player.experienceLevel,
                player.experienceProgress,
                player.totalExperience,
                player.level().dimension(),
                player.getX(), player.getY(), player.getZ(),
                player.getYRot(), player.getXRot()
        );

        player.setAttached(ModAttachments.PORTAL_BACKUP, backup);

        inventory.clearContent();
        player.experienceLevel = 0;
        player.experienceProgress = 0.0f;
        player.totalExperience = 0;
    }

    private static void teleport(ServerPlayer player, ServerLevel level, double x, double y, double z, float yaw, float pitch) {
        player.teleportTo(level, x, y, z, Set.of(), yaw, pitch);
    }

}