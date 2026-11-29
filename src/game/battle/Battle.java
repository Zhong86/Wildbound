package game.battle;

import java.awt.event.ActionListener;
import java.util.function.Consumer;

import javax.swing.JButton;

import game.world.World;

public class Battle {

    private final BattlePanel ui;
    private final BattleSystem battle;

    public Battle(Wildling[] party, PollutionMonster enemy, Consumer<Boolean> onEnd) {
        ui = new BattlePanel();
        battle = new BattleSystem(party, enemy, ui, win -> {
            SoundManager.stopMusic();
            onEnd.accept(win);
        });

        ui.getFightButton().addActionListener(e -> showAbilities());

        ui.getSwitchButton().addActionListener(e -> battle.showSwitchMenu());

        SoundManager.playMusic("/assets/audio/battle_theme.wav");
    }

    public BattlePanel getPanel() {
        return ui;
    }

    private void showAbilities() {
        if (!ui.getFightButton().isEnabled()) {
            return;
        }

        Ability[] abilities = battle.getActiveWildling().getAbilities();

        for (int i = 0; i < 4 && i < abilities.length; i++) {
            final int index = i;

            // empty slots get a blank, disabled button
            ui.setAbilityButton(
                i,
                abilities[i] == null ? "" : abilities[i].getName() + " (" + abilities[i].getPower() + ")"
            );

            JButton button = ui.getAbilityButton(i);

            for (ActionListener listener : button.getActionListeners()) {
                button.removeActionListener(listener);
            }

            button.addActionListener(e -> {
                ui.showMainActions();
                battle.useAbility(index);
            });
        }

        ui.showAbilityActions();
    }
}
