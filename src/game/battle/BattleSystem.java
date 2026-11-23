package game.battle;


import java.util.function.Consumer;

import javax.swing.*;

public class BattleSystem {

    private final Wildling[] party;
    private final PollutionMonster enemy;
    private final BattlePanel panel;
    private final Consumer<Boolean> onEnd;

    private int activeIndex = 0;

    private boolean over = false;
    private boolean enemyTurn = false;

    public BattleSystem(Wildling[] party, PollutionMonster enemy, BattlePanel panel, Consumer<Boolean> onEnd) {
        this.party = party;
        this.enemy = enemy;
        this.panel = panel;
        this.onEnd = onEnd;

        while (activeIndex < party.length - 1 && party[activeIndex].isFainted()) {
            activeIndex++;
        }

        refresh();

        panel.startNewAction("A wild " + enemy.getName() + " appeared!");
        panel.addMessage("What will " + party[activeIndex].getName() + " do?");
    }

    public Wildling getActiveWildling() {
        return party[activeIndex];
    }

    public void useAbility(int index) {
        if (over || enemyTurn) {
            return;
        }

        Wildling active = party[activeIndex];
        Ability ability = active.getAbilities()[index];

        panel.startNewAction(active.getName() + " used " + ability.getName() + "!");

        double multiplier = ElementSystem.getMultiplier(
            ability.getElement(),
            enemy.getElement()
        );

        double penalty = 1.0 - Pollution.get() / 400.0;

        int damage = Math.max(
            1,
            (int) Math.round(ability.getPower() * multiplier * penalty)
        );

        enemy.takeDamage(damage);

        panel.addMessage("It dealt " + damage + " damage!");

        if (multiplier >= 2) {
            panel.addMessage("It's super effective!");
        } else if (multiplier < 1) {
            panel.addMessage("It's not very effective...");
        }

        if (ability.getElement() == Element.FIRE
                && enemy.getElement() == Element.TRASH) {

            Pollution.change(10);
            panel.addMessage("The fire increased pollution!");
        }

        refresh();

        if (enemy.isDefeated()) {
            finish(true);
            return;
        }

        enemyAttack();
    }


    public void showSwitchMenu() {
        if (over || enemyTurn) {
            return;
        }

        panel.showSwitchActions(
            party,
            activeIndex,
            false,
            this::switchWildling
        );
    }

    private void switchWildling(int next) {

        if (over || next < 0 || next >= party.length) {
            return;
        }

        if (party[next].isFainted() || next == activeIndex) {
            return;
        }

        boolean forced = enemyTurn && party[activeIndex].isFainted();

        if (enemyTurn && !forced) {
            return;
        }

        panel.showMainActions();

        if (!forced) {
            panel.startNewAction(
                party[activeIndex].getName() + " returned!"
            );
        }

        activeIndex = next;

        panel.addMessage("Go, " + party[next].getName() + "!");

        refresh();

        if (forced) {
            enemyTurn = false;
            panel.setBattleButtonsEnabled(true);

            panel.addMessage(
                "What will " + party[next].getName() + " do?"
            );
        } else {
            enemyAttack();
        }
    }

    private void replaceFainted() {

        panel.addMessage("Choose another Wildling!");

        panel.showSwitchActions(
            party,
            activeIndex,
            true,
            this::switchWildling
        );
    }



    private void enemyAttack() {
        enemyTurn = true;
        panel.setBattleButtonsEnabled(false);

        Timer timer = new Timer(800, e -> {

            if (over) {
                return;
            }

            Ability ability = enemy.chooseAbility();
            Wildling active = party[activeIndex];

            panel.startNewAction(
                enemy.getName() + " used " + ability.getName() + "!"
            );

            int damage = Math.max(
                1,
                (int) Math.round(
                    ability.getPower() * (1 + Pollution.get() / 250.0)
                )
            );

            active.takeDamage(damage);

            panel.addMessage(
                active.getName() + " took " + damage + " damage!"
            );

            if (ability.isPollutionAttack()) {
                Pollution.change(10);
                panel.addMessage("Pollution increased!");
            }

            if (Pollution.get() >= 80 && !active.isFainted()) {
                active.takeDamage(5);

                panel.addMessage(
                    active.getName() + " took 5 pollution damage!"
                );
            }

            refresh();

            if (active.isFainted()) {
                panel.addMessage(active.getName() + " fainted!");

                if (allFainted()) {
                    finish(false);
                    return;
                }

                replaceFainted();
                return;
            }

            enemyTurn = false;
            panel.setBattleButtonsEnabled(true);

            panel.addMessage(
                "What will " + active.getName() + " do?"
            );
        });

        timer.setRepeats(false);
        timer.start();
    }


    private void awardXP() {
        int reward = enemy.getExperienceReward();

        panel.addMessage(
            "Each available Wildling gained " + reward + " EXP!"
        );

        for (Wildling wildling : party) {
            if (!wildling.isFainted()) {

                int oldLevel = wildling.getLevel();
                int gained = wildling.gainExperience(reward);

                if (gained > 0) {
                    panel.addMessage(
                        wildling.getName()
                        + " reached Level "
                        + wildling.getLevel()
                        + "!"
                    );

                    panel.addMessage(
                        "Max HP increased by "
                        + (gained * 10)
                        + "!"
                    );
                }
            }
        }
    }

    private boolean allFainted() {
        for (Wildling wildling : party) {
            if (!wildling.isFainted()) {
                return false;
            }
        }

        return true;
    }

    private void refresh() {
        panel.setBattleData(
            party[activeIndex],
            enemy, 
            Pollution.get()
        );
    }

    private void finish(boolean win) {
        over = true;
        enemyTurn = false;

        if (win) {
            Pollution.change(-25);

            panel.startNewAction(
                enemy.getName() + " was defeated!"
            );

            panel.addMessage(
                "Pollution decreased to " + Pollution.get() + "%."
            );

            awardXP();

        } else {
            panel.startNewAction(
                "All your Wildlings have fainted!"
            );
        }

        refresh();
        panel.setBattleButtonsEnabled(false);
        panel.showContinueAction(() -> onEnd.accept(win));
    }
}
