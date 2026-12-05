package game.battle;

import java.awt.event.ActionListener;

import javax.swing.JButton;

import game.SoundManager;

public class Battle {

    private final BattlePanel panel;
    private final BattleSystem battle;

    public Battle(Wildling[] party, PollutionMonster enemy) {
        panel = new BattlePanel(); 
        battle = new BattleSystem(party, enemy, panel);
        
        panel.getFightButton().addActionListener(e -> showAbilities());
        panel.getSwitchButton().addActionListener(e -> battle.showSwitchMenu());
        panel.setSystem(battle);

        if(enemy.getName().equals("boss")) SoundManager.playMusic("/assets/audio/boss.wav");
        else SoundManager.playMusic("/assets/audio/battle.wav");
    }

    private void showAbilities() {
        if(!panel.getFightButton().isEnabled()) return; 

        Ability[] abilities = battle.getActiveWildling().getAbilities();

        for (int i = 0; i < 4 && i < abilities.length; i++) {
            final int index = i;

            // empty slots get a blank, disabled button
            panel.setAbilityButton(
                i,
                abilities[i] == null ? "" : abilities[i].getName() + " (" + abilities[i].getPower() + ")"
            );

            JButton button = panel.getAbilityButton(i);

            for (ActionListener listener : button.getActionListeners()) {
                button.removeActionListener(listener);
            }

            button.addActionListener(e -> {
                panel.showMainActions();
                battle.useAbility(index);
            });
        }
        panel.showAbilityActions();
    }

    public BattlePanel getPanel() { return panel; }
}
