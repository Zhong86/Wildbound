package game.battle;

import java.util.Random;

public class Roster {

    private static final Random RANDOM = new Random();

    public static Wildling[] starterParty() {
        Ability[] fire = {
            new Ability("Flame Claw", Element.FIRE, 25),
            new Ability("Fireball", Element.FIRE, 30),
            new Ability("Blazing Dash", Element.FIRE, 20),
            new Ability("Inferno Burst", Element.FIRE, 40)
        };

        Ability[] water = {
            new Ability("Water Splash", Element.WATER, 20),
            new Ability("Aqua Shot", Element.WATER, 30),
            new Ability("Wave Crash", Element.WATER, 35),
            new Ability("Hydro Blast", Element.WATER, 40)
        };

        Ability[] nature = {
            new Ability("Leaf Strike", Element.NATURE, 25),
            new Ability("Vine Whip", Element.NATURE, 30),
            new Ability("Nature Pulse", Element.NATURE, 35),
            new Ability("Forest Burst", Element.NATURE, 40)
        };

        return new Wildling[] {
            new Wildling("Embercub", Element.FIRE, 5, 120, 12, 11, fire, "/assets/battle/embercub_back.png"),
            new Wildling("Aquaffin", Element.WATER, 5, 120, 10, 10, water, "/assets/battle/aquaffin_back.png"),
            new Wildling("Natureling", Element.NATURE, 5, 120, 9, 13, nature, "/assets/battle/nature_back.png")
        };
    }

    public static PollutionMonster trash() {
        Ability[] trash = {
            new Ability("Trash Throw", Element.TRASH, 20, true),
            new Ability("Garbage Slam", Element.TRASH, 25),
            new Ability("Waste Explosion", Element.TOXIC, 30, true),
            new Ability("Plastic Barrage", Element.TRASH, 22, true)
        };
        return new PollutionMonster("Trash", Element.TRASH, 5, 50, 9, 6, trash, "/assets/battle/trash_front.png", 120);
    }

    public static PollutionMonster toxic() {
        Ability[] toxic = {
            new Ability("Poison Blast", Element.TOXIC, 25, true),
            new Ability("Acid Spray", Element.TOXIC, 30, true),
            new Ability("Venom Strike", Element.TOXIC, 35, true),
            new Ability("Toxic Explosion", Element.TOXIC, 40, true)
        };
        return new PollutionMonster("Toxic Slime", Element.TOXIC, 5, 50, 10, 10, toxic, "/assets/battle/toxic_front.png", 120);
    }

    public static PollutionMonster smog() {
        Ability[] smog = {
            new Ability("Smoke Cloud", Element.SMOG, 20, true),
            new Ability("Dark Haze", Element.SMOG, 25, true),
            new Ability("Pollution Wave", Element.SMOG, 30, true),
            new Ability("Smog Burst", Element.SMOG, 40, true)
        };
        return new PollutionMonster("Smog Beast", Element.SMOG, 5, 50, 11, 14, smog, "/assets/battle/smog_front.png", 120);
    }

    public static PollutionMonster boss() {
        Ability[] abyssal = {
            new Ability("Toxic Blast", Element.TOXIC, 60, true),
            new Ability("Pollution Wave", Element.TOXIC, 50, true),
            new Ability("Dark Smog", Element.SMOG, 45),
            new Ability("Abyssal Strike", Element.TOXIC, 75)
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
