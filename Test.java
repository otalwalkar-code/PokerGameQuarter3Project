import java.util.ArrayList;

public class Test{
  public static void main(String[] args){

    

    HoldEm hm = new HoldEm();

    ArrayList<Card> test = new ArrayList<Card>();
    /*
    test.add(new Card(9, "", "clubs"));
    test.add(new Card(9, "", "diamonds"));
    test.add(new Card(9, "", "diamonds"));
    test.add(new Card(10, "", "spades"));
    test.add(new Card(9, "", "diamonds"));
    test.add(new Card(3, "", "clubs"));
    test.add(new Card(13, "", "diamonds"));
    */
    test = hm.returnSevenCards();


    hm.sort(test);
    for (Card each: test){
        System.out.println(each);
    }
    
    for(int each: hm.returnRank(test)){
      System.out.println(each);
    }

    hm.dealCards();





      

  }

   
    
}















/* 


System.out.println(new File("cardImages/" + name + "_of_" + suit + ".png").getAbsolutePath());
*/
