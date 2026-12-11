# Texas Hold'em Poker — Quarter 3 Project

A desktop Texas Hold'em poker game written in Java with Swing. Three human players play pass-and-play on one computer against one computer-controlled bot. The game has custom pixel-art graphics, fonts, and background music.

---

## Features

- **Animated start screen:** the title screen fades in from black with background music. Use the arrow keys to choose **RULES**, **START**, or **CREDITS**.
- **Four-player table:** Players 1, 2, and 4 are human and share one keyboard and mouse. Player 3 is the **bot**.
- **Full betting rounds:** each player can **Call**, **Raise** (by typing an amount), or **Fold**. The game tracks the pot, each player's current bet, and how much it costs to call.
- **Hidden hole cards:** your two cards stay face down until you **hold SPACE**. This lets players pass the computer around without seeing each other's hands.
- **Community cards:** the flop (3 cards), turn (1), and river (1) are dealt automatically when every remaining player has matched the highest bet.
- **Hand evaluator:** ranks any 7-card set as Straight Flush, Four of a Kind, Full House, Flush, Straight, Three of a Kind, Two Pair, Pair, or High Card. Ties are broken by card values and then by high card.
- **Bot opponent:** the bot raises with three of a kind or better, calls with a pair, and with only a high card it sometimes calls (including the occasional bluff) and otherwise folds. It "thinks" for a few seconds and then shows its choice in a banner.
- **End-of-hand screen:** shows the winner, the winning hand, the pot size, every player's cards and chip count, and who folded. Press **CONTINUE** to deal a new hand. The game ends when a player runs out of chips.
- **Custom art and audio:** pixel-art buttons that move when pressed, digit sprites for chip, pot, and turn counters, custom TTF fonts, and looping music.

---

## Setup Guide

### 1. Install Java

You need a **Java JDK 8 or newer**. The project was built and tested with JDK 25. Check what you have:

```bash
java -version
javac -version
```

If neither command is found, install a JDK (for example [Eclipse Temurin](https://adoptium.net/) or `brew install openjdk` on macOS).

### 2. Get the code

```bash
git clone https://github.com/otalwalkar-code/PokerGameQuarter3Project.git
cd PokerGameQuarter3Project
```

### 3. Compile

```bash
javac *.java
```

### 4. Run

```bash
java Runner
```

> **Important:** run the game **from the project folder**. The game loads its images, fonts, and sounds using paths relative to the current directory, such as `PNG-cards-1.3/ace_of_spades.png` and `backgroundSong.wav`. If you start it from somewhere else, cards and fonts fall back to plain placeholders and the music won't play.

#### Running from an IDE (VS Code, IntelliJ, Eclipse)

Open the project folder and run `Runner.java`. Make sure the run configuration's **working directory** is the project root.

---

## How to Play

| Control | Action |
|---|---|
| ← / → | Move between RULES / START / CREDITS on the title screen |
| Enter | Choose the highlighted menu option |
| Esc | Leave the rules screen |
| **Hold SPACE** | Show your two cards (they hide again when you let go) |
| **CALL** button | Match the current highest bet |
| **RAISE** button | Type an amount in the box under the buttons, then click RAISE |
| **FOLD** button | Give up your hand |
| **CONTINUE** button | Deal the next hand after a showdown |

**The HUD:**
- **Top banner:** the pot (left), whose turn it is (middle), and how much you need to call (right).
- **Bottom left:** the current player's chip count.
- **Center:** the community cards.

**Flow of a hand:**
1. Every player starts with **500 chips**. Player 1 opens with a 10-chip bet and everyone else calls it.
2. Players take turns acting. When it's the bot's turn (Player 3), it acts by itself.
3. When everyone still in the hand has matched the highest bet, the next community cards are dealt.
4. After the river, the best 7-card hand among the players who didn't fold wins the pot. If everyone else folds, the last player left wins right away.

---

## Project Structure

| File | Purpose |
|---|---|
| `Runner.java` | Entry point. Creates the window (`JFrame`) and adds the `Table` panel. |
| `Table.java` | The UI layer, a `JPanel`. Handles the start, rules, game, and end screens, the buttons, keyboard input, music, banner messages, and timing the bot's turn. |
| `HoldEm.java` | The game engine. Builds and shuffles the deck, deals cards, handles betting (call/raise/fold), advances rounds, evaluates hands (`returnRank`), picks the winner, runs the bot's logic, and draws the table. |
| `Player.java` | One player's hand, chips, current bet, and folded/acted status. |
| `Card.java` | One card's value (2–14, where Ace = 14), name, and suit, and loads and draws its image. |
| `Test.java` | A small console program for testing the hand evaluator (`java Test`). |

### Assets

| Asset | Used for |
|---|---|
| `PNG-cards-1.3/` | Card face images (`<name>_of_<suit>.png`; face cards use the `...2.png` versions) |
| `0.png` – `9.png` | Digit sprites for the pot, turn, call, and chip numbers |
| `call*.png`, `raise*.png`, `fold*.png` | Button images (normal and pressed) |
| `backgroundImage.png`, `StartScreen.png`, `pot.png`, `empty.png`, `chips.png`, `space.png` | Table, title screen, and HUD art |
| `PokerFont.ttf`, `upheavtt.ttf` | Custom fonts for the menu and in-game text |
| `backgroundSong.wav`, `gameSong.wav` | Title-screen and in-game music |

### How hand ranking works

`HoldEm.returnRank(cards)` sorts a player's 7 cards (2 hole cards + 5 community cards) and returns an `int[3]`:

- `[0]`: the hand category, from 9 (Straight Flush) down to 1 (High Card)
- `[1]`: the main card value (for example, the rank of the pair or trips)
- `[2]`: the second value (for example, the pair in a full house or the second pair)

`determineWinner()` compares these values in order and uses the highest card as the final tiebreaker.

---

## Known Limitations

- The **CREDITS** menu option has no screen yet.
- Pressing **P** jumps straight to the end screen. This is a debug shortcut.
- Straights don't count Ace-low (A-2-3-4-5), and split pots aren't supported. Ties go to the first player with the matching hand.
- The bot always sits in seat 3, and seating is fixed.

---

## Credits

Made as a Quarter 3 project for Semester 2.
