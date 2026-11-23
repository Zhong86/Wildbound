package game.battle;

public class Ability {

    private final String name;
    private final Element element;
    private final int power;
    private final boolean pollutionAttack;

    public Ability(String name, Element element, int power) {
        this(name, element, power, false);
    }

    public Ability(String name, Element element, int power, boolean pollutionAttack) {
        this.name = name;
        this.element = element;
        this.power = power;
        this.pollutionAttack = pollutionAttack;
    }

    public String getName() {
        return name;
    }

    public Element getElement() {
        return element;
    }

    public int getPower() {
        return power;
    }

    public boolean isPollutionAttack() {
        return pollutionAttack;
    }
}
