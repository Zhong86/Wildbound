package game.battle;

import java.util.Random;

public class PollutionMonster {

    private final String name;
    private final String element;
    private final int level;
    private int maxHP;
    private final int attack;
    private final int speed;
    private final int expReward;

    private int currentHP;
    private final Ability[] abilities;
    private final String spritePath;

    private final Random random = new Random();

    public PollutionMonster(String name, String element, int level, int maxHP, int attack, int speed, int expReward,
            Ability[] abilities, String spritePath) {
        this.name = name;
        this.element = element;
        this.level = level;
        this.maxHP = maxHP;
        this.currentHP = maxHP;
        this.attack = attack;
        this.speed = speed;
        this.expReward = expReward;
        this.abilities = abilities;
        this.spritePath = spritePath;
    }

    public void scaleHP(double mult) {
        maxHP = (int) Math.round(maxHP * mult);
        currentHP = maxHP;
    }

    public Ability chooseAbility() {
        return abilities[random.nextInt(abilities.length)];
    }

    public void takeDamage(int dmg) {
        currentHP = Math.max(0, currentHP - dmg);
    }

    public String getName() {
        return name;
    }

    public String getElement() {
        return element;
    }

    public int getLevel() {
        return level;
    }

    public int getMaxHP() {
        return maxHP;
    }

    public int getAttack() {
        return attack;
    }

    public int getSpeed() {
        return speed;
    }

    public int getExpReward() {
        return expReward;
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

    public boolean isDefeated() { return currentHP <= 0; }
}
