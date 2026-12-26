package me.cescolone.vanillafixes;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.Collections;
import java.util.List;

public final class VanillaFixesCommand implements CommandExecutor, TabCompleter {

    private final VanillaFixesPlugin plugin;

    public VanillaFixesCommand(VanillaFixesPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {
        if (!sender.hasPermission("vanillafixes.admin")) {
            sender.sendMessage(ChatColor.RED + "Non hai il permesso per usare questo comando.");
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            plugin.reloadPluginConfiguration();
            sender.sendMessage(ChatColor.GREEN + "VanillaFixes ricaricato correttamente.");
            return true;
        }

        sender.sendMessage(ChatColor.YELLOW + "Uso: /vanillafixes reload");
        return true;
    }

    @Override
    public List<String> onTabComplete(
            CommandSender sender,
            Command command,
            String alias,
            String[] args
    ) {
        if (args.length == 1 && sender.hasPermission("vanillafixes.admin")) {
            return Collections.singletonList("reload");
        }

        return Collections.emptyList();
    }
}
