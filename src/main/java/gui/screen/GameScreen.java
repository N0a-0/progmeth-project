package gui.screen;

import gui.SceneManager;
import gui.SoundManager;
import gui.SoundManager.Sfx;
import gui.component.CardView;
import gui.component.CharacterView;
import gui.component.HeroView;
import gui.component.MinionView;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Tooltip;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import logic.card.Card;
import logic.card.MinionCard;
import logic.card.PlayContext;
import logic.card.SpellCard;
import logic.character.GameCharacter;
import logic.character.HeroPower;
import logic.character.Minion;
import logic.game.GameManager;
import logic.game.InvalidActionException;
import logic.game.Player;
import logic.game.TurnTimer;

import java.util.ArrayList;
import java.util.List;

/**
 * The main board. The current player is always drawn at the bottom,
 * the opponent at the top. Every click is turned into a GameManager call,
 * then the whole board is redrawn from the game state.
 *
 * Controls:
 * - Click a card in hand to play it (targeted spells, blood cost minions and
 *   targeted Battlecries ask for a choice).
 * - Click your minion or armed hero, then an enemy, to attack.
 * - Press the hero power button, then click one of your minions to sacrifice it
 *   (Blood Offering). Some powers then ask for a target.
 * - Right click anywhere or press Cancel to stop the current selection.
 *
 * Each turn has a time limit (see {@link TurnTimer}). The countdown starts
 * as soon as the previous turn ends; when it reaches zero the turn ends.
 */
public class GameScreen extends BaseScreen {

    /** What the next click on the board means. */
    private enum Mode {
        IDLE,
        ATTACK,          // an attacker is selected, waiting for an enemy
        SPELL_TARGET,    // a targeted spell is waiting for a target
        SACRIFICE,       // a blood cost minion is waiting for sacrifices
        BATTLECRY_TARGET, // a minion with a targeted Battlecry is waiting for a target
        OFFERING,        // the hero power is waiting for a friendly minion to sacrifice
        POWER_TARGET     // the hero power has its offering and is waiting for a target
    }

    private static final String SURRENDER_TEXT = "Surrender";
    private static final String SURRENDER_CONFIRM_TEXT = "Click again to surrender";
    /** The timer turns red when this many seconds or fewer are left. */
    private static final int TIMER_WARNING_SECONDS = 10;
    private static final String TIMER_WARNING_CLASS = "timer-warning";

    private static final double SIDE_PANEL_WIDTH = 230;
    /** Normal gap between cards in hand when they all fit. */
    private static final double HAND_SPACING = 8;
    /**
     * Width the hand may use: the window minus the side panel and the paddings
     * around the field and the hand row (with a small safety margin).
     */
    private static final double HAND_AREA_WIDTH = SceneManager.WIDTH - SIDE_PANEL_WIDTH - 40;

    private final GameManager game;
    private final TurnTimer turnTimer = new TurnTimer();
    /** Ticks once per second while a turn is running. */
    private final Timeline clock = new Timeline(new KeyFrame(Duration.seconds(1), event -> onClockTick()));

    private Mode mode = Mode.IDLE;
    private GameCharacter selectedAttacker;
    private Card pendingCard;
    private final List<Minion> sacrifices = new ArrayList<>();
    /** Minion chosen as the hero power's offering while a target is being chosen. */
    private Minion pendingOffering;

    // Layout parts that are refilled on refresh
    private final HBox enemyHeroRow = new HBox(20);
    private final HBox enemyBoard = new HBox(12);
    private final HBox myBoard = new HBox(12);
    private final HBox myHeroRow = new HBox(20);
    private final HBox handRow = new HBox(HAND_SPACING);

    // Side panel
    private final Label turnLabel = new Label();
    private final Label timerLabel = new Label();
    private final ProgressBar timerBar = new ProgressBar(1);
    private final Label manaLabel = new Label();
    private final Label enemyInfo = new Label();
    private final Label myInfo = new Label();
    private final Label message = new Label();
    private final Button heroPowerButton = new Button();
    private final Button cancelButton = new Button("Cancel");
    private final Button endTurnButton = new Button("End Turn");
    private final Button surrenderButton = new Button(SURRENDER_TEXT);
    /** True after the first click on Surrender; the second click confirms. */
    private boolean surrenderArmed;

