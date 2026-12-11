import java.awt.Graphics;
import java.awt.Color;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;





public class Card {

    private int value;
    private String name;
    private String suit;
    private BufferedImage image;
    private Font font;

    public Card(int value, String name, String suit){

        this.value = value;
        this.name = name;
        this.suit = suit;
        this.font = new Font("Arial", Font.BOLD, 50);

        try {
            File f;
            if (value <=10 || value == 14){
                f = new File("PNG-cards-1.3/" + name + "_of_" + suit + ".png");
            } else {
                f = new File("PNG-cards-1.3/" + name + "_of_" + suit + "2.png");
            }
            image = ImageIO.read(f);

        } catch (IOException e){
            e.printStackTrace();
        }



    }

    public void drawMe(Graphics g, int x, int y, int w, int h){
        if (image != null) {
            g.drawImage(image, x, y, w, h, null);
        } else {
            // fallback: draw a rectangle with text
            g.setColor(Color.WHITE);
            g.fillRect(x, y, 60, 90);
            g.setColor(Color.BLACK);
            g.drawRect(x, y, 60, 90);
            g.setFont(font);
            g.drawString(name.substring(0,1).toUpperCase(), x + 20, y + 50);
        }

    }

    public int returnValue(){
        return value;
    }

    public String returnSuit(){
        return suit;
    }

    public String toString(){
        return "V:" + value + " N:" +  name + " S:" + suit;
    }


}









