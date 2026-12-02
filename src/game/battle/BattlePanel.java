package game.battle;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.function.IntConsumer;

public class BattlePanel extends JPanel {

    private JButton[] currentButtons;
    private int selectedIndex = -1;

    private final Color normalColor = new Color(45, 45, 45);
    private final Color selectedColor = new Color(55, 120, 75);
    private final Color selectedBorder = new Color(130, 255, 160);

    private final BattleScene scene = new BattleScene();
    private final JTextArea dialogue = new JTextArea();
    private final JPanel actions = new JPanel(new GridLayout(1, 2, 8, 8));

    private final JButton fight = new JButton("FIGHT");
    private final JButton change = new JButton("SWITCH WILDLING");
    private final JButton[] moves = new JButton[4];

    // Ability animation state. Sprite sheets contain 6 frames in one horizontal row.
    private Image abilitySheet;
    private int abilityFrame = 0;
    private boolean abilityAnimationActive = false;
    private boolean abilityTargetsPlayer = false;
    private Color abilityFallbackColor = Color.ORANGE;
    private Timer abilityAnimationTimer;

    public BattlePanel() {
        setLayout(new BorderLayout());
        setBackground(Color.BLACK);

        // Keep keyboard input on this panel rather than on individual buttons.
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);

        dialogue.setEditable(false);
        dialogue.setLineWrap(true);
        dialogue.setWrapStyleWord(true);
        dialogue.setFont(new Font("Monospaced", Font.BOLD, 16));
        dialogue.setForeground(Color.WHITE);
        dialogue.setBackground(new Color(35, 53, 91));
        dialogue.setBorder(
            new CompoundBorder(
                new LineBorder(Color.WHITE, 3),
                new EmptyBorder(12, 12, 12, 12)
            )
        );

        JPanel dialogueWrapper = new JPanel(new BorderLayout());
        dialogueWrapper.setBackground(new Color(20, 30, 55));
        dialogueWrapper.setBorder(new EmptyBorder(5, 5, 5, 5));
        dialogueWrapper.add(dialogue, BorderLayout.CENTER);

        style(fight);
        style(change);

        for (int i = 0; i < moves.length; i++) {
            moves[i] = new JButton("");
            style(moves[i]);
            moves[i].setEnabled(false);
        }

        actions.setBorder(
            new CompoundBorder(
                new LineBorder(Color.DARK_GRAY, 3),
                new EmptyBorder(8, 8, 8, 8)
            )
        );
        actions.setBackground(Color.BLACK);
        actions.setFocusable(false);

        JPanel bottom = new JPanel(new GridLayout(1, 2, 6, 0));
        bottom.setBackground(Color.BLACK);
        bottom.setPreferredSize(new Dimension(800, 155));
        bottom.add(dialogueWrapper);
        bottom.add(actions);

        add(scene, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        showMainActions();
    }

    // --------------------------------------------------
    // BUTTON STYLE AND SELECTION HIGHLIGHT
    // --------------------------------------------------

