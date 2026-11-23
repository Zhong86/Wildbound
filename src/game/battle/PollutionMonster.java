package game.battle;


import java.util.Random;

public class PollutionMonster {

    private final String name;
    private final Element element;
    private final int level;
    private int maxHP;
    private final int attack;
    private final int speed;
    private final int expReward;

    private int currentHP;

    private final Ability[] abilities;
    private final String spritePath;

    private final Random random = new Random();

    public PollutionMonster(
        String name,
        Element element,
        int level,
        int hp,
        int attack,
        int speed,
        Ability[] abilities,
        String spritePath,
        int reward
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
        this.expReward = reward;
    }

    // pollution makes monsters tougher (proposal 3.1)
    public void scaleHP(double multiplier) {
        maxHP = (int) Math.round(maxHP * multiplier);
        currentHP = maxHP;
    }

    public Ability chooseAbility() {
        return abilities[random.nextInt(abilities.length)];
    }

    public void takeDamage(int damage) {
        currentHP = Math.max(
            0,
            currentHP - Math.max(0, damage)
        );
    }

    public boolean isDefeated() {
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

    public String getSpritePath() {
        return spritePath;
    }

    public int getExperienceReward() {
        return expReward;
    }
}
