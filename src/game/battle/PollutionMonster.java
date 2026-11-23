package game.battle;


import java.util.Random;

public class PollutionMonster {

    private final String name;
    private final Element element;
    private final int level;
    private final int maxHP;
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
        Ability[] abilities,
        String spritePath,
        int reward
    ) {
        this.name = name;
        this.element = element;
        this.level = level;
        this.maxHP = hp;
        this.currentHP = hp;
        this.abilities = abilities;
        this.spritePath = spritePath;
        this.expReward = reward;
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

    public String getSpritePath() {
        return spritePath;
    }

    public int getExperienceReward() {
        return expReward;
    }
}
