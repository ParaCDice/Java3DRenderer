import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.font.FontRenderContext;

public class Menu {

    private final JFrame window = new JFrame();
    //keyboardListener is for ease of access, if someone accidentally clicks ultimate tic-tac-toe, they can get back to the main menu.
    private final KeyListener keyboardListener = new KeyListener() {
        @Override
        public void keyTyped(KeyEvent e){}
        @Override
        public void keyPressed(KeyEvent e) {
            if(e.getKeyCode()==27){
                switchBackToMenu();
            }
        }
        @Override
        public void keyReleased(KeyEvent e){}
    };
    //Also for ease of access, if somebody wants to close the window without using the X button in the top right, they can just press the Escape key.


    public void run(){
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setResizable(false);
        window.setTitle("Main Menu");
        int displayWidth = window.getGraphicsConfiguration().getBounds().width;
        int displayHeight = window.getGraphicsConfiguration().getBounds().height;
        window.setPreferredSize(new Dimension((displayWidth/3),(displayHeight/2)));
        int windowWidth = (int) window.getPreferredSize().getWidth();
        int windowHeight = (int) window.getPreferredSize().getHeight();
        window.setFocusable(true);
        window.requestFocus();
        window.addKeyListener(keyboardListener);

        JButton game1Button = new JButton("test");
        game1Button.setBounds((windowWidth/2)-50,windowHeight/2,100,40);
        game1Button.addActionListener(_ -> {
            switchToGameOne();
            window.removeKeyListener(keyboardListener);
        });
        window.add(game1Button);


        JButton game2Button = new JButton("Exit");
        game2Button.setBounds((windowWidth/2)-50,(windowHeight/8)*5,100,40);
        game2Button.addActionListener(_ -> System.exit(0));
        window.add(game2Button);

        JLabel title = getJLabel(windowWidth, windowHeight);
        window.add(title);

        JPanel backGround = new JPanel();
        backGround.setBackground(new Color(150, 150, 150, 178));
        window.add(backGround);

        window.pack();

        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    private JLabel getJLabel(int windowWidth, int windowHeight) {
        JLabel title = new JLabel("3d Renderer ?");
        title.setFont(new Font("ComicSans",Font.BOLD,50));
        FontRenderContext titleFRC = title.getFontMetrics(title.getFont()).getFontRenderContext();
        int titleCenterX = (int) title.getFont().getStringBounds(title.getText(),titleFRC).getCenterX();
        int titleWidth = (int) title.getFont().getStringBounds(title.getText(),titleFRC).getWidth();
        int titleHeight = (int) title.getFont().getStringBounds(title.getText(),titleFRC).getHeight();
        title.setBounds((windowWidth /2)-titleCenterX,((windowHeight /6)),titleWidth,titleHeight);
        return title;
    }

    /**
     * switches the main window back over to the main menu
     */
    private void switchBackToMenu(){
        for(Component comp : window.getContentPane().getComponents()){
            window.remove(comp);
        }
        this.run();
        window.pack();
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    /**
     * switches the window to game 1
     */
    private void switchToGameOne(){
        TestGame game = new TestGame();
        for(Component comp : window.getContentPane().getComponents()){
            window.remove(comp);
        }
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setResizable(true);
        window.setTitle("Ultimate Tic Tac Toe");
        window.setPreferredSize(new Dimension(game.getPreferredSize().width+16,game.getPreferredSize().height+39));
        window.add(game);
        game.setFocusable(true);
        game.requestFocus();

        window.pack();

        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }
}
