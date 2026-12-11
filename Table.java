import java.awt.Graphics;
import java.awt.Color;
import java.util.ArrayList;
import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.image.BufferedImage;
import java.awt.event.KeyListener;
import java.awt.event.KeyEvent;
import java.net.URL;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.imageio.ImageIO;
import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;






public class Table extends JPanel implements ActionListener, KeyListener {
	

	private boolean startScreen;
	private boolean finalEndScreen;
	Font pokerFont;
	Font pokerFontSmall;
	int selected = 1;
	Font gameFont;
	Font gameFontSmall;
	private boolean revealCards = false;
	private String bannerMessage = "";
	private javax.swing.Timer bannerTimer;
	private JButton continueButton;
	private boolean rulesScreen = false;
	
    private HoldEm game;
	private JButton callButton;
	private JButton raiseButton;
	private JButton foldButton;
	private JButton startButton;
	private Font font;
	private JTextField raiseText;
	private BufferedImage image;
	private int opacity = 255;
	private boolean endScreen;
	Clip clip;
	Clip clip2;


	public Table() {
		playSound();
		setLayout(null);
		startScreen = true;

		try {
			pokerFont = Font.createFont(Font.TRUETYPE_FONT, new File("PokerFont.ttf"));
			pokerFont = pokerFont.deriveFont(65f); // size
			pokerFontSmall = Font.createFont(Font.TRUETYPE_FONT, new File("PokerFont.ttf"));
			pokerFontSmall = pokerFont.deriveFont(40f); // size
			gameFont = Font.createFont(Font.TRUETYPE_FONT, new File("upheavtt.ttf"));
			gameFont = gameFont.deriveFont(65f); // size
			gameFontSmall = Font.createFont(Font.TRUETYPE_FONT, new File("upheavtt.ttf"));
			gameFontSmall = gameFontSmall.deriveFont(40f); // size
		} 
		catch (Exception e) {
			pokerFont = new Font("Arial", Font.BOLD, 40); // fallback
			pokerFontSmall = new Font("Arial", Font.BOLD, 40); // fallback
		}
		addKeyListener(this);
		setFocusable(true);
		requestFocusInWindow();

		

		font = new Font("Arial", Font.BOLD, 100);


        game = new HoldEm();

		try {
            image = ImageIO.read(new File("StartScreen.png"));

        } catch (IOException e){
            e.printStackTrace();
        }


		/* 
		callButton = new JButton("Call");
    	callButton.setBounds(290, 485, 100, 30); 
        add( callButton ); 
        callButton.addActionListener( this );
		callButton.setVisible(false);

		raiseButton = new JButton("Raise");
    	raiseButton.setBounds(450, 485, 100, 30); 
        add( raiseButton );
        raiseButton.addActionListener( this );
		raiseButton.setVisible(false);

		foldButton = new JButton("Fold");
    	foldButton.setBounds(610, 485, 100, 30); 
        add( foldButton ); 
        foldButton.addActionListener( this );
		foldButton.setVisible(false);


		raiseText = new JTextField(50);
		raiseText.setBounds(450, 560, 100, 30); 
        add( raiseText );
        raiseText.addActionListener( this );
		raiseText.setVisible(false);

		*/
		continueButton = new JButton("CONTINUE");
		continueButton.setBounds(420, 360, 160, 40);
		continueButton.setFocusable(false);
		continueButton.addActionListener(this);
		continueButton.setVisible(false);

		add(continueButton);

		ImageIcon callIcon = new ImageIcon("call.png");
		ImageIcon callPressed = new ImageIcon("call_pressed.png");

		ImageIcon raiseIcon = new ImageIcon("raise.png");
		ImageIcon raisePressed = new ImageIcon("raise_pressed.png");

		ImageIcon foldIcon = new ImageIcon("fold.png");
		ImageIcon foldPressed = new ImageIcon("fold_pressed.png");

		callButton = new JButton(callIcon);
		callButton.setPressedIcon(callPressed);

		

		raiseButton = new JButton(raiseIcon);
		raiseButton.setPressedIcon(raisePressed);

		foldButton = new JButton(foldIcon);
		foldButton.setPressedIcon(foldPressed);
		//default stuff that makes it look ugle to false
		callButton.setBorderPainted(false);
		callButton.setContentAreaFilled(false);
		callButton.setFocusPainted(false);
		callButton.setOpaque(false);

		raiseButton.setBorderPainted(false);
		raiseButton.setContentAreaFilled(false);
		raiseButton.setFocusPainted(false);
		raiseButton.setOpaque(false);

		foldButton.setBorderPainted(false);
		foldButton.setContentAreaFilled(false);
		foldButton.setFocusPainted(false);
		foldButton.setOpaque(false);
		

		

		callButton.setBounds(265, 487, callIcon.getIconWidth(), callIcon.getIconHeight());
		raiseButton.setBounds(425, 485, raiseIcon.getIconWidth(), raiseIcon.getIconHeight());
		foldButton.setBounds(585, 485, foldIcon.getIconWidth(), foldIcon.getIconHeight());

		//so space doesn't affect it
		callButton.setFocusable(false);
		raiseButton.setFocusable(false);
		foldButton.setFocusable(false);


		add(callButton);
		add(raiseButton);
		add(foldButton);

		callButton.addActionListener(this);
		raiseButton.addActionListener(this);
		foldButton.addActionListener(this);

		callButton.setVisible(false);
		raiseButton.setVisible(false);
		foldButton.setVisible(false);


		raiseText = new JTextField(50);
		raiseText.setBounds(450, 560, 100, 30); 
		add( raiseText );
		raiseText.addActionListener( this );
		raiseText.setVisible(false);
		new Thread(() -> fadeIn()).start();//fade

	}


	
	public Dimension getPreferredSize() {
		//Sets the size of the panel
		return new Dimension(1000,600);
		
	}
	public void playSound() {


        try {
            URL url = this.getClass().getClassLoader().getResource("backgroundSong.wav");
            clip = AudioSystem.getClip();
            clip.open(AudioSystem.getAudioInputStream(url));
            clip.start();


        } catch (Exception exc) {
            exc.printStackTrace(System.out);
        }
    }

