import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Timer;
import java.util.TimerTask;

public class TestGame extends JPanel implements Runnable {
    private KeyHandler keyboardInstance = new KeyHandler();
    private MouseHandler mouseInstance  = new MouseHandler();
    private BufferedImage stuff;
    private Timer timer = new Timer();
    private int pressDelayMS = 100;
    private boolean canPress = true;

    private final int originalTileSize = 32;
    private final int scale = 3;

    private final int tileSize = originalTileSize * scale;
    private final int maxScreenCol = 9;
    private final int maxScreenRow = 9;
    private int screenWidth = tileSize * maxScreenCol;
    private int screenHeight = tileSize * maxScreenRow;
    private boolean gameOver = false;
    private Duration deltaTime = Duration.ZERO;

    private Point mouseMovedCoords = new Point(0, 0);
    private Point mouseDraggedCoords = new Point(0,0);
    private Point mouseClickedCoords = new Point(0,0);
    private Point mouseLastDraggedCoords = new Point(0,0);

    private boolean ranOnce = false;

    //3D shit lmao
    private WeakProjCamera weakCam;
    private Camera realCam;
    private int modelIndex = 0;
    private Model selectedModel, blenderCube, pomni, manModel;
    private double rotationX;
    private double rotationY;
    private double rotationZ;
    private Point3D offset = new Point3D(0,0,0);


    Thread gameThread;

    /**
     * An etch a sketch game, when instantiated, does not set up anything but the window itself
     */
    public TestGame() {
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        weakCam = new WeakProjCamera(new Dimension(screenWidth, screenHeight),10);
        realCam = new Camera(new Dimension(screenWidth, screenHeight),90);
        this.setDoubleBuffered(true);
        this.addKeyListener(keyboardInstance);
        this.addMouseListener(mouseInstance);
        this.addMouseMotionListener(mouseInstance);
        this.setFocusable(true);
        this.requestFocus(true);
        startGameThread();
    }

    private void getModels() {
        selectedModel = ObjLoader.load("res/models/blenderCube.obj");
        blenderCube = ObjLoader.load("res/models/blenderCube.obj");
        manModel = ObjLoader.load("res/models/mantest.obj");
        pomni = ObjLoader.load("res/models/pomni.obj");
    }

    /**
     * starts the game thread so the application can close and not keep running listeners and the like
     */
    private void startGameThread() {
        gameThread = new Thread(this);
        try {
            gameThread.start();
        } catch (IllegalArgumentException e) {
            System.out.println("\033[0;31m" + "Thread already started" + "\033[0m");
        }
    }

    /**
     * the gameloop,
     * while the gamethread is open (exe is open) runs updateGameLogicLoop() so we can update the panel's logic first, then the graphics after.
     */
    @Override
    public void run() {
        getModels();
        Instant beginTime = Instant.now();
        while (this.gameThread != null) {
            screenHeight = getSize().height;
            screenWidth = getSize().width;
            updateGameLogicLoop();

            repaint();
            deltaTime = Duration.between(beginTime,Instant.now());
        }
    }

    private void setUpScene(){
        selectedModel.translate(new Point3D(0,0,4));
    }

    /**
     * updates game logic,
     */

