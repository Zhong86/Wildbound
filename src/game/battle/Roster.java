package game.battle;

import java.util.Random;

import game.overworld.World;

public class Roster {
    private static final Random RANDOM = new Random();

    public static Wildling[] starterParty() {
        Ability[] fire = {
            new Ability("Flame Claw", "fire", 25, false),
            new Ability("Fireball", "fire", 30, false),
            new Ability("Blazing Dash", "fire", 20, false),
            new Ability("Inferno Burst", "fire", 40, false)
        };

        Ability[] water = {
            new Ability("Water Splash", "water", 20, false),
            new Ability("Aqua Shot", "water", 30, false),
            new Ability("Wave Crash", "water", 35, false),
            new Ability("Hydro Blast", "water", 40, false)
        };

        Ability[] nature = {
            new Ability("Leaf Strike", "nature", 25, false),
            new Ability("Vine Whip", "nature", 30, false),
            new Ability("Nature Pulse", "nature", 35, false),
            new Ability("Forest Burst", "nature", 40, false)
        };

        return new Wildling[] {
            new Wildling("Embercub", "fire", 5, 120, 12, 11, "/assets/battle/embercub_back.png", fire),
            new Wildling("Aquaffin", "water", 5, 120, 10, 10, "/assets/battle/aquaffin_back.png", water),
            new Wildling("Natureling", "nature", 5, 120, 9, 13, "/assets/battle/nature_back.png", nature)
        };
    }

    public static PollutionMonster trash() {
        Ability[] trash = {
            new Ability("Trash Throw", "trash", 20, true),
            new Ability("Garbage Slam", "trash", 25, false),
            new Ability("Waste Explosion", "toxic", 30, true),
            new Ability("Plastic Barrage", "trash", 22, true)
        };
        return new PollutionMonster("Trash", "trash", 5, 50, 9, 6, 120, trash, "/assets/battle/trash_front.png");
    }

    public static PollutionMonster toxic() {
        Ability[] toxic = {
            new Ability("Poison Blast", "toxic", 25, true),
            new Ability("Acid Spray", "toxic", 30, true),
            new Ability("Venom Strike", "toxic", 35, true),
            new Ability("Toxic Explosion", "toxic", 40, true)
        };
        return new PollutionMonster("Toxic Slime", "toxic", 5, 50, 10, 10, 120, toxic, "/assets/battle/toxic_front.png");
    }

    public static PollutionMonster smog() {
        Ability[] smog = {
            new Ability("Smoke Cloud", "smog", 20, true),
            new Ability("Dark Haze", "smog", 25, true),
            new Ability("Pollution Wave", "smog", 30, true),
            new Ability("Smog Burst", "smog", 40, true)
        };
        return new PollutionMonster("Smog Beast", "smog", 5, 50, 11, 14, 120, smog, "/assets/battle/smog_front.png");
    }

    public static PollutionMonster boss() {
        Ability[] abyssal = {
            new Ability("Toxic Blast", "toxic", 60, true),
            new Ability("Pollution Wave", "toxic", 50, true),
            new Ability("Dark Smog", "smog", 45, true),
            new Ability("Abyssal Strike", "toxic", 75, true)
        };
        return new BossMonster(abyssal, "/assets/battle/abyssal_front.png");
    }

    public static PollutionMonster randomEnemy() {
        return switch (RANDOM.nextInt(3)) {
            case 0 -> trash();
            case 1 -> toxic();
            default -> smog();
        };
    }
}
