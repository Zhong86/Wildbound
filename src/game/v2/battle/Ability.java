package game.v2.battle;

public class Ability {
    
    private final String name; 
    private final String element; // FIRE, WATER, NATURE, TRASH, TOXIC, SMOG
    private final int power; 
    private final boolean pollutionAttack;

    public Ability(String name, String element, int power, boolean pollutionAtk) {
        this.name = name;
        this.element = element.toLowerCase();
        this.power = power;
        this.pollutionAttack = pollutionAtk;
    }

    public String getName() {
        return name;
    }

    public String getElement() {
        return element;
    }

    public int getPower() {
        return power;
    }

    public boolean isPollutionAttack() {
        return pollutionAttack;
    }
}
