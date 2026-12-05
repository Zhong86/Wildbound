package game.v2.battle;

public class Battle {

    private final BattlePanel panel;
    private final BattleSystem battle;

    public boolean isEnd = false;

    public Battle(Wildling[] party, PollutionMonster enemy) {
        panel = new BattlePanel(); 
        battle = new BattleSystem();

    }
}
