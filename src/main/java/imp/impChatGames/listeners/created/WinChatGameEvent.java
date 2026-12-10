package imp.impChatGames.listeners.created;

import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerEvent;
import org.jetbrains.annotations.NotNull;

@Getter
public class WinChatGameEvent extends PlayerEvent {

    private static final HandlerList HANDLER_LIST = new HandlerList();


    public WinChatGameEvent(@NotNull Player player) {
        super(player);

    }

    @NotNull
    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }


}