	public void playGameSound() {
		try {
            URL url = this.getClass().getClassLoader().getResource("gameSong.wav");
            clip2 = AudioSystem.getClip();
            clip2.open(AudioSystem.getAudioInputStream(url));
            clip2.start();
			clip2.loop(Clip.LOOP_CONTINUOUSLY);


        } catch (Exception exc) {
            exc.printStackTrace(System.out);
        }
	}



	public void paintComponent(Graphics g){
		super.paintComponent(g);
		if (startScreen){

			g.drawImage(image, 0, 0, 1000, 600, null);

			

			//choosing font
			Font instructionFont;
			Font startFont;
			Font creditFont;

			if (selected == 0) {
				instructionFont = pokerFont; // big
			} else {
				instructionFont = pokerFontSmall; // small
			}

			if (selected == 1) {
				startFont = pokerFont; // big
			} else {
				startFont = pokerFontSmall; // small
			}

			if (selected == 2) {
				creditFont = pokerFont; // big
			} else {
				creditFont = pokerFontSmall; // small
			}

			FontMetrics fmInstruction = g.getFontMetrics(instructionFont);
			FontMetrics fmStart = g.getFontMetrics(startFont);
			FontMetrics fmCredit = g.getFontMetrics(creditFont);
			

			int rulesCenterX = 200;
			int startCenterX = 500;
			int creditsCenterX = 800;


			g.setFont(instructionFont);
			g.setColor(Color.BLACK);
			g.drawString("RULES", rulesCenterX - fmInstruction.stringWidth("RULES")/2 + 5, 553); //centerX - the length/2 so its the start
			g.setColor(Color.WHITE);
			g.drawString("RULES", rulesCenterX - fmInstruction.stringWidth("RULES")/2, 550);

			g.setFont(startFont);
			g.setColor(Color.BLACK);
			g.drawString("START", startCenterX - fmStart.stringWidth("START")/2 + 5, 553);
			g.setColor(Color.WHITE);
			g.drawString("START", startCenterX - fmStart.stringWidth("START")/2, 550);

			g.setFont(creditFont);
			g.setColor(Color.BLACK);
			g.drawString("CREDITS", creditsCenterX - fmCredit.stringWidth("CREDITS")/2 + 5, 553);
			g.setColor(Color.WHITE);
			g.drawString("CREDITS", creditsCenterX - fmCredit.stringWidth("CREDITS")/2, 550);

			g.setColor(new Color(0,0,0,opacity));
			g.fillRect(0, 0, 1000, 600);
			


		} 
		else if (endScreen) {
			game.drawGame(g);
			FontMetrics fmSmall = g.getFontMetrics(gameFontSmall);
			

			g.setColor(new Color(0, 0, 0, 250));
    		g.fillRect(0, 0, 1000, 600);
			game.drawAllHands(g);


			
			

			String winMsg = "PLAYER " + (game.getWinnerIndex() + 1) + " WINS!";
			String potMsg = "POT: " + game.getPot() + " CHIPS";

			g.setFont(gameFontSmall);
			g.setColor(Color.WHITE);
			String handMsg = "Winning Hand: " + game.getWinningHand();
			g.drawString(handMsg, 500 - fmSmall.stringWidth(handMsg)/2, 350);
			g.setColor(Color.WHITE);
			g.drawString(potMsg, 500 - fmSmall.stringWidth(potMsg)/2, 300);

			g.setFont(gameFont);
			FontMetrics fm = g.getFontMetrics(gameFont);
			g.setColor(new Color(255, 215, 0)); // gold
			g.drawString(winMsg, 500 - fm.stringWidth(winMsg)/2, 250);



			

			
		}
		
		else{
        	game.drawGame(g);
		}
		if (rulesScreen) {
			g.setColor(Color.BLACK);
			g.fillRect(0, 0, 1000, 600);
			g.setFont(gameFontSmall);
			g.setColor(new Color(255, 215, 0));
			g.drawString("Each player gets 2 cards. 5 go on the table.", 50, 100);
			g.drawString("Best hand from your 2 + table cards wins.", 50, 150);
			g.drawString("CALL - match the highest bet to stay in.", 50, 200);
			g.drawString("RAISE - type amount then press RAISE.", 50, 250);
			g.drawString("FOLD - give up your hand.", 50, 300);
			g.drawString("SPACE - reveal your cards.", 50, 350);
			g.drawString("Hands: Straight Flush, Four of a Kind,", 50, 400);
			g.drawString("Full House, Flush, Straight, Three of a Kind,", 50, 450);
			g.drawString("Two Pair, Pair, High Card.", 50, 500);
			g.drawString("Press ESC to go back.", 50, 550);
			return;
		}
	
	}

    
	




