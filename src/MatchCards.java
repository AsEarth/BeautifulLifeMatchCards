import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import javax.swing.*;

public class MatchCards {
   class Card {
    String cardName;
    ImageIcon cardImageIcon;

    Card(String cardName, ImageIcon cardImageIcon) {
        this.cardName = cardName;
        this.cardImageIcon = cardImageIcon;
    }

    public String toString() {
        return cardName;
    }
   }

   String[] cardList = {   // img card name
    "angel",
    "balloon",
    "car",
    "care",
    "fire",
    "freedom",
    "future",
    "good",
    "happy",
    "heart",
    "joyful",
    "like",
    "love",
    "music",
    "run",
    "sound",
    "sun",
    "who"
   };

   public String[] getCardList() {
    return cardList;
}

   public void setCardList(String[] cardList) {
    this.cardList = cardList;
   }
   int rows = 6;
   int columns = 6;
   int cardWidth = 90;
   int cardHeight = 120;

   ArrayList<Card> cardSet;         // create a deck of cards with card name & card img icon
   ImageIcon cardBackImageIcon; 

   int boardWidth = columns * cardWidth;   // 6*120 = 720px
   int boardHeight = rows * cardHeight;   // 6*90 = 540px

   JFrame frame = new JFrame("Beautiful Life Match Cards");
   JLabel textLabel = new JLabel();
   JLabel timerLabel = new JLabel("Time: 0s");
   JLabel scoreLabel = new JLabel("Score: 0");
   JPanel textPanel = new JPanel();
   JPanel boardPanel = new JPanel();
   JPanel restartGamePanel = new JPanel();
   JButton restartButton = new JButton();

   int errorCount = 0;
   ArrayList<JButton> board;
   Timer hideCardTimer;
   boolean gameReady = false;
   JButton card1Selected;
   JButton card2Selected;

   int seconds = 0;
   int score = 0;

