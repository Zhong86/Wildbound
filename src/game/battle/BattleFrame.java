package game.battle;

import javax.swing.*;
import java.awt.*;

public class BattleFrame extends JFrame {

    public BattleFrame(Wildling[] party, PollutionMonster enemy) {
        setTitle("Wildbound - Battle");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setMinimumSize(new Dimension(720, 540));
        setLocationRelativeTo(null);

        Battle battle = new Battle(party, enemy, win -> dispose());

        setContentPane(battle.getPanel());
    }
}