    private void updateGameLogicLoop() {
        if(!ranOnce){
            setUpScene();
            ranOnce=true;
        }
        updateMouseCoords();

        rotationX=0;
        rotationY=0;
        if ((keyboardInstance.isAKeyPressed() && canPress) || (keyboardInstance.getKeyCodePressedCount()>0 && canPress)) {
            canPress=false;
            double isW = keyboardInstance.isKeyAlreadyPressed('w')*0.1;
            double isS = keyboardInstance.isKeyAlreadyPressed('s')*0.1;
            double isA = keyboardInstance.isKeyAlreadyPressed('a')*0.1;
            double isD = keyboardInstance.isKeyAlreadyPressed('d')*0.1;
            double isX = keyboardInstance.isKeyAlreadyPressed('x')*0.1;
            double isC = keyboardInstance.isKeyAlreadyPressed('c')*0.1;

            double isLeftArrow = keyboardInstance.isKeyAlreadyPressed(37) ? 1 : 0;
            double isUpArrow = keyboardInstance.isKeyAlreadyPressed(38) ? 0.1 : 0;
            double isRightArrow = keyboardInstance.isKeyAlreadyPressed(39) ? 1 : 0;
            double isDownArrow = keyboardInstance.isKeyAlreadyPressed(40) ? 0.1 : 0;

            double isKeyPadLeftArrow = keyboardInstance.isKeyAlreadyPressed(100) ? 1 : 0;
            double isKeyPadUpArrow = keyboardInstance.isKeyAlreadyPressed(104) ? 1 : 0;
            double isKeyPadRightArrow = keyboardInstance.isKeyAlreadyPressed(102) ? 1 : 0;
            double isKeyPadDownArrow = keyboardInstance.isKeyAlreadyPressed(98) ? 1 : 0;
            double isKeyPadSeven = keyboardInstance.isKeyAlreadyPressed(103) ? 1 : 0;
            double isKeyPadNine = keyboardInstance.isKeyAlreadyPressed(105) ? 1 : 0;

            realCam.MoveCameraWithoutLookPoint(new Point3D((isKeyPadLeftArrow-isKeyPadRightArrow),(isKeyPadUpArrow-isKeyPadDownArrow),(isKeyPadSeven-isKeyPadNine)));



//            for (KeyEvent keyE: keyboardInstance.getCurrentKeysPressed()){
//                System.out.println(keyE.getKeyCode());
//            }
            int lastModelindex = modelIndex;
            modelIndex+= (int) isRightArrow;
            if(modelIndex>0){
                modelIndex-= (int) isLeftArrow;
            }

            if(lastModelindex!=modelIndex){
            switch(modelIndex){
                case 1:{
                    Point3D currentPos = selectedModel.getPosition();
                    selectedModel = pomni;
                    selectedModel.resetToOrigin();
                    selectedModel.translate(currentPos);
                    break;
                }
                case 2:{
                    Point3D currentPos = selectedModel.getPosition();
                    selectedModel = manModel;
                    selectedModel.resetToOrigin();
                    selectedModel.translate(currentPos);
                    break;
                }
                case 3:{
                    Point3D currentPos = selectedModel.getPosition();
                    selectedModel = blenderCube;
                    selectedModel.resetToOrigin();
                    selectedModel.translate(currentPos);
                    break;
                }
                default: {
                    modelIndex = 0;
                    break;
                }
            }
            }

            selectedModel.translate(new Point3D((isD-isA),(isS-isW),(isX-isC)));

            if(keyboardInstance.isKeyAlreadyPressed('q')==1){
                selectedModel.resetToOrigin();
            }

            timer.schedule(new TimerTask() {
                @Override
                public void run() {
                    canPress = true;
                }
            }, pressDelayMS);
        }

        if(mouseInstance.getMouseClickedBoolean() && !(mouseLastDraggedCoords.equals(mouseDraggedCoords))){
            rotationY = ((mouseClickedCoords.x-mouseDraggedCoords.x)*0.01);
            rotationX = ((mouseDraggedCoords.y-mouseClickedCoords.y)*0.01);
            mouseLastDraggedCoords=mouseDraggedCoords;
        }

        if(rotationX!=0){
            selectedModel.rotateX(rotationX);
        }
        if(rotationY!=0){
            selectedModel.rotateY(rotationY);
        }

    }

    private void updateMouseCoords(){
        if(mouseInstance.getMouseMovedWindowPosition()!=null && isMouseCoordInWindow(mouseInstance.getMouseMovedWindowPosition())){
            mouseMovedCoords = mouseInstance.getMouseMovedWindowPosition();
        }
        if(mouseInstance.getMouseDraggedWindowPosition()!=null && isMouseCoordInWindow(mouseInstance.getMouseDraggedWindowPosition())){
            mouseDraggedCoords = mouseInstance.getMouseDraggedWindowPosition();
        }
        if(mouseInstance.getMouseClickedWindowPos()!=null && isMouseCoordInWindow(mouseInstance.getMouseClickedWindowPos())){
            mouseClickedCoords = mouseInstance.getMouseClickedWindowPos();
        }
    }

    private boolean isMouseCoordInWindow(Point coords){
        if(coords.x<=screenWidth-1 && coords.x>=0 && coords.y<=screenHeight-1 && coords.y>=0){
            return true;
        }else{
            return false;
        }
    }


