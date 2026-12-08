package imp.impChatGames.game;

import imp.impChatGames.config.Messages;
import imp.impChatGames.data.GameData;
import imp.impChatGames.data.GameData.MathProblem;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class GameManager {

    private static final long ROUND_INTERVAL_TICKS = 20L * 60 * 5; // new round every 5 minutes
    private static final long ROUND_TIMEOUT_TICKS = 20L * 30;      // unanswered rounds end after 30s

    private record Round(String answer, String announcement) {}

    private final JavaPlugin plugin;
    private final GameData data;
    private final Messages messages;
    private final Random random = new Random();
    private final Object lock = new Object();

    private String answer;      // null when no round is active
    private long startMillis;
    private int roundId;

    public GameManager(JavaPlugin plugin, GameData data, Messages messages) {
        this.plugin = plugin;
        this.data = data;
        this.messages = messages;
    }

    public void startAutoRounds() {
        Bukkit.getScheduler().runTaskTimer(plugin, () -> startRound(null),
                ROUND_INTERVAL_TICKS, ROUND_INTERVAL_TICKS);
    }

    /** Starts a round. Pass null for a random game type. Returns false if it couldn't start. */
    public boolean startRound(GameType requestedType) {
        GameType[] types = GameType.values();
        GameType type = requestedType != null ? requestedType : types[random.nextInt(types.length)];

        Round round = buildRound(type);
        if (round == null) return false;

        final int id;
        synchronized (lock) {
            if (answer != null) return false; // round already running
            answer = round.answer();
            startMillis = System.currentTimeMillis();
            id = ++roundId;
        }

        Bukkit.broadcastMessage(messages.prefix() + round.announcement());

        // End the round if nobody answers in time, so the next round isn't blocked
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            String expired;
            synchronized (lock) {
                if (answer == null || roundId != id) return;
                expired = answer;
                answer = null;
            }
            Bukkit.broadcastMessage(messages.prefixed("timeout", "%answer%", expired));
        }, ROUND_TIMEOUT_TICKS);

        return true;
    }

    /** Called from the (async) chat event. Runs the win commands if the message is the answer. */
    public void handleAnswer(Player player, String message) {
        String winningAnswer;
        long elapsed;
        synchronized (lock) {
            if (answer == null || !message.trim().equalsIgnoreCase(answer)) return;
            winningAnswer = answer;
            elapsed = System.currentTimeMillis() - startMillis;
            answer = null; // close the round so only one winner
        }
        // Chat event is async, so run commands and broadcast on the main thread
        Bukkit.getScheduler().runTask(plugin, () -> {
            Bukkit.broadcastMessage(messages.prefixed("win",
                    "%player%", player.getName(),
                    "%answer%", winningAnswer,
                    "%time%", String.format("%.2f", elapsed / 1000.0)));
            runWinCommands(player);
        });
    }

    private void runWinCommands(Player player) {
        for (String raw : plugin.getConfig().getStringList("win-commands")) {
            String command = raw.replace("%player%", player.getName()).trim();
            if (command.startsWith("/")) command = command.substring(1);
            if (command.isEmpty()) continue;
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
        }
    }

    private Round buildRound(GameType type) {
        List<String> words = data.getWords();
        List<MathProblem> problems = data.getProblems();

        return switch (type) {
            case TYPING -> {
                if (words.isEmpty()) yield null;
                String word = words.get(random.nextInt(words.size()));
                yield new Round(word, messages.get("typing", "%answer%", word));
            }
            case SCRAMBLE -> {
                if (words.isEmpty()) yield null;
                String word = words.get(random.nextInt(words.size()));
                yield new Round(word, messages.get("scramble", "%scrambled%", scramble(word)));
            }
            case MATH -> {
                if (problems.isEmpty()) yield null;
                MathProblem p = problems.get(random.nextInt(problems.size()));
                yield new Round(p.answer(), messages.get("math", "%problem%", p.problem()));
            }
        };
    }

    private String scramble(String word) {
        if (word.length() < 2) return word;
        List<Character> chars = new ArrayList<>();
        for (char c : word.toCharArray()) chars.add(c);
        String result = word;
        for (int i = 0; i < 10 && result.equalsIgnoreCase(word); i++) {
            Collections.shuffle(chars, random);
            StringBuilder sb = new StringBuilder();
            for (char c : chars) sb.append(c);
            result = sb.toString();
        }
        return result;
    }
}