	public void actionPerformed(ActionEvent e){

		if (e.getSource() == callButton && !game.isBot()){
			Player player = game.getCurrentPlayer();
			game.call(player);
			game.nextTurn();
			botTurn();
			checkRoundOver();
			repaint();
		}

		if (e.getSource() == foldButton && !game.isBot()){
			Player player = game.getCurrentPlayer();
			game.fold(player);
			game.nextTurn();
			botTurn();
			checkRoundOver();
			repaint();
		}

		if (e.getSource() == raiseButton && !game.isBot()){

			Player player = game.getCurrentPlayer();
			try {
				int raiseAmount = Integer.parseInt(raiseText.getText());
				String error = game.raise(player, player.getCurrentBet() + raiseAmount);

				if (!error.equals("")) {
					displayMessage(error);
				}
				else {
					game.nextTurn();
					botTurn();
				}
				
			} catch (NumberFormatException exception) {
				System.out.println("Put a number please");
				exception.printStackTrace();
			}
			requestFocusInWindow();
			repaint();
		}
		if (e.getSource() == continueButton) {

			game.reset(); 
			endScreen = false;  
			

			callButton.setVisible(true);
			raiseButton.setVisible(true);
			foldButton.setVisible(true);
			raiseText.setVisible(true);

			continueButton.setVisible(false);

			repaint();
		}





    }
	public void fadeIn(){

		while (opacity > 0){

			opacity -= 5;
			repaint();

			try{//pauses screen
				Thread.sleep(175);
			}
			catch(Exception e){

			}

		}

	}
	public void keyPressed(KeyEvent e) {
		System.out.println("Key pressed: " + e.getKeyCode());
		if (e.getKeyCode() == 39) {
			selected ++;
			if (selected >2) {
				selected = 0;
			}
			
		}
		if (e.getKeyCode() == 37) {
			selected --;
			if (selected <0) {
				selected = 2;
			}
		}
		repaint();

		if (e.getKeyCode() == KeyEvent.VK_ENTER) {
			if (selected == 0) {
				rulesScreen = true;

				//instructions
			} else if (selected == 1) {
				//start
				callButton.setVisible(true);
				raiseButton.setVisible(true);
				foldButton.setVisible(true);
				raiseText.setVisible(true);
				startScreen = false;
				if (clip != null) {
					clip.stop();
				}
				playGameSound();
				selected = -1;
				callButton.getModel().addChangeListener(ev -> 
					callButton.setLocation(265, callButton.getModel().isPressed() ? 490 : 487)
				); //checks if the button is being clicked and moves it down if it is

				raiseButton.getModel().addChangeListener(ev ->
					raiseButton.setLocation(425, raiseButton.getModel().isPressed() ? 490 : 485)
				);
				foldButton.getModel().addChangeListener(ev ->
					foldButton.setLocation(585, foldButton.getModel().isPressed() ? 490 : 485)
				);
				requestFocusInWindow();
				repaint();

			} else if (selected == 2) {
				// credits
			}
		}

		if (e.getKeyCode() == 80) {
			endScreen = true;
			
			callButton.setVisible(false);
			raiseButton.setVisible(false);
			foldButton.setVisible(false);
			raiseText.setVisible(false);
			continueButton.setVisible(true);
			repaint();
		}

		if (e.getKeyCode() == KeyEvent.VK_SPACE && !game.isBot()) {
			game.showCards();
			repaint();
		}

		if (rulesScreen && e.getKeyCode() == KeyEvent.VK_ESCAPE) {
			rulesScreen = false;
			repaint();
		}

	}

