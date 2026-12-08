package imp.impChatGames.commands;
import imp.impChatGames.config.Messages;
import imp.impChatGames.game.GameManager;
import imp.impChatGames.game.GameType;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;

import java.util.ArrayList;
import java.util.List;

public class StartGameCommand implements TabExecutor {

    private final GameManager manager;
    private final Messages messages;

    public StartGameCommand(GameManager manager, Messages messages) {
        this.manager = manager;
        this.messages = messages;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        GameType type = null;
        if (args.length >= 1) {
            type = GameType.fromName(args[0]);
            if (type == null) {
                sender.sendMessage(messages.prefix() + "Unknown game type. Use: typing, scramble, or math.");
                return true;
            }
        }
        if (!manager.startRound(type)) {
            sender.sendMessage(messages.prefix()
                    + "Couldn't start a round (one is already running, or the list is empty).");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> matches = new ArrayList<>();
        if (args.length == 1) {
            for (GameType type : GameType.values()) {
                String name = type.name().toLowerCase();
                if (name.startsWith(args[0].toLowerCase())) matches.add(name);
            }
        }
        return matches;
    }
}