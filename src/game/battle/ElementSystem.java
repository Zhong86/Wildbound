package game.battle;

public class ElementSystem {

    public static double getMultiplier(Element attacker, Element target) {

        if (attacker == Element.FIRE && target == Element.TRASH) {
            return 4.0;
        }

        if (attacker == Element.WATER && target == Element.TOXIC) {
            return 2.0;
        }

        if (attacker == Element.NATURE && target == Element.SMOG) {
            return 2.0;
        }

        if (attacker == Element.TRASH && target == Element.WATER) {
            return 2.0;
        }

        if (attacker == Element.TOXIC && target == Element.NATURE) {
            return 2.0;
        }

        if (attacker == Element.SMOG && target == Element.FIRE) {
            return 2.0;
        }

        if (attacker == Element.FIRE && target == Element.SMOG) {
            return 0.5;
        }

        if (attacker == Element.WATER && target == Element.TRASH) {
            return 0.5;
        }

        if (attacker == Element.NATURE && target == Element.TOXIC) {
            return 0.5;
        }

        return 1.0;
    }
}
