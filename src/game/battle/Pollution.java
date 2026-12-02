package game.battle;

public class Pollution {
    public static final int START = 70;
    private static int level = START;

    private Pollution() {
    }

    public static int get() {
        return level;
    }

    // proposal 2.2.4: 2x at 90%+, otherwise 1 + 0.02 per 10%
    public static double multiplier() {
        if (level >= 90)
            return 2.0;
        return 1 + 0.02 * (level / 10.0);
    }

    // used by new game and loading a save
    public static void set(int value) {
        level = Math.max(0, Math.min(100, value));
    }

    public static void change(int amount) {
        level = Math.max(
                0,
                Math.min(100, level + amount));
    }
}
