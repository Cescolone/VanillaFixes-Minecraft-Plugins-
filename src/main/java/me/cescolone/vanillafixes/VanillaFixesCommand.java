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

        if (args.length >= 2 && args[0].equalsIgnoreCase("grizzly-test")) {
            if (!sender.hasPermission("vanillafixes.testing")) {
                sender.sendMessage(ChatColor.RED + "Il comando di test Grizzly è riservato agli amministratori.");
                return true;
            }
            if (!(sender instanceof org.bukkit.entity.Player player)) {
                sender.sendMessage(ChatColor.RED + "Questo comando richiede un giocatore.");
                return true;
            }

            GrizzlyBearListener grizzlies = plugin.getGrizzlyBearListener();
            if (grizzlies == null || !grizzlies.isEnabled()) {
                sender.sendMessage(ChatColor.RED + "Grizzly Bears è disattivato in config.yml.");
                return true;
            }
            if (!args[1].equalsIgnoreCase("spawn")) {
                sender.sendMessage(ChatColor.YELLOW + "Uso: /vanillafixes grizzly-test spawn [family|adult|cub]");
                return true;
            }

            String variant = args.length >= 3 ? args[2].toLowerCase(java.util.Locale.ROOT) : "family";
            boolean adult = variant.equals("adult") || variant.equals("family");
            boolean cub = variant.equals("cub") || variant.equals("family");
            if (!adult && !cub) {
                sender.sendMessage(ChatColor.YELLOW + "Variante non valida. Usa family, adult oppure cub.");
                return true;
            }

            int spawned = grizzlies.spawnForTesting(player, adult, cub);
            if (spawned == 0) {
                sender.sendMessage(ChatColor.RED + "Non ho trovato una posizione sicura per il test.");
            } else {
                sender.sendMessage(ChatColor.GREEN + "Spawn di test completato: " + spawned + " grizzly.");
            }
            return true;
        }

        if (args.length >= 2 && args[0].equalsIgnoreCase("dolphin-destination")) {
            DolphinNavigatorListener navigator = plugin.getDolphinNavigatorListener();
            if (navigator == null) {
                sender.sendMessage(ChatColor.RED + "Dolphin Navigator non è disponibile.");
                return true;
            }

            if (args[1].equalsIgnoreCase("list")) {
                List<String> destinations = navigator.listDestinations();
                sender.sendMessage(ChatColor.AQUA + "Destinazioni Dolphin: "
                        + (destinations.isEmpty() ? "nessuna" : String.join(", ", destinations)));
                return true;
            }

            if (args[1].equalsIgnoreCase("set")) {
                if (!(sender instanceof org.bukkit.entity.Player player)) {
                    sender.sendMessage(ChatColor.RED + "Questo comando richiede un giocatore.");
                    return true;
                }
                if (args.length < 3) {
                    sender.sendMessage(ChatColor.YELLOW + "Uso: /vanillafixes dolphin-destination set <nome>");
                    return true;
                }
                if (navigator.setDestination(player, args[2])) {
                    sender.sendMessage(ChatColor.GREEN + "Zona Dolphin registrata: " + args[2]);
                } else {
                    sender.sendMessage(ChatColor.RED + "Nome destinazione non valido.");
                }
                return true;
            }

            if (args[1].equalsIgnoreCase("remove")) {
                if (args.length < 3) {
                    sender.sendMessage(ChatColor.YELLOW + "Uso: /vanillafixes dolphin-destination remove <nome>");
                    return true;
                }
                if (navigator.removeDestination(args[2])) {
                    sender.sendMessage(ChatColor.GREEN + "Zona Dolphin rimossa: " + args[2]);
                } else {
                    sender.sendMessage(ChatColor.RED + "Destinazione non trovata.");
                }
                return true;
            }
        }

        if (args.length >= 2 && args[0].equalsIgnoreCase("phantom-roost")) {
            PhantomRoostListener roosts = plugin.getPhantomRoostListener();
            if (roosts == null) {
                sender.sendMessage(ChatColor.RED + "Phantom Roosts non è disponibile.");
                return true;
            }

            if (args[1].equalsIgnoreCase("list")) {
                List<String> names = roosts.listRoosts();
                sender.sendMessage(ChatColor.AQUA + "Phantom roosts: "
                        + (names.isEmpty() ? "nessuno" : String.join(", ", names)));
                return true;
            }

            if (args[1].equalsIgnoreCase("set")) {
                if (!(sender instanceof org.bukkit.entity.Player player)) {
                    sender.sendMessage(ChatColor.RED + "Questo comando richiede un giocatore.");
                    return true;
                }
                if (args.length < 3 || !roosts.setRoost(player, args[2])) {
                    sender.sendMessage(ChatColor.RED + "Posiziona il cursore su una struttura con spazio libero sopra e usa /vanillafixes phantom-roost set <nome>.");
                } else {
                    sender.sendMessage(ChatColor.GREEN + "Phantom roost creato: " + args[2]);
                }
                return true;
            }

            if (args[1].equalsIgnoreCase("remove")) {
                if (args.length < 3 || !roosts.removeRoost(args[2])) {
                    sender.sendMessage(ChatColor.RED + "Phantom roost non trovato.");
                } else {
                    sender.sendMessage(ChatColor.GREEN + "Phantom roost neutralizzato: " + args[2]);
                }
                return true;
            }
        }

        if (args.length >= 2 && args[0].equalsIgnoreCase("wagon-prototype")) {
            if (!(sender instanceof org.bukkit.entity.Player player)) {
                sender.sendMessage(ChatColor.RED + "Questo comando richiede un giocatore.");
                return true;
            }

            if (args[1].equalsIgnoreCase("spawn")) {
                if (!plugin.getRealWagonPrototypeManager().isEnabled()) {
                    sender.sendMessage(ChatColor.RED + "Il prototipo Real Wagon è disattivato in config.yml.");
                    return true;
                }

                if (plugin.getRealWagonPrototypeManager().spawnPrototype(player) == null) {
                    sender.sendMessage(ChatColor.RED + "Non è stato possibile creare il prototipo.");
                } else {
                    sender.sendMessage(ChatColor.GREEN + "Prototipo Real Wagon creato.");
                }
                return true;
            }

            if (args[1].equalsIgnoreCase("remove")) {
                int removed = plugin.getRealWagonPrototypeManager().removeAllPrototypes();
                sender.sendMessage(ChatColor.GREEN + "Prototipi Real Wagon rimossi: " + removed);
                return true;
            }
        }

        sender.sendMessage(ChatColor.YELLOW + "Uso: /vanillafixes reload, grizzly-test spawn [family|adult|cub], dolphin-destination set|list|remove, phantom-roost set|list|remove oppure wagon-prototype spawn|remove");
        return true;
    }

    @Override
    public List<String> onTabComplete(
            CommandSender sender,
            Command command,
            String alias,
            String[] args
    ) {
        if (!sender.hasPermission("vanillafixes.admin")) {
            return Collections.emptyList();
        }

        if (args.length == 1) {
            return List.of("reload", "grizzly-test", "dolphin-destination", "phantom-roost", "wagon-prototype");
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("grizzly-test")) {
            return List.of("spawn");
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("grizzly-test")
                && args[1].equalsIgnoreCase("spawn")) {
            return List.of("family", "adult", "cub");
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("dolphin-destination")) {
            return List.of("set", "list", "remove");
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("phantom-roost")) {
            return List.of("set", "list", "remove");
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("wagon-prototype")) {
            return List.of("spawn", "remove");
        }

        return Collections.emptyList();
    }
}