	public void keyReleased(KeyEvent e) {
		if (e.getKeyCode() == KeyEvent.VK_SPACE) {
			game.hideCards();
			repaint();
		}


	}

	public void keyTyped(KeyEvent e) {

	}

	private void checkRoundOver() {
		if (game.isRoundOver()) {
			endScreen = true;
			if (!game.checkif0()) {
				continueButton.setVisible(true);
				
			}
			callButton.setVisible(false);
			raiseButton.setVisible(false);
			foldButton.setVisible(false);
			raiseText.setVisible(false);
			
			repaint();
    	}
	}

	private void botTurn() {
		if (game.isBot()) {
			displayMessage("bot is thinking..."); 
			new Thread(() -> { //runs the gam eon different thread
				try {
					Thread.sleep(3000);
				} catch (InterruptedException ex) {} //after 3 secs
				SwingUtilities.invokeLater(() -> { //moves it back to main thread
					game.botAction();
					repaint();
					displayMessage("Bot chose to " + game.getLastBotAction());
					
					new javax.swing.Timer(3000, ev -> { //3 more seconds for displaying the message
						game.nextTurn();
						checkRoundOver(); //checks if round is over
						repaint();
					}) {{ setRepeats(false); start(); }}; //so the thread doesn't repeat
				});
			}).start();
		}
	}
	public void displayMessage(String msg) {
		game.bannerMessage = msg;          
		game.showEmpty = true;        
		repaint();                    
		
		if (bannerTimer != null) bannerTimer.stop();  // cancel any existing timer so things don't overlap
		
		bannerTimer = new javax.swing.Timer(3000, e -> {  //after 3 seconds
			game.bannerMessage = "";       
			game.showEmpty = false;   
			repaint();                
		});
		bannerTimer.setRepeats(false); //so it only fires once
		bannerTimer.start();        
	}


	

}
