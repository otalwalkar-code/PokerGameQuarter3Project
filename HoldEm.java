import java.awt.Graphics;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.util.ArrayList;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;

public class HoldEm  {

    private Card[] deck;
    private String lastBotAction = "";
    private ArrayList<Card> table;
    private String winningHand = "";

    private Font gameFont;
    public String bannerMessage = "";
    private BufferedImage space;
    
    private ArrayList<Player> players;
    public boolean showAllHands;
    private int playerTurn = 0;
    private int deckIndex = 0;
    private boolean cardsHidden = true;
    private BufferedImage potImageEmpty;

    private int pot = 0;
    private int highestBet = 0;

    private boolean raisable;
    

    private int numRoundsSoFar = 0;
    private int winnerIndex = -1;
    private boolean roundOver = false;
    private BufferedImage backgroundImage;
    private BufferedImage potImage;
    public boolean showEmpty = false;
    private BufferedImage[] numImages = new BufferedImage[10];

    private BufferedImage chipImage;

    public HoldEm() {

        try {
            backgroundImage = ImageIO.read(new File("backgroundImage.png"));
            potImage = ImageIO.read(new File("pot.png"));
            potImageEmpty = ImageIO.read(new File("empty.png"));
            chipImage = ImageIO.read(new File("chips.png"));
            space = ImageIO.read(new File("space.png"));
            for (int i = 0; i <= 9; i++) {
                numImages[i] = ImageIO.read(new File(i + ".png"));
            }

        } catch (IOException e){
            e.printStackTrace();
        }
        


        try {
			gameFont = Font.createFont(Font.TRUETYPE_FONT, new File("upheavtt.ttf"));
			gameFont = gameFont.deriveFont(45f); // size
		} 
		catch (Exception e) {
			gameFont = new Font("Arial", Font.BOLD, 40); // fallback
		}
        
        table = new ArrayList<Card>();
        players = new ArrayList<Player>();
        for (int i = 0; i < 4; i ++){
            players.add(new Player());
        }
        deck = new Card[52];
        for (int c = 2; c <= 14; c++){
            
            for (int s = 0; s <= 3; s++){
                
                int value;
                String name;
                String suit;
                
                if (s == 0){
                    suit = "hearts";
                }
                else if (s == 1){
                    suit = "diamonds";
                }
                else if (s == 2){
                    suit = "clubs";
                }
                else{
                    suit = "spades";
                }

                if (c <= 10){
                    value = c;
                    name = "" + c;
                } 
                else if(c == 14){
                    value = 14;
                    name = "ace";
                } 
                else if (c == 11){
                    value = 11;
                    name = "jack";
                }
                else if (c == 12){
                    value = 12;
                    name = "queen";
                } 
                else{
                    value = 13;
                    name = "king";
                } 

                
                deck[13 * s + c - 2] = new Card(value, name, suit);

                    
            }
                
            

            

            
        }

        shuffle();
        dealCards();

        for (int i = 0; i <players.size(); i++) {
            if (i == 0){
                raise(players.get(i), 10);

            }
            else {
                call(players.get(i));
            }
            players.get(i).setInteracted(false);
            

        }
        raisable = false;
        


    }