    /**
     * Builds the board and starts the countdown of the current turn.
     *
     * @param game a game whose mulligan is finished
     */
    public GameScreen(GameManager game) {
        super("game");
        this.game = game;
        init();
        setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.SECONDARY) {
                cancelSelection();
            }
        });
        clock.setCycleCount(Animation.INDEFINITE);
        beginTurn();
    }

    // ------------------------------------------------------------------
    // Layout
    // ------------------------------------------------------------------

    @Override
    protected Node buildContent() {
        for (HBox row : List.of(enemyHeroRow, enemyBoard, myBoard, myHeroRow, handRow)) {
            row.setAlignment(Pos.CENTER);
        }
        enemyBoard.getStyleClass().addAll("board-row", "enemy-board");
        myBoard.getStyleClass().addAll("board-row", "my-board");
        enemyBoard.setMinHeight(MinionView.HEIGHT + 20);
        myBoard.setMinHeight(MinionView.HEIGHT + 20);
        handRow.getStyleClass().add("hand-row");
        handRow.setMinHeight(CardView.HEIGHT + 16);

        // Small gaps so the whole field (about 750px) fits the 760px window.
        VBox field = new VBox(4, enemyHeroRow, enemyBoard, myBoard, myHeroRow, handRow);
        field.setAlignment(Pos.CENTER);
        field.setPadding(new Insets(4));

        BorderPane root = new BorderPane();
        root.setCenter(field);
        root.setRight(buildSidePanel());
        return root;
    }

    private Node buildSidePanel() {
        turnLabel.getStyleClass().add("panel-title");
        timerLabel.getStyleClass().add("timer-label");
        timerBar.getStyleClass().add("timer-bar");
        timerBar.setMaxWidth(Double.MAX_VALUE);
        manaLabel.getStyleClass().add("mana-label");
        enemyInfo.getStyleClass().add("panel-text");
        myInfo.getStyleClass().add("panel-text");
        message.getStyleClass().add("message");
        message.setWrapText(true);

        heroPowerButton.getStyleClass().add("secondary-button");
        heroPowerButton.setMaxWidth(Double.MAX_VALUE);
        heroPowerButton.setOnAction(event -> onHeroPowerClicked());

        cancelButton.getStyleClass().add("secondary-button");
        cancelButton.setMaxWidth(Double.MAX_VALUE);
        cancelButton.setOnAction(event -> cancelSelection());

        endTurnButton.getStyleClass().add("primary-button");
        endTurnButton.setMaxWidth(Double.MAX_VALUE);
        endTurnButton.setOnAction(event -> onEndTurn());

        surrenderButton.getStyleClass().addAll("secondary-button", "danger-button");
        surrenderButton.setMaxWidth(Double.MAX_VALUE);
        surrenderButton.setOnAction(event -> onSurrenderClicked());

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        VBox panel = new VBox(12, turnLabel, timerLabel, timerBar, enemyInfo, spacer, message,
                myInfo, manaLabel, heroPowerButton, cancelButton, endTurnButton, surrenderButton);
        panel.getStyleClass().add("side-panel");
        panel.setPadding(new Insets(16));
        panel.setPrefWidth(SIDE_PANEL_WIDTH);
        return panel;
    }

    // ------------------------------------------------------------------
    // Redraw
    // ------------------------------------------------------------------

    @Override
    public void refresh() {
        Player me = game.getCurrentPlayer();
        Player enemy = game.getOpponentOf(me);

        enemyHeroRow.getChildren().setAll(createHeroView(enemy, false));
        myHeroRow.getChildren().setAll(createHeroView(me, true));
        fillBoard(enemyBoard, enemy, false);
        fillBoard(myBoard, me, true);
        fillHand(me);

        turnLabel.setText("Turn " + game.getTurnNumber() + "\n" + me.getName());
        manaLabel.setText("Mana " + me.getMana().getAvailable() + " / " + me.getMana().getCrystals());
        enemyInfo.setText(enemy.getName() + "\nHand " + enemy.getHand().size()
                + "   Deck " + enemy.getDeck().size());
        myInfo.setText("Deck " + me.getDeck().size());

        HeroPower power = me.getHero().getHeroPower();
        if (power == null) {
            heroPowerButton.setText("No Hero Power");
            heroPowerButton.setDisable(true);
        } else {
            heroPowerButton.setText(power.getName() + " (" + power.getManaCost() + ")");
            heroPowerButton.setTooltip(new Tooltip(power.getDescription()));
            heroPowerButton.setDisable(power.isUsedThisTurn()
                    || !me.getMana().canAfford(power.getManaCost())
                    || me.getBoard().size() == 0);
        }
        cancelButton.setDisable(mode == Mode.IDLE);
    }

    private HeroView createHeroView(Player owner, boolean mine) {
        HeroView view = new HeroView(owner.getHero());
        applyHighlights(view, mine);
        view.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                event.consume();
                onCharacterClicked(owner.getHero(), mine);
            }
        });
        return view;
    }

    private void fillBoard(HBox row, Player owner, boolean mine) {
        row.getChildren().clear();
        for (Minion minion : owner.getBoard().getMinions()) {
            MinionView view = new MinionView(minion);
            applyHighlights(view, mine);
            view.setOnMouseClicked(event -> {
                if (event.getButton() == MouseButton.PRIMARY) {
                    event.consume();
                    onCharacterClicked(minion, mine);
                }
            });
            row.getChildren().add(view);
        }
    }

    private void fillHand(Player me) {
        handRow.getChildren().clear();
        handRow.setSpacing(handSpacing(me.getHand().size()));
        for (Card card : me.getHand().getCards()) {
            CardView view = new CardView(card);
            view.setPlayable(mode == Mode.IDLE && canStartPlaying(me, card));
            view.setMarked(card == pendingCard);
            // Cards may overlap in a full hand: draw the hovered card on top of its neighbours.
            // (viewOrder changes only the drawing order, not the position in the row.)
            view.setOnMouseEntered(event -> view.setViewOrder(-1));
            view.setOnMouseExited(event -> view.setViewOrder(0));
            view.setOnMouseClicked(event -> {
                if (event.getButton() == MouseButton.PRIMARY) {
                    event.consume();
                    onCardClicked(card);
                }
            });
            handRow.getChildren().add(view);
        }
    }

    /**
     * Gap between cards in hand. When the cards do not fit in the hand area,
     * the gap becomes negative so the cards overlap like a fan.
     */
    private static double handSpacing(int cardCount) {
        if (cardCount <= 1) {
            return HAND_SPACING;
        }
        double free = HAND_AREA_WIDTH - cardCount * CardView.WIDTH;
        return Math.min(HAND_SPACING, free / (cardCount - 1));
    }

    /**
     * Quick check before a card asks the player for targets or sacrifices:
     * enough mana and, for a blood-cost minion, enough minions to sacrifice.
     * The full rules are still checked by GameManager when the card is played.
     */
    private static boolean canStartPlaying(Player me, Card card) {
        if (!me.getMana().canAfford(card.getManaCost())) {
            return false;
        }
        return !(card instanceof MinionCard minion) || minion.hasEnoughSacrifices(me);
    }

    /** Sets the highlight style of one character based on the current mode. */
    private void applyHighlights(CharacterView<?> view, boolean mine) {
        GameCharacter character = view.getCharacter();
        switch (mode) {
            case IDLE -> view.setReady(mine && character.canAttack());
            case ATTACK -> {
                view.setSelected(character == selectedAttacker);
                // Minions hidden behind a Taunt minion cannot be attacked.
                view.setTargetable(!mine && !game.isBlockedByTaunt(character));
            }
            case SPELL_TARGET -> view.setTargetable(true);
            case OFFERING -> view.setTargetable(mine && character instanceof Minion);
            case POWER_TARGET -> {
                // The offering dies before the power resolves, so it is not a valid target.
                boolean offered = character == pendingOffering;
                view.setSacrificed(offered);
                view.setTargetable(!offered);
            }
            case SACRIFICE -> {
                if (mine && character instanceof Minion minion) {
                    view.setTargetable(true);
                    view.setSacrificed(sacrifices.contains(minion));
                }
            }
            case BATTLECRY_TARGET -> {
                // Minions chosen as sacrifices will die first, so they are not valid targets.
                boolean sacrificed = character instanceof Minion minion && sacrifices.contains(minion);
                view.setSacrificed(sacrificed);
                view.setTargetable(!sacrificed);
            }
        }
    }

    // ------------------------------------------------------------------
    // Input
    // ------------------------------------------------------------------

    private void onCardClicked(Card card) {
        disarmSurrender();
        if (mode != Mode.IDLE) {
            cancelSelection();
        }
        Player me = game.getCurrentPlayer();
        if (!me.getMana().canAfford(card.getManaCost())) {
            rejectClick("Not enough mana");
            return;
        }
        if (card instanceof MinionCard minion && !minion.hasEnoughSacrifices(me)) {
            rejectClick(card.getName() + " needs " + minion.getBloodCost()
                    + " of your minions to sacrifice");
            return;
        }
        if (card instanceof MinionCard minion && minion.getBloodCost() > 0) {
            pendingCard = card;
            sacrifices.clear();
            mode = Mode.SACRIFICE;
            showMessage("Choose " + minion.getBloodCost() + " of your minions to sacrifice");
        } else if (card instanceof MinionCard minion && minion.battlecryRequiresTarget()) {
            if (!me.getBoard().hasSpace()) {
                showMessage("Your board is full");
            } else {
                startBattlecryTarget(minion);
            }
        } else if (card instanceof SpellCard spell && spell.requiresTarget()) {
            pendingCard = card;
            mode = Mode.SPELL_TARGET;
            showMessage("Choose a target for " + card.getName());
        } else {
            playCard(card, PlayContext.none());
        }
        refresh();
    }

    private void onCharacterClicked(GameCharacter character, boolean mine) {
        disarmSurrender();
        switch (mode) {
            case IDLE -> {
                if (mine && character.canAttack()) {
                    selectedAttacker = character;
                    mode = Mode.ATTACK;
                    showMessage("Choose an enemy to attack");
                } else if (mine) {
                    showMessage(character.getName() + " cannot attack now");
                }
            }
            case ATTACK -> {
                if (mine) {
                    // Switch to another attacker (or deselect the same one).
                    GameCharacter previous = selectedAttacker;
                    cancelSelection();
                    if (character != previous) {
                        onCharacterClicked(character, true);
                    }
                    return;
                }
                doAction(() -> game.attack(selectedAttacker, character), Sfx.ATTACK);
                resetMode();
            }
            case SPELL_TARGET -> {
                playCard(pendingCard, PlayContext.withTarget(character));
                resetMode();
            }
            case OFFERING -> {
                if (mine && character instanceof Minion minion) {
                    chooseOffering(minion);
                } else {
                    showMessage("Choose one of your own minions to sacrifice");
                }
            }
            case POWER_TARGET -> {
                if (character == pendingOffering) {
                    showMessage("That minion is being sacrificed. Choose another target");
                } else {
                    Minion offering = pendingOffering;
                    doAction(() -> game.useHeroPower(offering, character), Sfx.HERO_POWER);
                    resetMode();
                }
            }
            case SACRIFICE -> {
                if (mine && character instanceof Minion minion) {
                    toggleSacrifice(minion);
                }
            }
            case BATTLECRY_TARGET -> {
                if (character instanceof Minion minion && sacrifices.contains(minion)) {
                    showMessage("That minion is being sacrificed. Choose another target");
                } else {
                    playCard(pendingCard, new PlayContext(character, new ArrayList<>(sacrifices)));
                    resetMode();
                }
            }
        }
        refresh();
    }

    private void toggleSacrifice(Minion minion) {
        if (!sacrifices.remove(minion)) {
            sacrifices.add(minion);
        }
        MinionCard card = (MinionCard) pendingCard;
        if (sacrifices.size() == card.getBloodCost()) {
            if (card.battlecryRequiresTarget()) {
                // Keep the chosen sacrifices and ask for the Battlecry target next.
                startBattlecryTarget(card);
            } else {
                playCard(card, PlayContext.withSacrifices(new ArrayList<>(sacrifices)));
                resetMode();
            }
        } else {
            showMessage("Sacrifices: " + sacrifices.size() + " / " + card.getBloodCost());
        }
    }

    /** Waits for the player to choose the target of a minion's Battlecry. */
    private void startBattlecryTarget(MinionCard card) {
        pendingCard = card;
        mode = Mode.BATTLECRY_TARGET;
        showMessage("Choose a target for " + card.getName() + "'s Battlecry");
    }

    private void onHeroPowerClicked() {
        HeroPower power = game.getCurrentPlayer().getHero().getHeroPower();
        if (power == null) {
            return;
        }
        cancelSelection();
        if (game.getCurrentPlayer().getBoard().size() == 0) {
            showMessage("You need a minion to sacrifice");
        } else {
            mode = Mode.OFFERING;
            showMessage("Choose one of your minions to sacrifice for " + power.getName());
        }
        refresh();
    }

    /** The player picked the minion to sacrifice for the hero power. */
    private void chooseOffering(Minion offering) {
        HeroPower power = game.getCurrentPlayer().getHero().getHeroPower();
        if (power.requiresTarget()) {
            pendingOffering = offering;
            mode = Mode.POWER_TARGET;
            showMessage("Choose a target for " + power.getName());
        } else {
            doAction(() -> game.useHeroPower(offering, null), Sfx.HERO_POWER);
            resetMode();
        }
    }

    private void onEndTurn() {
        cancelSelection();
        finishTurn();
    }

    // ------------------------------------------------------------------
    // Turn timer
    // ------------------------------------------------------------------

    /** Starts the countdown for the current turn and announces the player. */
    private void beginTurn() {
        turnTimer.start(game.getTurnNumber());
        updateTimerDisplay();
        clock.playFromStart();
        SoundManager.play(Sfx.TURN_START);
        showBanner(game.getCurrentPlayer().getName() + "'s Turn",
                "Time limit " + TurnTimer.format(turnTimer.getTimeLimit()));
    }

    /** Ends the current turn and, if the game goes on, starts the next one. */
    private void finishTurn() {
        clock.stop();
        turnTimer.stop();
        if (doAction(game::endTurn) && !game.isGameOver()) {
            beginTurn();
        }
        refresh();
    }

    private void onClockTick() {
        if (game.isGameOver()) {
            clock.stop();
            return;
        }
        boolean timeUp = turnTimer.tick(1);
        updateTimerDisplay();
        if (timeUp) {
            onTimeUp();
        } else if (turnTimer.getRemainingSeconds() <= TIMER_WARNING_SECONDS) {
            // Tick every second during the last seconds to warn the player.
            SoundManager.play(Sfx.TIMER_TICK);
        }
    }

    /** Time ran out: drop any half-finished action and end the turn. */
    private void onTimeUp() {
        String name = game.getCurrentPlayer().getName();
        cancelSelection();
        finishTurn();
        if (!game.isGameOver()) {
            showMessage("Time's up! " + name + "'s turn ended.");
        }
    }

    private void updateTimerDisplay() {
        int remaining = turnTimer.getRemainingSeconds();
        timerLabel.setText("Time " + TurnTimer.format(remaining));
        timerBar.setProgress(turnTimer.getProgress());
        boolean warning = remaining <= TIMER_WARNING_SECONDS;
        for (Node node : List.of(timerLabel, timerBar)) {
            node.getStyleClass().remove(TIMER_WARNING_CLASS);
            if (warning) {
                node.getStyleClass().add(TIMER_WARNING_CLASS);
            }
        }
    }

    /** First click asks for confirmation, second click gives up the game. */
    private void onSurrenderClicked() {
        if (!surrenderArmed) {
            cancelSelection();
            surrenderArmed = true;
            surrenderButton.setText(SURRENDER_CONFIRM_TEXT);
            return;
        }
        doAction(game::surrender);
    }

    private void disarmSurrender() {
        surrenderArmed = false;
        surrenderButton.setText(SURRENDER_TEXT);
    }

    private void cancelSelection() {
        resetMode();
        showMessage("");
        refresh();
    }

    private void resetMode() {
        disarmSurrender();
        mode = Mode.IDLE;
        selectedAttacker = null;
        pendingCard = null;
        pendingOffering = null;
        sacrifices.clear();
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private void playCard(Card card, PlayContext context) {
        String name = card.getName();
        if (doAction(() -> game.playCard(card, context), Sfx.CARD_PLAY)) {
            showMessage("Played " + name);
        }
    }

    /** An action on the game that may be rejected by the rules. */
    @FunctionalInterface
    private interface GameAction {
        void run() throws InvalidActionException;
    }

    /**
     * Runs an action, shows the error message if it is rejected,
     * and moves to the game over screen if the game ended.
     *
     * @return true if the action succeeded
     */
    private boolean doAction(GameAction action) {
        return doAction(action, null);
    }

    /**
     * Same as {@link #doAction(GameAction)}, and plays a sound when the action
     * succeeds or the error sound when it is rejected.
     *
     * @param successSound sound to play on success, or null for none
     */
    private boolean doAction(GameAction action, Sfx successSound) {
        try {
            action.run();
        } catch (InvalidActionException e) {
            SoundManager.play(Sfx.ERROR);
            showMessage(e.getMessage());
            return false;
        }
        SoundManager.play(successSound);
        if (game.isGameOver()) {
            clock.stop();
            hideBanner();
            SceneManager.showGameOver(game);
        }
        return true;
    }

    /** Refuses a click with a message and the error sound. */
    private void rejectClick(String text) {
        SoundManager.play(Sfx.ERROR);
        showMessage(text);
        refresh();
    }

    private void showMessage(String text) {
        message.setText(text);
    }
}
