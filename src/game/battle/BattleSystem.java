package game.battle;

import java.util.function.Consumer;

import javax.swing.*;

public class BattleSystem {

    private final Wildling[] party;
    private final PollutionMonster enemy;
    private final BattlePanel panel;

    private final Consumer<Boolean> onEnd;

    private int activeIndex = -1;
    private final boolean[] fought;

    private boolean over = false;
    private boolean enemyTurn = false;
    private boolean battleStarted = false;

    public BattleSystem(Wildling[] party, PollutionMonster enemy, BattlePanel panel, Consumer<Boolean> onEnd) {
        this.party = party;
        this.enemy = enemy;
        this.panel = panel;
        this.onEnd = onEnd;

        fought = new boolean[party.length];

        enemy.scaleHP(Pollution.multiplier());

        // Show the enemy before selecting a Wildling.
        panel.showPreBattleSelection(
            party,
            enemy,
            Pollution.get(),
            this::startBattle
        );
    }

    public void startBattle(int selectedIndex) {

        if (battleStarted || selectedIndex < 0 || selectedIndex >= party.length) {
            return;
        }

        if (party[selectedIndex].isFainted()) {
            return;
        }

        activeIndex = selectedIndex;
        fought[activeIndex] = true;
        battleStarted = true;

        refresh();

        panel.showMainActions();

        panel.startNewAction(
            party[activeIndex].getName() + " enters the battle!"
        );

        panel.addMessage(
            "What will " + party[activeIndex].getName() + " do?"
        );
    }

    public Wildling getActiveWildling() {
        if (activeIndex == -1) {
            return null;
        }

        return party[activeIndex];
    }

    public void useAbility(int index) {
        if (!battleStarted || over || enemyTurn || index < 0 || index >= party[activeIndex].getAbilities().length) {
            return;
        }

        Wildling active = party[activeIndex];
        Ability ability = active.getAbilities()[index];

        if (ability == null) {
            return;
        }

        enemyTurn = true;
        panel.setBattleButtonsEnabled(false);

        // The faster side moves first. Ties go to the player.
        if (enemy.getSpeed() > active.getSpeed()) {
            enemyAttack(() -> playerAttack(ability, this::endRound));
        } else {
            playerAttack(ability, () -> enemyAttack(this::endRound));
        }
    }

    private void playerAttack(Ability ability, Runnable next) {
        Wildling active = party[activeIndex];
        panel.startNewAction(active.getName() + " used " + ability.getName() + "!");
        playSound(ability.getElement());

        // Play the ability animation first, then resolve its damage.
        panel.playAbilityAnimation(ability.getElement(), false, () -> {
            if (over) return;

            double multiplier = ElementSystem.getMultiplier(
                ability.getElement(),
                enemy.getElement()
            );

            int damage = Math.max(
                1,
                (int) Math.round(ability.getPower() * active.getAttack() / 10.0 * multiplier)
            );

            enemy.takeDamage(damage);
            panel.addMessage("It dealt " + damage + " damage!");

            if (multiplier >= 2) {
                panel.addMessage("It's super effective!");
            } else if (multiplier < 1) {
                panel.addMessage("It's not very effective...");
            }

            if (ability.getElement() == Element.FIRE && enemy.getElement() == Element.TRASH) {
                changePollution(5);
                panel.addMessage("The fire increased pollution!");
            }

            refresh();

            if (enemy.isDefeated()) {
                finish(true);
                return;
            }

            next.run();
        });
    }

    public void showSwitchMenu() {
        if (!battleStarted || over || enemyTurn) {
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

        // Check whether this is a forced switch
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
        fought[next] = true;

        panel.addMessage("Go, " + party[next].getName() + "!");

        refresh();

        if (forced) {
            enemyTurn = false;
            panel.setBattleButtonsEnabled(true);

            panel.addMessage(
                "What will " + party[next].getName() + " do?"
            );
        } else {
            enemyTurn = true;
            enemyAttack(this::endRound);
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



    private void enemyAttack(Runnable next) {
        panel.setBattleButtonsEnabled(false);

        Timer timer = new Timer(500, e -> {
            if (over) return;

            Ability ability = enemy.chooseAbility();
            Wildling active = party[activeIndex];
            panel.startNewAction(enemy.getName() + " used " + ability.getName() + "!");
            playSound(ability.getElement());

            // Enemy ability animation plays over the player's Wildling.
            panel.playAbilityAnimation(ability.getElement(), true, () -> {
                if (over) return;

                double bossMultiplier = enemy instanceof BossMonster boss
                    ? boss.getAttackMultiplier()
                    : 1.0;

                int damage = Math.max(
                    1,
                    (int) Math.round(
                        ability.getPower() * enemy.getAttack() / 10.0 * Pollution.multiplier() * bossMultiplier
                    )
                );

                active.takeDamage(damage);
                panel.addMessage(active.getName() + " took " + damage + " damage!");

                if (ability.isPollutionAttack()) {
                    changePollution(10);
                    panel.addMessage("Pollution increased!");
                }

                refresh();

                if (active.isFainted()) {
                    handleFainted(active);
                    return;
                }

                next.run();
            });
        });

        timer.setRepeats(false);
        timer.start();
    }

    private void endRound() {
        Wildling active = party[activeIndex];

        // pollution damage over time (proposal 2.2.4)
        double percent = Pollution.get() >= 80 ? 0.05 : Pollution.get() >= 70 ? 0.02 : 0;
        if (percent > 0) {
            int damage = Math.max(1, (int) Math.round(active.getMaxHP() * percent));
            active.takeDamage(damage);
            panel.addMessage(active.getName() + " took " + damage + " pollution damage!");
            refresh();

            if (active.isFainted()) {
                handleFainted(active);
                return;
            }
        }

        enemyTurn = false;
        panel.setBattleButtonsEnabled(true);
        panel.addMessage("What will " + party[activeIndex].getName() + " do?");
    }


    private void handleFainted(Wildling wildling) {
        panel.addMessage(wildling.getName() + " fainted!");
        if (allFainted()) {
            finish(false);
            return;
        }
        replaceFainted();
    }

    private void awardXP() {
        int reward = enemy.getExperienceReward();

        panel.addMessage(
            "Wildlings that fought gained " + reward + " EXP!"
        );

        for (int i = 0; i < party.length; i++) {
            Wildling wildling = party[i];
            if (fought[i] && !wildling.isFainted()) {

                Ability[] before = wildling.getAbilities().clone();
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

                    Ability[] after = wildling.getAbilities();
                    for (int slot = 0; slot < after.length; slot++) {
                        if (after[slot] != before[slot]) {
                            panel.addMessage(
                                wildling.getName() + " learned " + after[slot].getName()
                                + (before[slot] != null ? " in place of " + before[slot].getName() : "")
                                + "!"
                            );
                        }
                    }
                }
            }
        }
    }

    private void playSound(Element element) {
        SoundManager.playSFX("/assets/audio/" + element.name().toLowerCase() + ".wav");
    }

    private void changePollution(int amount) {
        Pollution.change(amount);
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
            getActiveWildling(),
            enemy,
            Pollution.get()
        );
    }

    private void finish(boolean win) {
        over = true;
        enemyTurn = false;

        if (win) {
            changePollution(-25);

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