    public void drawGame(Graphics g){
        FontMetrics fm = g.getFontMetrics(gameFont);

        //background
        
        g.drawImage(backgroundImage, 0,0, 1000,600, null);
        
        
        for(int i = 0; i < table.size(); i ++){
            table.get(i).drawMe(g, 305 + 80 * i, 232, 70, 85);
        }

        for(int i = 0; i < players.get(playerTurn).returnHand().size(); i ++){

            if (!cardsHidden){
                players.get(playerTurn).returnHand().get(i).drawMe(g, 404 + 96* i, 370, 92, 112);
            }
        }
        g.drawImage(chipImage, 2, 448, 255, 115, null);
        drawNumber(g, players.get(playerTurn).getCurrentChips(), 160, 499);
        g.drawImage(space, 740, 460, 260, 115, null);

        if (showEmpty) {
            g.drawImage(potImageEmpty, 207, 0, 586, 153, null);
            FontMetrics fmBanner = g.getFontMetrics(gameFont);
            g.setFont(gameFont);
            g.setColor(new Color(139, 90, 0));
            g.drawString(bannerMessage, 500 - fmBanner.stringWidth(bannerMessage)/2 + 3, 83);
            g.setColor(new Color(255, 215, 0));
            g.drawString(bannerMessage, 500 - fmBanner.stringWidth(bannerMessage)/2, 80);
        } else {
            g.drawImage(potImage, 207, 0, 586, 153, null);

            g.setFont(gameFont);

            /* 
            String potStr = "" + pot;
            int potX = 340 - fm.stringWidth(potStr) / 2; //for centering
            g.setColor(new Color(139, 90, 0));
            g.drawString(potStr, potX + 3, 83);
            g.setColor(new Color(255, 215, 0));
            g.drawString(potStr, potX, 80);

            String playerStr = "" + (playerTurn + 1);
            int playerX = 500 - fm.stringWidth(playerStr) / 2;
            g.setColor(new Color(139, 90, 0));
            g.drawString(playerStr, playerX + 3, 83);
            g.setColor(new Color(255, 215, 0));
            g.drawString(playerStr, playerX, 80);

            String callStr = "" + (highestBet - players.get(playerTurn).getCurrentBet());
            int callX = 660 - fm.stringWidth(callStr) / 2;
            g.setColor(new Color(139, 90, 0));
            g.drawString(callStr, callX + 3, 83);
            g.setColor(new Color(255, 215, 0));
            g.drawString(callStr, callX, 80);
            */
            drawNumber(g, pot, 340, 52);
            drawNumber(g, playerTurn + 1, 500, 52);
            drawNumber(g, highestBet - players.get(playerTurn).getCurrentBet(), 660, 52);

        }
        
        
        //show which player, pot, call value
        


        
    }

    public ArrayList<Card> returnSevenCards(){
        ArrayList<Card> seven = new ArrayList<Card>();
        for (int i = 0; i < 7; i ++){
            seven.add(deck[deckIndex]);
            deckIndex ++;
        }
        return seven;
    }

    public void shuffle(){
        for (int i = 0; i < deck.length; i ++){
            int j = (int)(Math.random() * deck.length);
            
            Card place = deck[j];
            deck[j] = deck[i];
            deck[i] = place;
        }
    }

    public void sort(ArrayList<Card> cardList){
        for (int i = 0; i < cardList.size(); i ++){
            for(int j = 0; j < cardList.size() - 1 - i; j ++){
                if (cardList.get(j).returnValue() > cardList.get(j+1).returnValue()){
                    Card place = cardList.get(j);
                    cardList.set(j, cardList.get(j + 1));
                    cardList.set(j + 1, place);
                }
            }
        }
    }

    public void dealCards(){
        for (Player each: players){
            each.addCard(deck[deckIndex]);
            deckIndex ++;
            each.addCard(deck[deckIndex]);
            deckIndex ++;
        }
    }

    public void nextTurn(){
        playerTurn++;
        playerTurn %= players.size();

        while (players.get(playerTurn).hasFolded()) { //if the player folded, skips
            playerTurn++;
            playerTurn %= players.size();
        }
    }

    public int returnHigh(ArrayList<Card> hand){
        int high = hand.get(0).returnValue();
        for (Card each: hand){
            if (each.returnValue() > high){
                high = each.returnValue();
            }
        }
        return high;
    }

