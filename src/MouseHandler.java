import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionListener;

public class MouseHandler extends MouseAdapter implements MouseMotionListener {
    private Point mouseClickedWindowPosition;
    private Point mouseMovedWindowPosition;
    private Point mouseDraggedWindowPosition;
    private int mouseClickedButton;
    private boolean mouseClicked=false;
    private int lastMouseClickedButton;
    private boolean mouseInWindow;

    /**
     * gets the mouse's clicked window position (mouse clicked no movement)
     * @return the point on the window where the mouse clicked
     */
    public Point getMouseClickedWindowPos() {
        return mouseClickedWindowPosition;
    }

    /**
     * gets the mouse's moving position
     * @return the continuous position of the mouse
     */
    public Point getMouseMovedWindowPosition(){
        return mouseMovedWindowPosition;
    }

    public Point getMouseDraggedWindowPosition(){return mouseDraggedWindowPosition; }

    /**
     * gets the button the mouse clicked
     * @return an integer depending on which button the mouse clicked
     */
    public int getMouseClickedButton(){
        if(mouseClickedButton==lastMouseClickedButton){
            mouseClickedButton=0;
        }
        lastMouseClickedButton=mouseClickedButton;
        return mouseClickedButton;
    }

    /**
     * if the mouse clicked or not
     * @return true if the mouse just clicked, false if it did not
     */
    public boolean getMouseClickedBoolean(){
        return mouseClicked;
    }

    /**
     * checks if the mouse is inside the window
     * @return true if mouse is inside window, else false
     */
    public boolean getMouseInWindow(){
        return mouseInWindow;
    }

    //has built in docs
    @Override
    public void mouseClicked(MouseEvent e) {
    }

    //has built in docs
    @Override
    public void mousePressed(MouseEvent e) {
        mouseClickedWindowPosition = new Point(e.getX(),e.getY());
        mouseClickedButton = e.getButton();
        mouseClicked=true;
    }

    //has built in docs
    @Override
    public void mouseReleased(MouseEvent e) {
        mouseClicked=false;
    }

    //has built in docs
    @Override
    public void mouseEntered(MouseEvent e) {
        mouseInWindow = true;
    }

    //has built in docs
    @Override
    public void mouseExited(MouseEvent e) {
        mouseInWindow = false;
    }

    //has built in docs
    @Override
    public void mouseMoved(MouseEvent e){
        mouseMovedWindowPosition = new Point(e.getX(),e.getY());
    }

    public void mouseDragged(MouseEvent e){
        mouseDraggedWindowPosition = new Point(e.getPoint());
    }


}
