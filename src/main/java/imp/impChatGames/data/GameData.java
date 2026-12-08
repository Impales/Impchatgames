package imp.impChatGames.data;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class GameData {

    public record MathProblem(String problem, String answer) {}

    private final JavaPlugin plugin;
    private final List<String> words = new ArrayList<>();
    private final List<MathProblem> problems = new ArrayList<>();

    public GameData(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        plugin.saveResource("words.yml", false); // copies defaults only if the file doesn't exist yet
        plugin.saveResource("math.yml", false);
        loadWords();
        loadProblems();
    }

    private void loadWords() {
        words.clear();
        File file = new File(plugin.getDataFolder(), "words.yml");
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        for (String word : yaml.getStringList("words")) {
            if (!word.isBlank()) words.add(word.trim());
        }
        plugin.getLogger().info("Loaded " + words.size() + " words.");
    }

    private void loadProblems() {
        problems.clear();
        File file = new File(plugin.getDataFolder(), "math.yml");
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        for (Map<?, ?> entry : yaml.getMapList("problems")) {
            Object problem = entry.get("problem");
            Object answer = entry.get("answer");
            if (problem == null || answer == null) continue;
            problems.add(new MathProblem(String.valueOf(problem), String.valueOf(answer).trim()));
        }
        plugin.getLogger().info("Loaded " + problems.size() + " math problems.");
    }

    public List<String> getWords() {
        return Collections.unmodifiableList(words);
    }

    public List<MathProblem> getProblems() {
        return Collections.unmodifiableList(problems);
    }
}