    public int[] returnRank(ArrayList<Card> set){
        
        sort(set);
        ArrayList<Card> oneSuit;
        int[] rank;
        rank = new int[3];
        rank[1] = 0;
        rank[2] = 0;

        // ---------------------------------------------------
        // Straight Flush
        // ---------------------------------------------------

        for (int s = 0; s < 4; s ++){

            oneSuit = removeSuits(set, s);
            for (int i = oneSuit.size() - 5; i >= 0 ; i --){
                boolean straightFlush = true;
                for (int j = 1; j < 5; j ++){
                    if ((oneSuit.get(i + j).returnValue() - oneSuit.get(i + j - 1).returnValue()) != 1){
                        straightFlush = false;
                    }
                }
                if (straightFlush){
                    rank[0] = 9;
                    rank[1] = oneSuit.get(i).returnValue();
                    return rank;
                }
            }
        }


        // ---------------------------------------------------
        // Four of a Kind
        // ---------------------------------------------------
  
        for (int i = set.size() - 4; i >= 0; i --){
            boolean fourOfAKind = true;
            for (int j = 1; j < 4; j ++){
                if ((set.get(i + j).returnValue() - set.get(i + j - 1).returnValue()) != 0){
                    fourOfAKind = false;
                }
            }
            if (fourOfAKind){
                rank[0] = 8;
                rank[1] = set.get(i).returnValue();
                return rank;
            }
        }


        // ---------------------------------------------------
        // Full House
        // ---------------------------------------------------

        ArrayList<Card> fhSet = new ArrayList<Card>();
        for (Card each: set){
            fhSet.add(each);
        }

        boolean triple = false;
        for (int i = fhSet.size() - 3; i >= 0; i --){
            if ((fhSet.get(i).returnValue() == fhSet.get(i + 1).returnValue()) && (fhSet.get(i).returnValue() == fhSet.get(i + 2).returnValue())){
                rank[1] = fhSet.get(i).returnValue();
                fhSet.remove(i);
                fhSet.remove(i);
                fhSet.remove(i);
                triple = true;
                break;
            }
        }
        if (triple){
            for (int i = fhSet.size() - 2; i >= 0; i --){
                if ((fhSet.get(i + 1).returnValue() == fhSet.get(i).returnValue())){
                    rank[0] = 7;
                    rank[2] = fhSet.get(i).returnValue();
                    return rank;
                }
            }
        }


        // ---------------------------------------------------
        // Flush
        // ---------------------------------------------------

        for (int s = 0; s < 4; s ++){
            oneSuit = removeSuits(set, s);
            if (oneSuit.size() >= 5){
                rank[0] = 6;
                return rank;
            }
        }


        // ---------------------------------------------------
        // Straight
        // ---------------------------------------------------

        for (int i = set.size() - 5; i >= 0; i --){
            boolean straight = true;
            for (int j = 1; j < 5; j ++){
                if ((set.get(i + j).returnValue() - set.get(i + j - 1).returnValue()) != 1){
                    straight = false;
                }
            }
            if (straight){
                rank[0] = 5;
                rank[1] = set.get(i).returnValue();
                return rank;
            }
        }


        // ---------------------------------------------------
        // Three of a Kind
        // ---------------------------------------------------

        for (int i = set.size() - 3; i >= 0; i --){
            boolean threeOfAKind = true;
            for (int j = 1; j < 3; j ++){
                if ((set.get(i + j).returnValue() != set.get(i + j - 1).returnValue())){
                    threeOfAKind = false;
                }
            }
            if (threeOfAKind){
                rank[0] = 4;
                rank[1] = set.get(i).returnValue();
                return rank;
            }
        }

        // ---------------------------------------------------
        // Two Pair
        // ---------------------------------------------------

        ArrayList<Card> tpSet = new ArrayList<Card>();
        for (Card each: set){
            tpSet.add(each);
        }

        for (int i = tpSet.size() - 2; i >= 0; i --){
            if ((tpSet.get(i).returnValue() == tpSet.get(i + 1).returnValue())){
                rank[1] = tpSet.get(i).returnValue();
                tpSet.remove(i);
                tpSet.remove(i);
                break;
            }
        }

        for (int i = tpSet.size() - 2; i >= 0; i --){
            if ((tpSet.get(i + 1).returnValue() == tpSet.get(i).returnValue())){
                rank[0] = 3;
                rank[2] = tpSet.get(i).returnValue();
                return rank;
            }
        }

        // ---------------------------------------------------
        // Pair
        // ---------------------------------------------------

        for (int i = set.size() - 2; i >= 0; i --){
            if ((set.get(i + 1).returnValue() == set.get(i).returnValue())){
                rank[0] = 2;
                rank[1] = set.get(i).returnValue();
                return rank;
            }
        }



        rank[0] = 1;
        return rank;    
    }

    public ArrayList<Card> removeDuplicates(ArrayList<Card> set){
        ArrayList<Card> noDupes = new ArrayList<Card>();
        noDupes = set;
        for (int i = 0; i < noDupes.size() - 1; i ++){
            if (noDupes.get(i).returnValue() == noDupes.get(i + 1).returnValue()){
                noDupes.remove(i);
                i --;
            }
        }
        return noDupes;
    }

    public ArrayList<Card> removeSuits(ArrayList<Card> set, int s){
        ArrayList<Card> oneSuit = new ArrayList<Card>();
        for (Card each: set){
            oneSuit.add(each);
        }
        String suit;
        switch (s){
            case 0:
                suit = "hearts";
                break;
            case 1:
                suit = "clubs";
                break;
            case 2:
                suit = "spades";
                break;
            case 3:
                suit = "diamonds";
                break;
            default:
                suit = "";
                break;
        }

        for (int i = 0; i < oneSuit.size(); i ++){
            boolean rightSuit = oneSuit.get(i).returnSuit().equals(suit);
            rightSuit = !rightSuit;
            if (rightSuit){
                oneSuit.remove(i);
                i --;
            }
        }
        return oneSuit;
    }   

