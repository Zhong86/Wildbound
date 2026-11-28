package game.battle;


public class Wildling {

    private final String name;
    private final Element element;

    private int level;
    private int maxHP;
    private final int attack;
    private final int speed;
    private int currentHP;
    private int xp;

    private final Ability[] abilities;
    private final String spritePath;

    public Wildling(
        String name,
        Element element,
        int level,
        int hp,
        int attack,
        int speed,
        Ability[] abilities,
        String spritePath
    ) {
        this.name = name;
        this.element = element;
        this.level = level;
        this.maxHP = hp;
        this.currentHP = hp;
        this.attack = attack;
        this.speed = speed;
        this.abilities = abilities;
        this.spritePath = spritePath;
    }

    public void takeDamage(int damage) {
        currentHP = Math.max(
            0,
            currentHP - Math.max(0, damage)
        );
    }

    public void heal(int amount) {
        currentHP = Math.min(
            maxHP,
            currentHP + Math.max(0, amount)
        );
    }

    public int getXPToNextLevel() {
        return level * 50;
    }

    public int getExperience() {
        return xp;
    }

    public int gainExperience(int amount) {
        xp += Math.max(0, amount);

        int gained = 0;

        while (xp >= getXPToNextLevel()) {
            xp -= getXPToNextLevel();

            level++;
            maxHP += 10;

            currentHP = Math.min(
                maxHP,
                currentHP + 10
            );

            gained++;
        }

        return gained;
    }

    // puts back the progress from a save file
    public void restore(int level, int maxHP, int currentHP, int xp) {
        this.level = level;
        this.maxHP = maxHP;
        this.currentHP = Math.max(0, Math.min(maxHP, currentHP));
        this.xp = xp;
    }

    public boolean isFainted() {
        return currentHP <= 0;
    }

    public String getName() {
        return name;
    }

    public Element getElement() {
        return element;
    }

    public int getLevel() {
        return level;
    }

    public int getMaxHP() {
        return maxHP;
    }

    public int getCurrentHP() {
        return currentHP;
    }

    public int getAttack() {
        return attack;
    }

    public int getSpeed() {
        return speed;
    }

    public Ability[] getAbilities() {
        return abilities;
    }

    public String getSpritePath() {
        return spritePath;
    }
}
