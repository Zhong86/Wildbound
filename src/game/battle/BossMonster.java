package game.battle;

public class BossMonster extends PollutionMonster {

    public BossMonster(Ability[] abilities, String spritePath) {
        super(
            "The Abyssal",
            Element.TOXIC,
            50,
            1000,
            12,
            10,
            abilities,
            spritePath,
            500
        );
    }

    // Phase 2 starts at 50% HP.
    public boolean isPhaseTwo() {
        return getCurrentHP() <= getMaxHP() / 2;
    }

    // Boss damage multiplier.
    public double getAttackMultiplier() {
        if (isPhaseTwo()) {
            return 2.0;
        }

        return 1.5;
    }
}
