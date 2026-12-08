package imp.impChatGames.config;

import imp.impChatGames.ImpChatGames;
import org.bukkit.ChatColor;

public class Messages {

    private final ImpChatGames plugin;

    public Messages(ImpChatGames plugin) {
        this.plugin = plugin;
    }

    public String prefix() {
        return color(plugin.getConfig().getString("prefix", ""));
    }

    /**
     * Returns messages.<key> from the config with colors applied and placeholders replaced.
     * Replacements are passed as pairs: "%player%", name, "%time%", "1.23"
     */
    public String get(String key, String... replacements) {
        // Colors are applied before placeholders, so values like player names or
        // answers containing '&' are never treated as color codes.
        String text = color(plugin.getConfig().getString("messages." + key, ""));
        for (int i = 0; i + 1 < replacements.length; i += 2) {
            text = text.replace(replacements[i], replacements[i + 1]);
        }
        return text;
    }

    public String prefixed(String key, String... replacements) {
        return prefix() + get(key, replacements);
    }

    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}