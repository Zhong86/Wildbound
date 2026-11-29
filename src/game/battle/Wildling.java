package game.battle;


public class Wildling {

    private static final int MAX_ABILITIES = 4;

    private final String name;
    private final Element element;

    private int level;
    private int maxHP;
    private final int attack;
    private final int speed;
    private int currentHP;
    private int xp;

    private final Ability[] abilities = new Ability[MAX_ABILITIES];
    private final String spritePath;

    // Determines which ability slot gets replaced next
    private int nextAbilitySlot = 0;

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
        this.spritePath = spritePath;

        // Copy the first four starting abilities
        for (int i = 0; i < MAX_ABILITIES; i++) {
            if (abilities != null && i < abilities.length) {
                this.abilities[i] = abilities[i];
            }
        }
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

            // Check whether this level unlocks a new ability
            learnAbility(LevelUpSystem.getNewAbility(this));
        }

        return gained;
    }

    // puts back the progress from a save file
    public void restore(int level, int maxHP, int currentHP, int xp) {
        // re-learn the abilities unlocked between the starting level and the saved one
        for (int l = this.level + 1; l <= level; l++) {
            learnAbility(LevelUpSystem.getNewAbility(name, l));
        }

        this.level = level;
        this.maxHP = maxHP;
        this.currentHP = Math.max(0, Math.min(maxHP, currentHP));
        this.xp = xp;
    }

    // Replaces the oldest ability slot, returns the ability that was replaced (or null)
    public Ability learnAbility(Ability newAbility) {

        if (newAbility == null) {
            return null;
        }

        Ability replacedAbility = abilities[nextAbilitySlot];

        abilities[nextAbilitySlot] = newAbility;

        // Move to the next ability slot, back to the first after the fourth
        nextAbilitySlot = (nextAbilitySlot + 1) % MAX_ABILITIES;

        return replacedAbility;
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