    public void placeBet(Player player, int amount) {
        if (player.bet(amount)) {
            pot +=amount;
            if (player.getCurrentBet() > highestBet) {
                highestBet = player.getCurrentBet();
            }
        } else {
            System.out.println(player + " can't afford that bet!");
        }

    }

    public void call(Player player) {
        int difference = highestBet - player.getCurrentBet();
        placeBet(player, difference);
        if (checkAllCalled()) {
            nextRound();
        }
        

    }

    public String raise(Player player, int amountRaised) {
        int difference = amountRaised - player.getCurrentBet();//adding on top of what was already bet
        if (difference < highestBet) {
            raisable = false;
            return "increase raise";
        }    
        else if (player.bet(difference)) {
            raisable = true;
            pot += difference;
            highestBet = player.getCurrentBet();
            return "";
        } else {
            raisable = false;
            return "decrease raise";
        }
    }

    public void fold(Player player) {
        player.fold();
        //check if 3 people have folded
        
        check3Players();
        if (checkAllCalled()) {
            nextRound();
        }

    }

    public Player getCurrentPlayer() {
        return players.get(playerTurn);
    }

    public boolean getRaisable() {
        return raisable;
    }

    public void addCard() {
        table.add(deck[deckIndex]);
        deckIndex++;
        
    }

    public void nextRound() {
        if (numRoundsSoFar == 0) {
            addCard();
            addCard();
            addCard();

        } 
        else if (numRoundsSoFar < 3){
            
            addCard();
            
        }

        numRoundsSoFar +=1;
        if (numRoundsSoFar == 3) {
            determineWinner();
        }
        
        for (Player p : players) {
            p.setInteracted(false);
        }



    }

