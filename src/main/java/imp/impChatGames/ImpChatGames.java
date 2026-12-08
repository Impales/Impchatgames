package imp.impChatGames;

import imp.impChatGames.commands.ChatGameCommand;
import imp.impChatGames.config.Messages;
import imp.impChatGames.data.GameData;
import imp.impChatGames.game.GameManager;
import imp.impChatGames.listeners.ChatListener;
import org.bukkit.plugin.java.JavaPlugin;

public final class ImpChatGames extends JavaPlugin {

    ;
    private GameData data;
    private GameManager manager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        getLogger().info("ImpChatGames has been enabled!");
        Messages messages = new Messages(this);
        data = new GameData(this);
        data.load();

        manager = new GameManager(this, data, messages);

        getServer().getPluginManager().registerEvents(new ChatListener(manager), this);
        ChatGameCommand chatGame = new ChatGameCommand(manager, messages);
        getCommand("chatgame").setExecutor(chatGame);
        getCommand("chatgame").setTabCompleter(chatGame);

        manager.startAutoRounds();
    }

    @Override
    public void onDisable() {
        getLogger().info("ImpChatGames has been disabled!");
    }
}
