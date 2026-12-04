package game.v2.battle;

public class BossMonster extends PollutionMonster {

    public BossMonster(Ability[] abilities, String spritePath) {
        super(
            "The Abyssal", 
            "pollution", 
            50,
            1000, 
            12, 
            10, 
            500,
            abilities, 
            spritePath
        );
    }

    public boolean isPhaseTwo() {
        return getCurrentHP() <= getMaxHP() / 2;
    }

    public double getAtkMult() {
        if(isPhaseTwo()) return 2.0; 
        return 1.5;
    }
}