    public boolean checkAllCalled() {

        int currentBet = -1; 
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i).hasFolded()) {
                continue; //sends it back to the next iteration of for loop
            }
            if (currentBet == -1) {
                currentBet = players.get(i).getCurrentBet();

            }
            //if the current bet is not the same as the current bet or the players haven't called yet, false
            //also if the first guy was the one that raised then all have called
            if ((players.get(i).getCurrentBet() != currentBet || players.get(i).getInteracted() == false)&&(players.get(i).hasFolded()==false)) {
                return false;
            }
        
        }
        
        return true;
    }

    public void check3Players() {
        int currentAlive = 4;
        for (int i = 0; i<players.size(); i++) {
            if (players.get(i).hasFolded()) {
                currentAlive--;
            }
        }
        if (currentAlive == 1) {
            endRound();
        }
    }

    public void endRound() {
        for (int i = 0; i < players.size(); i++) {
            if (!players.get(i).hasFolded()) {
                winnerIndex = i;
                players.get(i).giveChips(pot);
                break;//stops looping
            }
        }
        roundOver = true;
    }

    public boolean isRoundOver() { 
        return roundOver; 
    }
    public int getWinnerIndex() {
        return winnerIndex; 
    }
    public int getPot() {
        return pot; 
    }

    public void showCards() {
        cardsHidden = false;
    }

    public void hideCards() {
        cardsHidden = true;
    }

    public boolean checkif0() {
        for (Player player : players) {
            if (player.getCurrentChips() == 0) {
                return true;
            }

        }
        return false;
    }

    public void botAction() {
        Player bot = players.get(2); 
        ArrayList<Card> botCards = new ArrayList<Card>(bot.returnHand());
        botCards.addAll(table);
        
        int handStrength = returnRank(botCards)[0];
        
        if (handStrength >= 4) { // three of a kind or better
            raise(bot, bot.getCurrentBet() + highestBet);
            lastBotAction = "raise";
        } 
        else if ((handStrength >= 2 )) { // pair
            call(bot);
            lastBotAction = "call";
        } 
        else if (returnHigh(botCards)>10) {
            double num = Math.random();
            if (num>0.7) {
                if (Math.random() < 0.3) { // bluff
                    call(bot);
                    lastBotAction = "call";
                }
                else {
                     fold(bot);
                    lastBotAction = "fold";
                }
            }
            else if (num<=0.7) {
                call(bot);
                lastBotAction = "call";
            }
        }
        else {
            fold(bot);
            lastBotAction = "fold";
        }
    }

    public boolean isBot() {
        if (playerTurn == 2){
            return true;
        }
        return false;
    }

    public String getLastBotAction() {
        return lastBotAction;
    }

    public void drawNumber(Graphics g, int number, int centerX, int y) {
        String numStr = "" + number;
        int digitW = 28;
        int digitH = 35;
        int totalWidth = numStr.length() * digitW;
        int startX = centerX - totalWidth / 2;
        for (int i = 0; i < numStr.length(); i++) {
            int digit = numStr.charAt(i) - '0'; //u have to subtract 0(48 value) to get the real integer
            g.drawImage(numImages[digit], startX + i * digitW, y, digitW, digitH, null);
        }
    }
    public void determineWinner() {
		int bestRank = -1;
		winnerIndex = -1;
        int bestSecondary = -1;
        int bestTertiary = -1;
        int bestHigh = -1;


		for (int i = 0; i < players.size(); i++) {
			if (players.get(i).hasFolded()){
				continue;

			}
				

			ArrayList<Card> sevenCards = new ArrayList<Card>(players.get(i).returnHand());
			sevenCards.addAll(table);

		
            
            int[] rankArr = returnRank(sevenCards);
            int rank = rankArr[0];
            int secondary = rankArr[1];
            int tertiary = rankArr[2];
            int high = returnHigh(sevenCards);
            System.out.println("Player " + (i+1) + " rank: " + rank);
            
			if (rank > bestRank || (rank == bestRank && secondary > bestSecondary) || (rank == bestRank && secondary == bestSecondary && tertiary > bestTertiary ) || (rank == bestRank && secondary == bestSecondary && tertiary == bestTertiary && high > bestHigh)) { 
                bestRank = rank;
                bestSecondary = secondary;
                bestTertiary = tertiary;
                bestHigh = high;
                winnerIndex = i;
                winningHand = rankToString(rankArr);
			}
		}

		players.get(winnerIndex).giveChips(pot);
		roundOver = true;
	}
    public void revealAllCards() {
        cardsHidden = false;
        showAllHands = true; 
    }
    public void drawAllHands(Graphics g) {
        for(int i = 0; i < table.size(); i ++){
            table.get(i).drawMe(g, 305 + 80 * i, 50, 70, 85);
        }
        g.setColor(Color.WHITE);
        g.drawString(""+players.get(0).getCurrentChips(), 50, 430);
        g.drawString(""+players.get(1).getCurrentChips(), 290, 430);
        g.drawString(""+players.get(2).getCurrentChips(), 530, 430);
        g.drawString(""+players.get(3).getCurrentChips(), 770, 430);

        g.drawString("PLAYER 1 " , 50, 460);
        g.drawString("PLAYER 2", 290, 460);
        g.drawString("BOT", 530, 460);
        g.drawString("PLAYER 4", 770, 460);
        
        for (int p = 0; p < 4; p++) {
            for (int i = 0; i < players.get(p).returnHand().size(); i++) {
                players.get(p).returnHand().get(i).drawMe(g, 50 + p * 240 + i * 75, 470, 70, 85);
            }
            if (players.get(p).hasFolded()) {
                g.setColor(Color.RED);
                g.drawString("FOLDED", 50 + p * 240, 590);
            }

        }
    }
    public void reset() {
        table.clear();
        deckIndex = 0;
        pot = 0;
        highestBet = 0;
        numRoundsSoFar = 0;
        winnerIndex = -1;
        roundOver = false;
        showEmpty = false;
        bannerMessage = "";
        cardsHidden = true;
        playerTurn = 0;

        for (Player p : players) {
            p.reset();
        }

        shuffle();
        dealCards();

        for (int i = 0; i < players.size(); i++) {
            if (i == 0) {
                raise(players.get(i), 10);
            } else {
                call(players.get(i));
            }
            players.get(i).setInteracted(false);
        }
        raisable = false;
    }
    public String rankToString(int[] rankArr) {

        int rank = rankArr[0];
        int main = rankArr[1];
        int second = rankArr[2];

        if (rank == 9) {
            return "Straight Flush";
        }
        else if (rank == 8) {
            return "Four of a Kind (" + main + "s)";
        }
        else if (rank == 7) {
            return "Full House (" + main + "s over " + second + "s)";
        }
        else if (rank == 6) {
            return "Flush";
        }
        else if (rank == 5) {
            return "Straight";
        }
        else if (rank == 4) {
            return "Three of a Kind (" + main + "s)";
        }
        else if (rank == 3) {
            return "Two Pair (" + main + "s and " + second + "s)";
        }
        else if (rank == 2) {
            return "Pair of " + main + "s";
        }
        else {
            return "High Card";
        }
    }
    public String getWinningHand() {
        return winningHand;
    }

}



