package game.battle;

public class LevelUpSystem {

    public static Ability getNewAbility(Wildling wildling) {
        return getNewAbility(wildling.getName(), wildling.getLevel());
    }

    // also used when loading a save, to re-learn abilities from earlier levels
    public static Ability getNewAbility(String name, int level) {

        // =========================
        // EMBERCUB
        // =========================

        if (name.equals("Embercub")) {

            if (level == 7) {
                return new Ability(
                    "Flame Tornado",
                    Element.FIRE,
                    45
                );
            }

            if (level == 10) {
                return new Ability(
                    "Inferno Strike",
                    Element.FIRE,
                    60
                );
            }
        }

        // =========================
        // AQUAFFIN
        // =========================

        if (name.equals("Aquaffin")) {

            if (level == 7) {
                return new Ability(
                    "Tidal Wave",
                    Element.WATER,
                    45
                );
            }

            if (level == 10) {
                return new Ability(
                    "Ocean Burst",
                    Element.WATER,
                    60
                );
            }
        }

        // =========================
        // NATURELING
        // =========================

        if (name.equals("Natureling")) {

            if (level == 7) {
                return new Ability(
                    "Thorn Storm",
                    Element.NATURE,
                    45
                );
            }

            if (level == 10) {
                return new Ability(
                    "Forest Wrath",
                    Element.NATURE,
                    60
                );
            }
        }

        return null;
    }
}

