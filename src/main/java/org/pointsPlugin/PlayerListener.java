package org.pointsPlugin;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class PlayerListener implements Listener {
    private final PointPlugin plugin;
    private final PointScoreboard scoreboard;
    private final Set<UUID> glowingPlayers = new HashSet<>();

    public PlayerListener(PointPlugin plugin, PointScoreboard scoreboard) {
        this.plugin = plugin;
        this.scoreboard = scoreboard;
    }

    @EventHandler
    public void OnPlayerJoin(PlayerJoinEvent event) {
        PublishPlayerData(event.getPlayer());
    }

    @EventHandler
    public void OnPlayerMove(PlayerMoveEvent event){
        PublishPlayerData(event.getPlayer());
    }

    @EventHandler
    public void OnPlayerQuit(PlayerQuitEvent event) {
        DisconnectPlayer(event.getPlayer());
    }


    public void PublishPlayerData(Player player) {
        PlayerData playerData = getPlayerData(player);
        plugin.UpdatePlayerStats(playerData);
        scoreboard.setPoint(player, (int) playerData.points);
    }

    public void PublishAllPlayersData() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            PublishPlayerData(player);
        }
    }

    public void DisconnectPlayer(Player player) {
        plugin.RemovePlayerStats(player.getName());
        scoreboard.removePlayer(player);
        glowingPlayers.remove(player.getUniqueId());
    }

    public boolean setGlowing(Player player, boolean glowing) {
        if (glowing) {
            glowingPlayers.add(player.getUniqueId());
        } else {
            glowingPlayers.remove(player.getUniqueId());
        }
        player.setGlowing(glowing);
        return glowing;
    }

    public boolean toggleGlowing(Player player) {
        return setGlowing(player, !glowingPlayers.contains(player.getUniqueId()));
    }

    private double calculateArmorPoints(Player player) {
        double armorPoints = 0;

        // Get the armor contents: boots, leggings, chestplate, helmet
        for (ItemStack armorPiece : player.getInventory().getArmorContents()) {
            if (armorPiece != null) {
                Material type = armorPiece.getType();

                // Assign armor points based on armor type
                switch (type) {
                    case NETHERITE_HELMET:
                        armorPoints += 5;
                        break;
                    case NETHERITE_CHESTPLATE:
                        armorPoints += 10;
                        break;
                    case NETHERITE_LEGGINGS:
                        armorPoints += 8;
                        break;
                    case NETHERITE_BOOTS:
                        armorPoints += 5;
                        break;

                    case DIAMOND_HELMET:
                        armorPoints += 3;
                        break;
                    case DIAMOND_CHESTPLATE:
                        armorPoints += 8;
                        break;
                    case DIAMOND_LEGGINGS:
                        armorPoints += 6;
                        break;
                    case DIAMOND_BOOTS:
                        armorPoints += 3;
                        break;

                    case IRON_HELMET:
                        armorPoints += 2;
                        break;
                    case IRON_CHESTPLATE:
                        armorPoints += 6;
                        break;
                    case IRON_LEGGINGS:
                        armorPoints += 5;
                        break;
                    case IRON_BOOTS:
                        armorPoints += 2;
                        break;

                    case CHAINMAIL_HELMET:
                        armorPoints += 2;
                        break;
                    case CHAINMAIL_CHESTPLATE:
                        armorPoints += 5;
                        break;
                    case CHAINMAIL_LEGGINGS:
                        armorPoints += 4;
                        break;
                    case CHAINMAIL_BOOTS:
                        armorPoints += 1;
                        break;

                    case GOLDEN_HELMET:
                        armorPoints += 2;
                        break;
                    case GOLDEN_CHESTPLATE:
                        armorPoints += 5;
                        break;
                    case GOLDEN_LEGGINGS:
                        armorPoints += 3;
                        break;
                    case GOLDEN_BOOTS:
                        armorPoints += 1;
                        break;

                    case LEATHER_HELMET:
                        armorPoints += 1;
                        break;
                    case LEATHER_CHESTPLATE:
                        armorPoints += 3;
                        break;
                    case LEATHER_LEGGINGS:
                        armorPoints += 2;
                        break;
                    case LEATHER_BOOTS:
                        armorPoints += 1;
                        break;

                    default:
                        // No points for other materials or empty slots
                        break;
                }
            }
        }

        return armorPoints; // Total armor points
    }

    private PlayerData getPlayerData(Player player) {
        return new PlayerData(
                player.getHealth(),
                player.getFoodLevel(),
                calculateArmorPoints(player),
                player.getName(),
                player.getUniqueId(),
                player.isOnline(),
                player.getLocation()
        );
    }
}
