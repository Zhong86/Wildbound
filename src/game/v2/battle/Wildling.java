package game.v2.battle;

public class Wildling {

    private final int MAX_ABILITIES = 4;

    private final String name;
    private final String element;

    private int level;
    private int maxHP;
    private final int attack;
    private final int speed;
    private int currentHP;
    private int xp;

    private final Ability[] abilities = new Ability[MAX_ABILITIES];
    private final String spritePath;

    private int nextAbilitySlot = 0;

    public Wildling(String name, String element, int level, int maxHP, int attack, int speed, String spritePath,
            Ability[] abilities) {
        this.name = name;
        this.element = element;
        this.level = level;
        this.maxHP = maxHP;
        this.currentHP = maxHP;
        this.attack = attack;
        this.speed = speed;
        this.spritePath = spritePath;

        for (int i = 0; i < MAX_ABILITIES; i++) {
            if (abilities != null && i < abilities.length) {
                this.abilities[i] = abilities[i];
            }
        }
    }

    public void takeDamage(int damage) {
        currentHP = Math.max(
                0,
                currentHP - Math.max(0, damage));
    }

    public void heal(int amount) {
        currentHP = Math.min(
                maxHP,
                currentHP + Math.max(0, amount));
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
                    currentHP + 10);

            gained++;

            // Check whether this level unlocks a new ability
            learnAbility(getNewAbility(level));
        }

        return gained;
    }

    // load
    public void restore(int level, int maxHP, int currentHP, int xp) {
        for (int i = this.level+1; i < level; i++) {
            learnAbility(getNewAbility(i));
        }

        this.level = level; 
        this.maxHP = maxHP; 
        this.currentHP = Math.max(0, Math.min(maxHP, currentHP));
        this.xp = xp;
    }

    private void learnAbility(Ability newAbility) {
        if(newAbility == null) return; 

        abilities[nextAbilitySlot] = newAbility;
        nextAbilitySlot = (nextAbilitySlot + 1) % MAX_ABILITIES;
    }

    public boolean isFainted() {
        return currentHP <= 0;
    }

    // LEVELUP SKILLS
    private Ability getNewAbility(int newLevel) {
        if (name.equals("Embercub")) {

            if (newLevel == 7) {
                return new Ability(
                    "Flame Tornado",
                    "fire",
                    45, false
                );
            }

            if (newLevel == 10) {
                return new Ability(
                    "Inferno Strike",
                    "fire",
                    60, false
                );
            }
        }

        if (name.equals("Aquaffin")) {

            if (newLevel == 7) {
                return new Ability(
                    "Tidal Wave",
                    "water",
                    45, false
                );
            }

            if (newLevel == 10) {
                return new Ability(
                    "Ocean Burst",
                    "water",
                    60, false
                );
            }
        }
        if (name.equals("Natureling")) {

            if (newLevel == 7) {
                return new Ability(
                    "Thorn Storm",
                    "nature",
                    45, false
                );
            }

            if (newLevel == 10) {
                return new Ability(
                    "Forest Wrath",
                    "nature",
                    60, false
                );
            }
        }
        return null;
    }

    // GETTER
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

    public int getCurrentHP() {
        return currentHP;
    }

    public int getXp() {
        return xp;
    }

    public Ability[] getAbilities() {
        return abilities;
    }

    public String getSpritePath() {
        return spritePath;
    }
}
