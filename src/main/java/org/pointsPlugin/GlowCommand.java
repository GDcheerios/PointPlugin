package org.pointsPlugin;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class GlowCommand implements CommandExecutor {
    private final PlayerListener playerListener;

    public GlowCommand(PlayerListener playerListener) {
        this.playerListener = playerListener;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        boolean glowing;
        if (args.length == 0 || args[0].equalsIgnoreCase("toggle")) {
            glowing = playerListener.toggleGlowing(player);
        } else if (args[0].equalsIgnoreCase("on")) {
            glowing = playerListener.setGlowing(player, true);
        } else if (args[0].equalsIgnoreCase("off")) {
            glowing = playerListener.setGlowing(player, false);
        } else {
            sender.sendMessage(ChatColor.RED + "Usage: /glow [on|off|toggle]");
            return true;
        }

        sender.sendMessage(ChatColor.GRAY + "Glow " + (glowing ? ChatColor.GREEN + "enabled" : ChatColor.RED + "disabled") + ChatColor.GRAY + ".");
        return true;
    }
}