    //built in method
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        realCam.setWindowSize(this.getSize());

        renderModelVertices(g2,selectedModel);
        renderModelWireFrame(g2,selectedModel);

        g2.setColor(Color.black);
        Point3D origin = realCam.RealCameraProjection(new Point3D(0,0,0.000000000000000000000000000000000000001));
        Point originScreenCoord = new Point((int)(origin.getX()*(screenWidth/2.0) + (screenWidth/2.0)),(int)(origin.getY()*(screenHeight/2.0) + (screenHeight/2.0)));
        g2.drawOval(originScreenCoord.x-5,originScreenCoord.y-5,10,10);


    }


    private void renderModelVertices(Graphics2D g2,Model model){
        if(model==null){
            return;
        }
        int vertexCount = 0;
        for(Point3D vertex : model.getVertices()){
            Point toScreenPoint = vertexToScreenPoint(vertex);
            vertexCount++;
            if(toScreenPoint.getX()<=0){
                continue;
            }
            double totalCount = ((double) model.getVertices().length / 255);

            g2.setColor(new Color((int) (vertexCount/totalCount),0,0));
            g2.drawOval(toScreenPoint.x-5,toScreenPoint.y-5,10,10);
            //g2.drawString(("Point "+(vertexCount)),toScreenPoint.x+10,toScreenPoint.y+10);
        }
    }

    private void renderModelWireFrame(Graphics2D g2,Model model){
        if(model==null){
            return;
        }
        int faceCount = 0;
        Point3D[] modelVertices = model.getVertices();
        for (int[] face : model.getFaces()){
                int[] faceXPoints = new int[0];
                int[] faceYPoints = new int[0];
                int facePointsCount = 0;
                for(int vertexIndex : face){
                    if(((int) vertexToScreenPoint(modelVertices[vertexIndex]).getX())<=0 || ((int) vertexToScreenPoint(modelVertices[vertexIndex]).getY())<=0){
                        continue;
                    }
                    int[] faceXPointsCopy = new int[facePointsCount +1];
                    int[] faceYPointsCopy = new int[facePointsCount +1];
                    if(facePointsCount >0){
                        for (int triangleXPointIndex = 0; triangleXPointIndex < faceXPoints.length; triangleXPointIndex++) {
                            faceXPointsCopy[triangleXPointIndex] = faceXPoints[triangleXPointIndex];
                        }
                    }
                    if(facePointsCount>0){
                        for (int triangleYPointIndex = 0; triangleYPointIndex < faceYPoints.length; triangleYPointIndex++) {
                            faceYPointsCopy[triangleYPointIndex] = faceYPoints[triangleYPointIndex];
                        }
                    }
                    facePointsCount++;
                    faceXPointsCopy[faceXPoints.length] = (int) vertexToScreenPoint(modelVertices[vertexIndex]).getX();
                    faceYPointsCopy[faceYPoints.length] = (int) vertexToScreenPoint(modelVertices[vertexIndex]).getY();
                    faceXPoints = faceXPointsCopy;
                    faceYPoints = faceYPointsCopy;
                }
                g2.drawPolygon(faceXPoints,faceYPoints,faceXPoints.length);
            faceCount++;
        }
    }

    public Point vertexToScreenPoint(Point3D vertex){
        Point3D convertedPoint = realCam.RealCameraProjection(vertex);
        if((convertedPoint.getX()>1.5 || convertedPoint.getX()<-1.5) || (convertedPoint.getY()>1.5 || convertedPoint.getY()<-1.5) || (convertedPoint.getZ()>1.5 || convertedPoint.getZ()<-1.5) || (vertex.getZ()<realCam.getPosition().getZ())){
            return new Point(-1,-1);
        }
        if((convertedPoint.getX()*(screenWidth/2.0) + (screenWidth/2.0))==0 || (convertedPoint.getY()*(screenHeight/2.0) + (screenHeight/2.0))==0){
            return new Point(-1,-1);
        }
        Point toScreenPoint = new Point((int)(convertedPoint.getX()*(screenWidth/2.0) + (screenWidth/2.0)),(int)(convertedPoint.getY()*(screenWidth/2.0) + (screenWidth/2.0)));
        return toScreenPoint;
    }

}
