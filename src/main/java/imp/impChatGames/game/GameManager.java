package imp.impChatGames.game;

import imp.impChatGames.config.Messages;
import imp.impChatGames.data.GameData;
import imp.impChatGames.listeners.created.WinChatGameEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class GameManager {

    private static final long ROUND_INTERVAL_TICKS = 20L * 60 * 5; // new round every 5 minutes
    private static final long ROUND_TIMEOUT_TICKS = 20L * 30;      // unanswered rounds end after 30s

    private record Round(GameType type, String answer, String announcement) {

        private boolean matches(String message) {
            String guess = message.trim();
            if (type != GameType.MATH) {
                return guess.equalsIgnoreCase(answer);
            }

            try {
                return new BigDecimal(guess).compareTo(new BigDecimal(answer)) == 0;
            } catch (NumberFormatException exception) {
                return false;
            }
        }
    }

    private record MathBounds(int lower, int upper) {

        private static MathBounds load(JavaPlugin plugin) {
            Object lower = plugin.getConfig().get("math.lower-bound", 1);
            Object upper = plugin.getConfig().get("math.upper-bound", 12);
            if (lower instanceof Integer lowerBound && upper instanceof Integer upperBound
                    && lowerBound <= upperBound) {
                return new MathBounds(lowerBound, upperBound);
            }

            plugin.getLogger().warning("Generated math rounds are disabled. Set integer math.lower-bound and "
                    + "math.upper-bound values with the lower bound at or below the upper bound.");
            return null;
        }
    }

    private final JavaPlugin plugin;
    private final GameData data;
    private final Messages messages;
    private final MathBounds mathBounds;
    private final Random random = new Random();
    private final Object lock = new Object();

    private Round activeRound;
    private long startMillis;
    private int roundId;

    public GameManager(JavaPlugin plugin, GameData data, Messages messages) {
        this.plugin = plugin;
        this.data = data;
        this.messages = messages;
        this.mathBounds = MathBounds.load(plugin);
    }

    public void startAutoRounds() {
        Bukkit.getScheduler().runTaskTimer(plugin, () -> startRound(null),
                ROUND_INTERVAL_TICKS, ROUND_INTERVAL_TICKS);
    }

    public boolean startRound(GameType type) {
        return startRound(type, null);
    }

    /** Starts a round, choosing a game type at random when none is supplied. */
    public boolean startRound(GameType type, String input) {
        List<String> words = data.getWords();
        if (type == null) {
            List<GameType> availableTypes = new ArrayList<>();
            if (!words.isEmpty()) {
                availableTypes.add(GameType.TYPING);
                availableTypes.add(GameType.SCRAMBLE);
            }
            if (mathBounds != null) {
                availableTypes.add(GameType.MATH);
            }
            if (availableTypes.isEmpty()) return false;

            type = availableTypes.get(random.nextInt(availableTypes.size()));
        }

        Round round = buildRound(type, input, words);
        if (round == null) return false;

        final int id;
        synchronized (lock) {
            if (activeRound != null) return false;
            activeRound = round;
            startMillis = System.currentTimeMillis();
            id = ++roundId;
        }

        Bukkit.broadcastMessage(messages.prefix() + round.announcement());

        // End the round if nobody answers in time, so the next round isn't blocked
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            String expired;
            synchronized (lock) {
                if (activeRound == null || roundId != id) return;
                expired = activeRound.answer();
                activeRound = null;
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
            if (activeRound == null || !activeRound.matches(message)) return;
            winningAnswer = activeRound.answer();
            elapsed = System.currentTimeMillis() - startMillis;
            activeRound = null; // close the round so only one winner
        }
        // Chat event is async, so run commands and broadcast on the main thread
        Bukkit.getScheduler().runTask(plugin, () -> {
            Bukkit.broadcastMessage(messages.prefixed("win",
                    "%player%", player.getName(),
                    "%answer%", winningAnswer,
                    "%time%", String.format("%.2f", elapsed / 1000.0)));
            runWinCommands(player);

            Bukkit.getPluginManager().callEvent(new WinChatGameEvent(player));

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

    private Round buildRound(GameType type, String input, List<String> words) {
        if (type == GameType.MATH) {
            if (input == null && mathBounds == null) {
                throw new IllegalArgumentException("Check math.lower-bound and math.upper-bound in config.yml.");
            }

            MathProblem problem = input == null
                    ? MathProblem.generate(random, mathBounds.lower(), mathBounds.upper())
                    : MathProblem.custom(input);
            return new Round(type, problem.answer(), messages.get("math", "%problem%", problem.question()));
        }

        String word = input;
        if (word == null) {
            if (words.isEmpty()) return null;
            word = words.get(random.nextInt(words.size()));
        }

        String announcement = type == GameType.SCRAMBLE
                ? messages.get("scramble", "%scrambled%", scramble(word))
                : messages.get("typing", "%answer%", word);
        return new Round(type, word, announcement);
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
