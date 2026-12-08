package imp.impChatGames.commands;

import imp.impChatGames.config.Messages;
import imp.impChatGames.game.GameManager;
import imp.impChatGames.game.GameType;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class ChatGameCommand implements TabExecutor {

    private final GameManager manager;
    private final Messages messages;

    public ChatGameCommand(GameManager manager, Messages messages) {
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
        String input = args.length > 1 ? String.join(" ", Arrays.copyOfRange(args, 1, args.length)).trim() : null;
        try {
            if (!manager.startRound(type, input)) {
                sender.sendMessage(messages.prefix()
                        + "Couldn't start a round. A round is already active or no game data is available.");
            }
        } catch (IllegalArgumentException exception) {
            sender.sendMessage(messages.prefix() + exception.getMessage());
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> matches = new ArrayList<>();
        if (args.length == 1) {
            for (GameType type : GameType.values()) {
                String name = type.name().toLowerCase(Locale.ROOT);
                if (name.startsWith(args[0].toLowerCase(Locale.ROOT))) matches.add(name);
            }
        }
        return matches;
    }
}