import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.time.Duration;
import java.time.Instant;
import java.util.Timer;
import java.util.TimerTask;

public class TestGame extends JPanel implements Runnable {
    private final KeyHandler keyboardInstance = new KeyHandler();
    private final MouseHandler mouseInstance  = new MouseHandler();
    private BufferedImage stuff;
    private final Timer timer = new Timer();
    private int frameCount = 1;
    private boolean canPress = true;

    private final int originalTileSize = 32;
    private final int scale = 3;

    private final int tileSize = originalTileSize * scale;
    private final int maxScreenCol = 9;
    private final int maxScreenRow = 9;
    private int screenWidth = tileSize * maxScreenCol;
    private int screenHeight = tileSize * maxScreenRow;
    private Duration deltaTime = Duration.ZERO;

    private Point mouseMovedCoords = new Point(0, 0);
    private Point mouseDraggedCoords = new Point(0,0);
    private Point mouseClickedCoords = new Point(0,0);
    private Point mouseLastDraggedCoords = new Point(0,0);

    private boolean ranOnce = false;

    //3D shit lmao
    private WeakProjCamera weakCam;
    private MatrixMath matrixMath = new MatrixMath();
    private Camera realCam;
    private int modelIndex = 0;
    private Model selectedModel, blenderCube, pomni, manModel;
    private double rotationX;
    private double rotationY;
    private double rotationZ;
    private Point3D offset = new Point3D(0,0,0);
    double fps = 0;
    private long lastTime = 0;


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
            selectedModel = manModel;
            selectedModel.rotateX(-90);
            selectedModel.rotateY(180);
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

            double isLeftArrow = keyboardInstance.isKeyAlreadyPressed(37) ? 0.2 : 0;
            double isUpArrow = keyboardInstance.isKeyAlreadyPressed(38) ? 0.2 : 0;
            double isRightArrow = keyboardInstance.isKeyAlreadyPressed(39) ? 0.2 : 0;
            double isDownArrow = keyboardInstance.isKeyAlreadyPressed(40) ? 0.2 : 0;

            double isKeyPadLeftArrow = keyboardInstance.isKeyAlreadyPressed(100) ? 1 : 0;
            double isKeyPadUpArrow = keyboardInstance.isKeyAlreadyPressed(104) ? 1 : 0;
            double isKeyPadRightArrow = keyboardInstance.isKeyAlreadyPressed(102) ? 1 : 0;
            double isKeyPadDownArrow = keyboardInstance.isKeyAlreadyPressed(98) ? 1 : 0;
            double isKeyPadSeven = keyboardInstance.isKeyAlreadyPressed(103) ? 1 : 0;
            double isKeyPadNine = keyboardInstance.isKeyAlreadyPressed(105) ? 1 : 0;

            realCam.MovePosition(new Point3D((isKeyPadRightArrow-isKeyPadLeftArrow),(isKeyPadDownArrow-isKeyPadUpArrow),(isKeyPadNine-isKeyPadSeven)));
            System.out.println("cam pos: "+realCam.getPosition());
            realCam.MoveLookPoint(new Point3D((isRightArrow-isLeftArrow),(isDownArrow-isUpArrow),0));
            System.out.println("look pos: "+realCam.getLookPoint());



//            for (KeyEvent keyE: keyboardInstance.getCurrentKeysPressed()){
//                System.out.println(keyE.getKeyCode());
//            }

            selectedModel.translate(new Point3D((isD-isA),(isS-isW),(isX-isC)));

            if(keyboardInstance.isKeyAlreadyPressed('q')==1){
                selectedModel.resetToOrigin();
            }

            if(keyboardInstance.isKeyAlreadyPressed('r')==1){
                realCam.setPosition(realCam.getOrigin());
            }

            int pressDelayMS = 100;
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
        return coords.x <= screenWidth - 1 && coords.x >= 0 && coords.y <= screenHeight - 1 && coords.y >= 0;
    }


    //built in method
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(Color.black);
        realCam.setWindowSize(this.getSize());

        renderModelVertices(g2,selectedModel);
        //renderModelWireFrame(g2,selectedModel);

        g2.setColor(Color.black);
        renderPoint(g2,new Point3D(0,0,0.0001));
        g2.setColor(Color.blue);
        renderPoint(g2,realCam.getLookPoint());
        g2.setColor(Color.cyan);
        renderPoint(g2,realCam.getLookPoint().addByPoint3D(realCam.getPosition()));



        fps = ((double) 1/(deltaTime.getNano()-lastTime))*1000000000;
        fps = matrixMath.roundNumTo(fps,0);
        g2.setColor(new Color(0,0,0));
        g2.drawString("FPS: "+fps,10,10);
        lastTime = deltaTime.getNano();
    }

    private void renderPoint(Graphics2D g2, Point3D point){
        Point screenPoint = vertexToScreenPoint(point);
        g2.drawOval(screenPoint.x-5,screenPoint.y-5,10,10);
    }


    private void renderModelVertices(Graphics2D g2,Model model){
        if(model==null){
            return;
        }
        int vertexCount = 0;
        for(Point3D vertex : model.getVertices()){
            Point3D translatedVertex = vertex.addByPoint3D(model.getPosition());
            Point toScreenPoint = vertexToScreenPoint(translatedVertex);
            double totalCount = ((double) model.getVertices().length / 255);
            vertexCount++;
            g2.setColor(new Color((int) (vertexCount/totalCount),0,0));
            if(toScreenPoint.getX()<=0){
                continue;
            }
            g2.drawOval(toScreenPoint.x-(10 /2),toScreenPoint.y-(10 /2), 10, 10);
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
                    Point3D translatedVertex = modelVertices[vertexIndex].addByPoint3D(model.getPosition());
                    Point screenPoint = vertexToScreenPoint(translatedVertex);
                    if(((int) screenPoint.getX())<=0 || ((int) screenPoint.getY())<=0){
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
                    faceXPointsCopy[faceXPoints.length] = (int) screenPoint.getX();
                    faceYPointsCopy[faceYPoints.length] = (int) screenPoint.getY();
                    faceXPoints = faceXPointsCopy;
                    faceYPoints = faceYPointsCopy;
                }
                g2.drawPolygon(faceXPoints,faceYPoints,faceXPoints.length);
            faceCount++;
        }
    }

    public Point vertexToScreenPoint(Point3D vertex){
        Point3D convertedPoint = realCam.RealCameraProjection(vertex);
        if((vertex.getZ()<realCam.getPosition().getZ())){
            System.out.println("huh");
        }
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
