package imp.impChatGames.data;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameData {

    private final JavaPlugin plugin;
    private final List<String> words = new ArrayList<>();

    public GameData(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        plugin.saveResource("words.yml", false); // copies defaults only if the file doesn't exist yet
        loadWords();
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

    public List<String> getWords() {
        return Collections.unmodifiableList(words);
    }
}