    MatchCards() {
       setupCards();
       shuffleCards();

       // frame.setVisible(true);
       frame.setLayout(new BorderLayout());
       frame.setSize(boardWidth, boardHeight);
       frame.setLocationRelativeTo(null);
       frame.setResizable(false);
       frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

       textLabel.setFont(new Font("Arial", Font.PLAIN, 12));
       textLabel.setHorizontalAlignment(JLabel.LEFT);
       textLabel.setText("Errors: " + Integer.toString(errorCount));
       textLabel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));

       timerLabel.setFont(new Font("Arial", Font.PLAIN, 12));
       timerLabel.setHorizontalAlignment(JLabel.RIGHT);
       timerLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 20));

       scoreLabel.setFont(new Font("Arial", Font.PLAIN, 12));
       scoreLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 20));

       textPanel.setPreferredSize(new Dimension(boardWidth, 48));
       textPanel.setLayout(new BorderLayout());

       textPanel.setLayout(new GridLayout(1, 5, 10, 0));
       textPanel.add(textLabel);
       JLabel separator1 = new JLabel("|"); separator1.setFont(new Font("Arial", Font.PLAIN, 12));
       textPanel.add(separator1);
       textPanel.add(scoreLabel);
       JLabel separator2 = new JLabel("|"); separator2.setFont(new Font("Arial", Font.PLAIN, 12));
       textPanel.add(separator2);
       textPanel.add(timerLabel);
       frame.add(textPanel, BorderLayout.NORTH);

       // card game board
       board = new ArrayList<JButton>();
       boardPanel.setLayout(new GridLayout(rows, columns));
       for (int i = 0; i < cardSet.size(); i++) {
           JButton tile = new JButton();
           tile.setPreferredSize(new Dimension(cardWidth, cardHeight));
           tile.setOpaque(true);
           tile.setIcon(cardSet.get(i).cardImageIcon);
           tile.setFocusable(false);
           tile.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!gameReady) {
                    return;
                }
                JButton tile = (JButton) e.getSource();
                if (tile.getIcon() == cardBackImageIcon) {
                    if (card1Selected == null) {
                        card1Selected = tile;
                        int index = board.indexOf(card1Selected);
                        card1Selected.setIcon(cardSet.get(index).cardImageIcon);
                    }
                    else if (card2Selected == null) {
                        card2Selected = tile;
                        int index = board.indexOf(card2Selected);
                        card2Selected.setIcon(cardSet.get(index).cardImageIcon);

                        if (card1Selected.getIcon() != card2Selected.getIcon()) {
                            errorCount += 1;
                            score -= 30;
                            if (score < 0) score = 0;
                            scoreLabel.setText("Score: " + score);
                             
                            textLabel.setText("Errors " + Integer.toString(errorCount));
                            hideCardTimer.start();
                        }
                        else {
                            score += 120;
                            scoreLabel.setText("Score: " + score);

                            card1Selected = null;
                            card2Selected = null;

                            if (isGameCompleted()) {
                                JOptionPane.showMessageDialog(frame, "Congratulation! Final Score: " + score, "Completed", JOptionPane.INFORMATION_MESSAGE);
                            }
                        }
                    }
                }
            }
           });
           board.add(tile);
           boardPanel.add(tile);
       }
       frame.add(boardPanel);

       // restart gmae button
       restartButton.setFont(new Font("Arial", Font.PLAIN, 18));
       restartButton.setText("Restart Game");
       restartButton.setPreferredSize(new Dimension(boardWidth, 36));
       restartButton.setFocusable(false);
       restartButton.setEnabled(false);
       restartButton.addActionListener(new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (!gameReady) {
                return;
            }

            gameReady = false;
            restartButton.setEnabled(false);
            card1Selected = null;
            card2Selected = null;
            shuffleCards();

            // Re assign buttons with new cards
            for (int i = 0; i < board.size(); i++) {
                board.get(i).setIcon(cardSet.get(i).cardImageIcon);
            }
           
            errorCount = 0;
            textLabel.setText("Errors: " + Integer.toString(errorCount));

            seconds = 0;
            timerLabel.setText("Time: 0s");

            hideCardTimer.start();
            }
       });
       restartGamePanel.add(restartButton);
       frame.add(restartGamePanel, BorderLayout.SOUTH);

       frame.pack();
       frame.setVisible(true);

       // start game
       hideCardTimer = new Timer(1200, new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            hideCards();
        }
       });
       hideCardTimer.setRepeats(false);
       hideCardTimer.start();

       // count timer
       Timer gameTimer = new Timer(1000, new ActionListener() {
       @Override
       public void actionPerformed(ActionEvent e) {
           seconds++;
           timerLabel.setText("Time: " + seconds + "s");
    }
});
gameTimer.start();
    }

    void setupCards() {
        cardSet = new ArrayList<Card>();
        for (String cardName : cardList) {
            // load card image
            Image cardImg = new ImageIcon(getClass().getResource("./img/" + cardName + ".jpg")).getImage();
            ImageIcon cardImageIcon = new ImageIcon(cardImg.getScaledInstance(cardWidth, cardHeight, java.awt.Image.SCALE_SMOOTH));

            // create card object and add to cardset
            Card card = new Card(cardName, cardImageIcon);
            cardSet.add(card);
        }
        cardSet.addAll(cardSet);

        // load the back card image
        Image cardBackImg = new ImageIcon(getClass().getResource("./img/back.jpg")).getImage();
        cardBackImageIcon = new ImageIcon(cardBackImg.getScaledInstance(cardWidth, cardHeight, java.awt.Image.SCALE_SMOOTH));
    }

    void shuffleCards() {
        System.out.println(cardSet);
        // shuffle
        for (int i = 0; i < cardSet.size(); i++) {
            int j = (int) (Math.random() * cardSet.size());   // get random index
            // swap
            Card temp = cardSet.get(i);
            cardSet.set(i, cardSet.get(j));
            cardSet.set(j, temp);
        }
        System.out.println(cardSet);
    }
    void hideCards() {
        if (gameReady && card1Selected != null && card2Selected != null) {
            card1Selected.setIcon(cardBackImageIcon);
            card1Selected = null;
            card2Selected.setIcon(cardBackImageIcon);
            card2Selected = null;
        }
        else {
            for (int i = 0; i < board.size(); i++) {
                board.get(i).setIcon(cardBackImageIcon);
            }
            gameReady = true;
            restartButton.setEnabled(true);
        }
    }
    boolean isGameCompleted() {
        for (JButton btn : board) {
            if (btn.getIcon() == cardBackImageIcon) {
                return false;
            }
        }
        return true;
    }
}
