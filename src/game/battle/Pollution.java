package game.battle;

public class Pollution {
    private static int level = 70;

    private Pollution() {
    }

    public static int get() {
        return level;
    }

    public static void change(int amount) {
        level = Math.max(
                0,
                Math.min(100, level + amount));
    }
}
