import java.util.ArrayList;


public class Player{

    ArrayList<Card> hand;
    private int chips;
    private int currentBet;
    private boolean folded;
    private boolean interacted;

    public Player(){
        hand = new ArrayList<Card>();
        chips = 500;
        currentBet = 0;
        folded = false;
        interacted = false;

    }

    public int getCurrentChips() {
        return chips;

    }
    public void addCard(Card card){
        hand.add(card);
    }

    public ArrayList<Card> returnHand(){
        return hand;
    }

    public void takeChips(int taken){//takes chips from palyer
        chips -= taken;
    }

    public void giveChips(int given){//give chips to player
        chips += given;
    }

    public int getCurrentBet() {
        return currentBet;
    }



    public boolean hasFolded() {
        
        return folded;
    }


    public void fold() {
        folded = true;
        interacted = true;
    }

    public boolean bet(int amount) {
        if (amount > chips) {
            return false;
        }
        chips -= amount;
        currentBet+=amount;
        interacted = true;
        return true;
        

    }

    public void gainChips(int amount) {
        chips += amount;


    }

    public void reset() {
        currentBet = 0;
        folded = false;
        interacted = false;
        hand.clear();

    }

    public boolean getInteracted(){
        return interacted;
    }

    public void setInteracted(boolean bool) {
        interacted = bool;
    }

    


}