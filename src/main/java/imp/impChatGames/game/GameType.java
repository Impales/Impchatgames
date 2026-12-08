package imp.impChatGames.game;

public enum GameType {
    TYPING,
    SCRAMBLE,
    MATH;

    /** Returns the matching type, or null if the name isn't a game type. */
    public static GameType fromName(String name) {
        for (GameType type : values()) {
            if (type.name().equalsIgnoreCase(name)) return type;
        }
        return null;
    }
}