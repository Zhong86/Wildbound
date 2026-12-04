package game.v2.battle;

public class ElementSystem {

    public static double getMultiplier(String attacker, String target) {

        if (attacker.equals("fire") && target.equals("trash")) {
            return 4.0;
        }

        if (attacker.equals("water") && target.equals("toxic")) {
            return 2.0;
        }

        if (attacker.equals("nature") && target.equals("smog")) {
            return 2.0;
        }

        if (attacker.equals("trash") && target.equals("water")) {
            return 2.0;
        }

        if (attacker.equals("toxic") && target.equals("nature")) {
            return 2.0;
        }

        if (attacker.equals("smog") && target.equals("fire")) {
            return 2.0;
        }

        if (attacker.equals("fire") && target.equals("smog")) {
            return 0.5;
        }

        if (attacker.equals("water") && target.equals("trash")) {
            return 0.5;
        }

        if (attacker.equals("nature") && target.equals("toxic")) {
            return 0.5;
        }

        if(attacker.equals("pollution")) {
            return 1.5;
        }

        return 1.0;
    }
}