    private void style(JButton button) {
        button.setFont(new Font("Monospaced", Font.BOLD, 15));
        button.setForeground(Color.WHITE);
        button.setBackground(normalColor);
        button.setFocusPainted(false);
        // The menu is controlled by our arrow-key bindings, not Swing button focus.
        // This prevents JButton's own focus handling from interfering with navigation.
        button.setFocusable(false);
        button.setRequestFocusEnabled(false);
        button.setFocusTraversalKeysEnabled(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
    }

    private void updateSelection() {
        if (currentButtons == null) return;

        for (int i = 0; i < currentButtons.length; i++) {
            JButton button = currentButtons[i];
            if (button == null) continue;

            if (i == selectedIndex) {
                button.setBackground(selectedColor);
                button.setForeground(Color.WHITE);
                button.setBorder(
                    BorderFactory.createLineBorder(selectedBorder, 3)
                );
            } else {
                button.setBackground(normalColor);
                button.setForeground(Color.WHITE);
                button.setBorder(
                    BorderFactory.createLineBorder(Color.GRAY, 1)
                );
            }
        }
    }

    // --------------------------------------------------
    // KEYBOARD NAVIGATION (USED BY EVERY MENU)
    // --------------------------------------------------

    // Move the selection to the first enabled button if the current one can't be used.
    private void fixSelection() {
        if (currentButtons == null || currentButtons.length == 0) {
            selectedIndex = -1;
        } else if (selectedIndex < 0 || selectedIndex >= currentButtons.length
                || currentButtons[selectedIndex] == null
                || !currentButtons[selectedIndex].isEnabled()) {
            selectedIndex = -1;
            for (int i = 0; i < currentButtons.length; i++) {
                if (currentButtons[i] != null && currentButtons[i].isEnabled()) {
                    selectedIndex = i;
                    break;
                }
            }
        }
    }

    private void enableKeyboardNavigation(
            JButton[] buttons,
            int startIndex,
            boolean allowBack
    ) {
        currentButtons = buttons;
        selectedIndex = startIndex;
        fixSelection();

        InputMap input = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap map = getActionMap();

        input.put(KeyStroke.getKeyStroke("RIGHT"), "menuRight");
        input.put(KeyStroke.getKeyStroke("LEFT"), "menuLeft");
        input.put(KeyStroke.getKeyStroke("DOWN"), "menuDown");
        input.put(KeyStroke.getKeyStroke("UP"), "menuUp");
        input.put(KeyStroke.getKeyStroke("ENTER"), "menuConfirm");
        input.put(KeyStroke.getKeyStroke("ESCAPE"), "menuBack");

        map.put("menuRight", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                moveSelection(1);
            }
        });

