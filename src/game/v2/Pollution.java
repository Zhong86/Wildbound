package game.v2;

public class Pollution {
    public static final int START = 70;
    public static int level = START; 

    public static int get() { return level; }

    public static double multiplier() {
        if(level >= 90) return 2.0; 
        return 1 + 0.02 * (level / 10.0);
    }

    public static void change(int amount) {
        level = Math.max(0, Math.min(100, level+amount));
    }

    public static void set(int n) {
        level = Math.max(0, Math.min(100, n));
    }
}
