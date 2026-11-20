package gui.screen;

import gui.SceneManager;
import gui.component.CardView;
import gui.component.CharacterView;
import gui.component.HeroView;
import gui.component.MinionView;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import logic.card.Card;
import logic.card.MinionCard;
import logic.card.PlayContext;
import logic.card.SpellCard;
import logic.character.Damageable;
import logic.character.GameCharacter;
import logic.character.HeroPower;
import logic.character.Minion;
import logic.game.GameManager;
import logic.game.InvalidActionException;
import logic.game.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * The main board. The current player is always drawn at the bottom,
 * the opponent at the top. Every click is turned into a GameManager call,
 * then the whole board is redrawn from the game state.
 *
 * Controls:
 * - Click a card in hand to play it (targeted spells / blood cost minions ask for a choice).
 * - Click your minion or armed hero, then an enemy, to attack.
 * - Right click anywhere or press Cancel to stop the current selection.
 */
public class GameScreen extends BaseScreen {

    /** What the next click on the board means. */
    private enum Mode {
        IDLE,
        ATTACK,          // an attacker is selected, waiting for an enemy
        SPELL_TARGET,    // a targeted spell is waiting for a target
        SACRIFICE,       // a blood cost minion is waiting for sacrifices
        POWER_TARGET     // the hero power is waiting for a target
    }

    private static final String SURRENDER_TEXT = "Surrender";
    private static final String SURRENDER_CONFIRM_TEXT = "Click again to surrender";

    private final GameManager game;

    private Mode mode = Mode.IDLE;
    private GameCharacter selectedAttacker;
    private Card pendingCard;
    private final List<Minion> sacrifices = new ArrayList<>();

    // Layout parts that are refilled on refresh
    private final HBox enemyHeroRow = new HBox(20);
    private final HBox enemyBoard = new HBox(12);
    private final HBox myBoard = new HBox(12);
    private final HBox myHeroRow = new HBox(20);
    private final HBox handRow = new HBox(8);

    // Side panel
    private final Label turnLabel = new Label();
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

    public GameScreen(GameManager game) {
        super("game");
        this.game = game;
        init();
        setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.SECONDARY) {
                cancelSelection();
            }
        });
        showTurnCover();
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

        VBox field = new VBox(10, enemyHeroRow, enemyBoard, myBoard, myHeroRow, handRow);
        field.setAlignment(Pos.CENTER);
        field.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setCenter(field);
        root.setRight(buildSidePanel());
        return root;
    }

    private Node buildSidePanel() {
        turnLabel.getStyleClass().add("panel-title");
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

        VBox panel = new VBox(12, turnLabel, enemyInfo, spacer, message,
                myInfo, manaLabel, heroPowerButton, cancelButton, endTurnButton, surrenderButton);
        panel.getStyleClass().add("side-panel");
        panel.setPadding(new Insets(16));
        panel.setPrefWidth(230);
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
            heroPowerButton.setDisable(power.isUsedThisTurn()
                    || !me.getMana().canAfford(power.getManaCost()));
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
        for (Card card : me.getHand().getCards()) {
            CardView view = new CardView(card);
            view.setPlayable(mode == Mode.IDLE && me.getMana().canAfford(card.getManaCost()));
            view.setMarked(card == pendingCard);
            view.setOnMouseClicked(event -> {
                if (event.getButton() == MouseButton.PRIMARY) {
                    event.consume();
                    onCardClicked(card);
                }
            });
            handRow.getChildren().add(view);
        }
    }

    /** Sets the highlight style of one character based on the current mode. */
    private void applyHighlights(CharacterView<?> view, boolean mine) {
        GameCharacter character = view.getCharacter();
        switch (mode) {
            case IDLE -> view.setReady(mine && character.canAttack());
            case ATTACK -> {
                view.setSelected(character == selectedAttacker);
                view.setTargetable(!mine);
            }
            case SPELL_TARGET, POWER_TARGET -> view.setTargetable(true);
            case SACRIFICE -> {
                if (mine && character instanceof Minion minion) {
                    view.setTargetable(true);
                    view.setSacrificed(sacrifices.contains(minion));
                }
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
        if (card instanceof MinionCard minion && minion.getBloodCost() > 0) {
            pendingCard = card;
            sacrifices.clear();
            mode = Mode.SACRIFICE;
            showMessage("Choose " + minion.getBloodCost() + " of your minions to sacrifice");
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
                doAction(() -> game.attack(selectedAttacker, character));
                resetMode();
            }
            case SPELL_TARGET -> {
                playCard(pendingCard, PlayContext.withTarget(character));
                resetMode();
            }
            case POWER_TARGET -> {
                doAction(() -> game.useHeroPower(character));
                resetMode();
            }
            case SACRIFICE -> {
                if (mine && character instanceof Minion minion) {
                    toggleSacrifice(minion);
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
            playCard(card, PlayContext.withSacrifices(new ArrayList<>(sacrifices)));
            resetMode();
        } else {
            showMessage("Sacrifices: " + sacrifices.size() + " / " + card.getBloodCost());
        }
    }

    private void onHeroPowerClicked() {
        HeroPower power = game.getCurrentPlayer().getHero().getHeroPower();
        if (power == null) {
            return;
        }
        cancelSelection();
        if (power.requiresTarget()) {
            mode = Mode.POWER_TARGET;
            showMessage("Choose a target for " + power.getName());
        } else {
            doAction(() -> game.useHeroPower((Damageable) null));
        }
        refresh();
    }

    private void onEndTurn() {
        cancelSelection();
        if (doAction(game::endTurn)) {
            showMessage("");
            if (!game.isGameOver()) {
                showTurnCover();
            }
        }
        refresh();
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
        sacrifices.clear();
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private void playCard(Card card, PlayContext context) {
        String name = card.getName();
        if (doAction(() -> game.playCard(card, context))) {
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
        try {
            action.run();
        } catch (InvalidActionException e) {
            showMessage(e.getMessage());
            return false;
        }
        if (game.isGameOver()) {
            SceneManager.showGameOver(game);
        }
        return true;
    }

    private void showMessage(String text) {
        message.setText(text);
    }

    /** Hides the board until the next player is ready (hot-seat). */
    private void showTurnCover() {
        showCover(game.getCurrentPlayer().getName() + "'s turn", "Start Turn", null);
    }
}
