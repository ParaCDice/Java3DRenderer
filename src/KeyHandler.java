import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class KeyHandler extends KeyAdapter implements KeyListener {

    private KeyEvent[] keyEventsBeingPressed = new KeyEvent[0];
    private int keysBeingPressedCount;
    private boolean isAKeyBeingPressed;

    /**
     * gets the status of the boolean isKeyPressed, which is changed by the methods "keyPressed" and "keyReleased"
     * @return returns isKeyPressed
     */
    public boolean isAKeyPressed() {
        return isAKeyBeingPressed;
    }

    /**
     * gets the keyCodesCurrentPressed, a char[] that contains every key that is pressed down's char.
     * @return returns keyCodesCurrentPressed
     */
    public KeyEvent[] getCurrentKeysPressed(){
        return keyEventsBeingPressed;
    }

    /**
     * simple method that returns keyCodesCurrentPressedCount
     * @return the current count of how many keys are being pressed down as an Integer
     */
    public int getKeyCodePressedCount(){
        return keysBeingPressedCount;
    }

    /**
     * Invoked when a key has been typed.
     * This event occurs when a key press is followed by a release. *IS NOT "USED" ANYWHERE INSIDE STUDENT-CREATED (my) FILES
     */
    public void keyTyped(KeyEvent e) {

    }



    /**
     * Invoked when a key has been pressed. *IS NOT "USED" ANYWHERE INSIDE STUDENT-CREATED (my) FILES
     */
    public void keyPressed(KeyEvent e) {
        isAKeyBeingPressed = true;
        if (!isKeyAlreadyPressed(e)) {
            KeyEvent[] keyEventsPressedCopy = new KeyEvent[keysBeingPressedCount + 1];
            if (keysBeingPressedCount > 0) {
                for (int keyCodesCurrentPressedIndex = 0; keyCodesCurrentPressedIndex < keyEventsBeingPressed.length; keyCodesCurrentPressedIndex++) {
                    keyEventsPressedCopy[keyCodesCurrentPressedIndex] = keyEventsBeingPressed[keyCodesCurrentPressedIndex];
                }
            }
            keysBeingPressedCount++;
            keyEventsPressedCopy[keyEventsBeingPressed.length] = e;
            keyEventsBeingPressed = keyEventsPressedCopy;
        }
    }

    /**
     * Invoked when a key has been released. *IS NOT "USED" ANYWHERE INSIDE STUDENT-CREATED (my) FILES
     */
    public void keyReleased(KeyEvent e) {
        isAKeyBeingPressed = false;
        if (isKeyAlreadyPressed(e)  && keysBeingPressedCount > 0) {
            KeyEvent[] keyEventsPressedCopy = new KeyEvent[keysBeingPressedCount - 1];
            int removeKeyIndex = findKeyIndex(e);

            for(int arrayIndex = 0, copyArrayIndex = 0; arrayIndex < keyEventsBeingPressed.length || copyArrayIndex < keyEventsPressedCopy.length; arrayIndex++){
                if(arrayIndex==removeKeyIndex){
                    continue;
                }
                keyEventsPressedCopy[copyArrayIndex] = keyEventsBeingPressed[arrayIndex];
                copyArrayIndex++;
            }
            keysBeingPressedCount--;
            keyEventsBeingPressed = keyEventsPressedCopy;
        }
    }

    /**
     * Checks if the char in @param is inside keyCodesCurrentPressed
     * @param e the KeyEvent to find out about
     * @return true if char is inside keyCodesCurrentPressed, else false.
     */
    public boolean isKeyAlreadyPressed(KeyEvent e) {
        if (findKeyIndex(e) == -1) {
            return false;
        }else{
            return true;
        }
    }

    public int isKeyAlreadyPressed(char c){
        if (findKeyIndexByChar(c) == -1) {
            return 0;
        }else{
            return 1;
        }
    }

    public boolean isKeyAlreadyPressed(int code){
        if (findKeyIndexByCode(code) == -1) {
            return false;
        }else{
            return true;
        }
    }

    /**
     * tries to find the char specified in @param in keyCodesCurrentPressed
     * @param e the KeyEvent to find
     * @return the index of the found char, unless it's not found, in which case returns -1
     */
    private int findKeyIndex(KeyEvent e) {
        for (int keysPressedIndex = 0; keysPressedIndex < keyEventsBeingPressed.length; keysPressedIndex++) {
            if (keyEventsBeingPressed[keysPressedIndex].getKeyCode() == e.getKeyCode()) {
                return keysPressedIndex;
            }
        }
        return -1;
    }

    private int findKeyIndexByChar(char c){
        for (int keysPressedIndex = 0; keysPressedIndex < keyEventsBeingPressed.length; keysPressedIndex++) {
            if (keyEventsBeingPressed[keysPressedIndex].getKeyChar() == c) {
                return keysPressedIndex;
            }
        }
        return -1;
    }

    private int findKeyIndexByCode(int code){
        for (int keysPressedIndex = 0; keysPressedIndex < keyEventsBeingPressed.length; keysPressedIndex++) {
            if (keyEventsBeingPressed[keysPressedIndex].getKeyCode() == code) {
                return keysPressedIndex;
            }
        }
        return -1;
    }
}