        map.put("menuLeft", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                moveSelection(-1);
            }
        });

        map.put("menuDown", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                moveSelection(2);
            }
        });

        map.put("menuUp", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                moveSelection(-2);
            }
        });

        map.put("menuConfirm", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (currentButtons == null ||
                        selectedIndex < 0 ||
                        selectedIndex >= currentButtons.length) {
                    return;
                }

                JButton selected = currentButtons[selectedIndex];
                if (selected != null && selected.isEnabled()) {
                    selected.doClick();
                }
            }
        });

        map.put("menuBack", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (allowBack) {
                    showMainActions();
                }
            }
        });

        updateSelection();
    }

    /*
     * direction:
     *  1 = right
     * -1 = left
     *  2 = down
     * -2 = up
     *
     * The navigation follows the two-column menu layout and skips
     * disabled buttons (for example, the active or fainted Wildling).
     */
    private void moveSelection(int direction) {
        if (currentButtons == null || currentButtons.length == 0 || selectedIndex < 0) {
            return;
        }

        final int columns = 2;
        int rows = (currentButtons.length + columns - 1) / columns;
        int currentRow = selectedIndex / columns;
        int currentCol = selectedIndex % columns;

        if (direction == 1 || direction == -1) {
            int step = direction;
            for (int attempt = 1; attempt <= columns; attempt++) {
                int col = (currentCol + step * attempt + columns * 2) % columns;
                int candidate = currentRow * columns + col;
                if (isSelectable(candidate)) {
                    selectedIndex = candidate;
                    updateSelection();
                    return;
                }
            }
            moveToNextSelectable(direction);
            return;
        }

        if (direction == 2 || direction == -2) {
            int rowStep = direction > 0 ? 1 : -1;
            for (int rowAttempt = 1; rowAttempt <= rows; rowAttempt++) {
                int targetRow = (currentRow + rowStep * rowAttempt + rows * 2) % rows;

                // Prefer the same column; if it is blank/disabled, use the
                // other enabled item in that row instead.
                for (int colOffset = 0; colOffset < columns; colOffset++) {
                    int col = (currentCol + colOffset) % columns;
                    int candidate = targetRow * columns + col;
                    if (isSelectable(candidate)) {
                        selectedIndex = candidate;
                        updateSelection();
                        return;
                    }
                }
            }
        }
    }

    private boolean isSelectable(int index) {
        return currentButtons != null && index >= 0 && index < currentButtons.length
            && currentButtons[index] != null && currentButtons[index].isVisible()
            && currentButtons[index].isEnabled();
    }

    private void moveToNextSelectable(int direction) {
        if (currentButtons == null || currentButtons.length == 0) return;
        int step = direction >= 0 ? 1 : -1;

        for (int attempt = 1; attempt <= currentButtons.length; attempt++) {
            int candidate = (selectedIndex + step * attempt + currentButtons.length)
                % currentButtons.length;
            if (isSelectable(candidate)) {
                selectedIndex = candidate;
                updateSelection();
                return;
            }
        }
    }

    private void requestKeyboardFocus() {
        SwingUtilities.invokeLater(() -> requestFocusInWindow());
    }

    // --------------------------------------------------
    // MAIN MENU: FIGHT / SWITCH
    // --------------------------------------------------

    public void showMainActions() {
        actions.removeAll();
        actions.setLayout(new GridLayout(1, 2, 8, 8));

        actions.add(fight);
        actions.add(change);

        enableKeyboardNavigation(
            new JButton[]{fight, change},
            0,
            false
        );

        actions.revalidate();
        actions.repaint();
        requestKeyboardFocus();
    }

    public void showContinueAction(Runnable onContinue) {
        actions.removeAll();
        actions.setLayout(new GridLayout(1, 1, 8, 8));

        JButton cont = new JButton("CONTINUE");
        style(cont);
        cont.addActionListener(e -> onContinue.run());
        actions.add(cont);

        enableKeyboardNavigation(new JButton[]{cont}, 0, false);

        actions.revalidate();
        actions.repaint();
        requestKeyboardFocus();
    }

    // --------------------------------------------------
    // ABILITY MENU: FOUR ABILITIES
    // --------------------------------------------------

    public void showAbilityActions() {
        actions.removeAll();
        actions.setLayout(new GridLayout(2, 2, 8, 8));

        for (JButton move : moves) {
            actions.add(move);
        }

        enableKeyboardNavigation(moves, 0, true);

        actions.revalidate();
        actions.repaint();
        requestKeyboardFocus();
    }

    public void setAbilityButton(int index, String text) {
        if (index >= 0 && index < moves.length) {
            String label = text == null ? "" : text.trim();
            moves[index].setText(label);
            moves[index].setEnabled(!label.isEmpty());
        }
    }

    public JButton getAbilityButton(int index) {
        if (index >= 0 && index < moves.length) {
            return moves[index];
        }
        return null;
    }

    // --------------------------------------------------
    // SWITCH MENU: CHOOSE A WILDLING
    // --------------------------------------------------

    public void showSwitchActions(
            Wildling[] party,
            int activeIndex,
            boolean forced,
            IntConsumer onSelect
    ) {
        actions.removeAll();
        actions.setLayout(new GridLayout(2, 2, 8, 8));

        // Fixed 2x2 layout: unused positions are blank and disabled.
        JButton[] buttons = new JButton[4];

        for (int i = 0; i < party.length; i++) {
            final int index = i;
            Wildling wildling = party[i];

            JButton button = new JButton(
                "<html><center>"
                + wildling.getName()
                + "<br>Lv. " + wildling.getLevel()
                + "<br>HP " + wildling.getCurrentHP()
                + "/" + wildling.getMaxHP()
                + "</center></html>"
            );

            style(button);
            button.setFont(new Font("Monospaced", Font.BOLD, 16));
            button.setEnabled(i != activeIndex && !wildling.isFainted());

            button.addActionListener(e -> {
                showMainActions();
                onSelect.accept(index);
            });

            buttons[i] = button;
        }

        if (!forced) {
            JButton back = new JButton("BACK");
            style(back);
            back.addActionListener(e -> showMainActions());
            buttons[Math.min(party.length, buttons.length - 1)] = back;
        }

        // Add all four slots in a stable order.
        for (int i = 0; i < buttons.length; i++) {
            if (buttons[i] == null) {
                JButton blank = new JButton("");
                style(blank);
                blank.setEnabled(false);
                buttons[i] = blank;
            }
            actions.add(buttons[i]);
        }

        int firstAvailable = -1;
        for (int i = 0; i < buttons.length; i++) {
            if (buttons[i] != null && buttons[i].isEnabled()) {
                firstAvailable = i;
                break;
            }
        }

        enableKeyboardNavigation(buttons, firstAvailable, !forced);

        actions.revalidate();
        actions.repaint();
        requestKeyboardFocus();
    }

    // --------------------------------------------------
    // PRE-BATTLE MENU: CHOOSE THE STARTING WILDLING
    // --------------------------------------------------

    public void showPreBattleSelection(
            Wildling[] party,
            PollutionMonster enemy,
            int pollution,
            IntConsumer onSelect
    ) {
        // Show enemy before the battle starts
        scene.data(null, enemy, pollution);

        dialogue.setText(
            "A wild " + enemy.getName() + " appeared!\n"
            + "Choose your starting Wildling."
        );

        actions.removeAll();
        actions.setLayout(new GridLayout(0, 2, 8, 8));

        JButton[] buttons = new JButton[party.length];

        int firstAvailable = -1;

        for (int i = 0; i < party.length; i++) {

            final int index = i;
            Wildling wildling = party[i];

            JButton button = new JButton(
                "<html><center>"
                + wildling.getName()
                + "<br>Lv. " + wildling.getLevel()
                + "<br>HP " + wildling.getCurrentHP()
                + "/" + wildling.getMaxHP()
                + "</center></html>"
            );

            style(button);
            button.setFont(new Font("Monospaced", Font.BOLD, 16));

            button.setEnabled(!wildling.isFainted());

            if (button.isEnabled() && firstAvailable == -1) {
                firstAvailable = i;
            }

            button.addActionListener(e -> onSelect.accept(index));

            buttons[i] = button;
            actions.add(button);
        }

        enableKeyboardNavigation(
            buttons,
            firstAvailable,
            false
        );

        actions.revalidate();
        actions.repaint();
        requestKeyboardFocus();
    }

    // --------------------------------------------------
    // ABILITY SPRITE-SHEET ANIMATION
    // --------------------------------------------------
    public void playAbilityAnimation(
            Element element,
            boolean targetPlayer,
            Runnable onComplete
    ) {
        if (abilityAnimationTimer != null && abilityAnimationTimer.isRunning()) {
            abilityAnimationTimer.stop();
        }

        String elementName = element.name().toLowerCase();
        abilitySheet = SpriteLoader.load(
            "/assets/battle/animations/" + elementName + ".png"
        );
        abilityFrame = 0;
        abilityTargetsPlayer = targetPlayer;
        abilityFallbackColor = getElementColor(element);
        abilityAnimationActive = true;
        scene.repaint();

        final int totalFrames = 6;
        abilityAnimationTimer = new Timer(90, e -> {
            abilityFrame++;
            if (abilityFrame >= totalFrames) {
                abilityAnimationTimer.stop();
                abilityAnimationActive = false;
                abilitySheet = null;
                scene.repaint();
                if (onComplete != null) {
                    onComplete.run();
                }
            } else {
                scene.repaint();
            }
        });
        abilityAnimationTimer.start();
    }

    private Color getElementColor(Element element) {
        switch (element) {
            case FIRE: return new Color(255, 105, 35);
            case WATER: return new Color(65, 175, 255);
            case NATURE: return new Color(100, 205, 90);
            case TRASH: return new Color(160, 125, 75);
            case TOXIC: return new Color(175, 80, 220);
            case SMOG: return new Color(125, 135, 145);
            default: return Color.WHITE;
        }
    }

    // --------------------------------------------------
    // DIALOGUE
    // --------------------------------------------------

    public void clearMessage() {
        dialogue.setText("");
    }

    public void startNewAction(String message) {
        dialogue.setText("");
        addMessage(message);
    }

    public void addMessage(String message) {
        dialogue.append(message + "\n");
        dialogue.setCaretPosition(dialogue.getDocument().getLength());
    }

    // --------------------------------------------------
    // BUTTON GETTERS AND BATTLE STATE
    // --------------------------------------------------

    public JButton getFightButton() {
        return fight;
    }

    public JButton getSwitchButton() {
        return change;
    }

    public void setBattleData(
            Wildling player,
            PollutionMonster enemy,
            int pollution
    ) {
        scene.data(player, enemy, pollution);
    }

    public void setBattleButtonsEnabled(boolean enabled) {
        fight.setEnabled(enabled);
        change.setEnabled(enabled);

        for (JButton button : moves) {
            if (button != null) {
                button.setEnabled(enabled && button.getText() != null
                    && !button.getText().trim().isEmpty());
            }
        }

        // buttons may have been disabled when the menu was built (e.g. after a faint)
        if (enabled) {
            fixSelection();
        }
        updateSelection();
        requestKeyboardFocus();
    }

    private class BattleScene extends JPanel {

        private Wildling player;
        private PollutionMonster enemy;
        private int pollution;

        private final Image bg = SpriteLoader.load(
            "/assets/battle/battle_background.png"
        );

        BattleScene() {
            setPreferredSize(new Dimension(800, 420));
            setBackground(new Color(195, 190, 145));
        }

        void data(Wildling player, PollutionMonster enemy, int pollution) {
            this.player = player;
            this.enemy = enemy;
            this.pollution = pollution;

            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D x = (Graphics2D) g.create();

            x.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
            );

            int w = getWidth();
            int h = getHeight();

            if (bg != null) {
                x.drawImage(bg, 0, 0, w, h, this);
            } else {
                x.setColor(new Color(194, 184, 137));
                x.fillRect(0, 0, w, h);
            }

            if (enemy != null) {
                status(
                    x, 18, 18, Math.min(270, w / 2 - 25), 76,
                    enemy.getName(),
                    enemy.getLevel(),
                    enemy.getCurrentHP(),
                    enemy.getMaxHP()
                );

                sprite(
                    x,
                    SpriteLoader.load(enemy.getSpritePath()),
                    (int) (w * 0.62),
                    (int) (h * 0.12),
                    (int) (w * 0.28),
                    (int) (h * 0.38)
                );
            }

            if (player != null) {
                sprite(
                    x,
                    SpriteLoader.load(player.getSpritePath()),
                    (int) (w * 0.06),
                    (int) (h * 0.43),
                    (int) (w * 0.32),
                    (int) (h * 0.48)
                );

                int bw = Math.min(285, w / 2 - 20);

                status(
                    x, w - bw - 18, h - 98, bw, 80,
                    player.getName(),
                    player.getLevel(),
                    player.getCurrentHP(),
                    player.getMaxHP()
                );
            }

            // Draw the active ability animation over its target.
            if (abilityAnimationActive) {
                drawAbilityEffect(x, w, h);
            }

            // Pollution bar
            x.setColor(new Color(30, 30, 30, 210));
            x.fillRoundRect(w - 155, 12, 140, 22, 8, 8);

            x.setColor(Color.WHITE);
            x.setFont(new Font("Monospaced", Font.BOLD, 11));
            x.drawString("POLLUTION " + pollution + "%", w - 148, 27);

            x.setColor(Color.GRAY);
            x.fillRect(w - 148, 32, 126, 7);

            x.setColor(new Color(155, 75, 180));
            x.fillRect(w - 148, 32, 126 * pollution / 100, 7);

            x.dispose();
        }

        private void sprite(
            Graphics2D g,
            Image image,
            int x,
            int y,
            int width,
            int height
        ) {
            if (image != null) {
                int iw = image.getWidth(this);
                int ih = image.getHeight(this);

                if (iw > 0 && ih > 0) {
                    double scale = Math.min(
                        (double) width / iw,
                        (double) height / ih
                    );

                    int dw = (int) (iw * scale);
                    int dh = (int) (ih * scale);

                    g.drawImage(
                        image,
                        x + (width - dw) / 2,
                        y + (height - dh) / 2,
                        dw,
                        dh,
                        this
                    );

                    return;
                }
            }

            g.setColor(new Color(70, 70, 70, 120));
            g.fillOval(
                x + width / 4,
                y + height / 4,
                width / 2,
                height / 2
            );

            g.setColor(Color.WHITE);
            g.drawString("ADD SPRITE", x + width / 4, y + height / 2);
        }

        private void drawAbilityEffect(Graphics2D g, int w, int h) {
            int centerX = abilityTargetsPlayer ? (int) (w * 0.22) : (int) (w * 0.76);
            int centerY = abilityTargetsPlayer ? (int) (h * 0.64) : (int) (h * 0.36);
            int size = 55 + abilityFrame * 15;

            if (abilitySheet != null) {
                int sheetWidth = abilitySheet.getWidth(this);
                int sheetHeight = abilitySheet.getHeight(this);
                if (sheetWidth > 0 && sheetHeight > 0) {
                    int frameWidth = sheetWidth / 6;
                    int sx1 = abilityFrame * frameWidth;
                    int sx2 = sx1 + frameWidth;
                    int drawSize = 145;
                    g.drawImage(
                        abilitySheet,
                        centerX - drawSize, centerY - drawSize,
                        centerX + drawSize, centerY + drawSize,
                        sx1, 0, sx2, sheetHeight,
                        this
                    );
                    return;
                }
            }

            // Visible fallback while the real sprite-sheet assets are being made.
            g.setColor(new Color(
                abilityFallbackColor.getRed(),
                abilityFallbackColor.getGreen(),
                abilityFallbackColor.getBlue(),
                Math.max(35, 180 - abilityFrame * 22)
            ));
            g.fillOval(centerX - size / 2, centerY - size / 2, size, size);
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(4));
            g.drawOval(centerX - size / 2, centerY - size / 2, size, size);
        }

        private void status(
            Graphics2D g,
            int x,
            int y,
            int w,
            int h,
            String name,
            int level,
            int hp,
            int maxHP
        ) {
            g.setColor(new Color(248, 246, 220));
            g.fillRoundRect(x, y, w, h, 12, 12);

            g.setColor(new Color(55, 65, 48));
            g.setStroke(new BasicStroke(3));
            g.drawRoundRect(x, y, w, h, 12, 12);

            g.setFont(new Font("Monospaced", Font.BOLD, 13));
            g.setColor(Color.BLACK);

            g.drawString(name.toUpperCase(), x + 10, y + 22);
            g.drawString("Lv" + level, x + w - 48, y + 22);

            int bx = x + 35;
            int by = y + 24;
            int bw = w - 48;

            g.setFont(new Font("Monospaced", Font.BOLD, 10));
            g.drawString("HP", x + 10, by + 10);

            g.setColor(Color.DARK_GRAY);
            g.fillRoundRect(bx, by, bw, 12, 6, 6);

            double ratio = maxHP == 0 ? 0 : (double) hp / maxHP;

            if (ratio > 0.5) {
                g.setColor(new Color(91, 167, 83));
            } else if (ratio > 0.2) {
                g.setColor(new Color(220, 170, 45));
            } else {
                g.setColor(new Color(190, 55, 45));
            }

            g.fillRoundRect(bx, by, (int) (bw * ratio), 12, 6, 6);

            g.setColor(Color.BLACK);
            g.drawString(hp + "/" + maxHP, x + w - 78, y + 65);
        }
    }
}
