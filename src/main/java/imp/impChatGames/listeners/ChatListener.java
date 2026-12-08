package imp.impChatGames.listeners;
import imp.impChatGames.game.GameManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public class ChatListener implements Listener {

    private final GameManager manager;

    public ChatListener(GameManager manager) {
        this.manager = manager;
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        manager.handleAnswer(event.getPlayer(), event.getMessage());
    }
}