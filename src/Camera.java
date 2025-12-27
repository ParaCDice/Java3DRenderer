import java.awt.*;

public class Camera {

    private final MatrixMath matMath = new MatrixMath();
    private Point3D origin;
    private Point3D position;
    private Point3D lookPoint;
    private double fov;
    private Point3D upDir;
    private Dimension windowSize = new Dimension(0,0);
    private double widthToHeightRatio;
    private double near = 0.1;
    private double far = 100.0;


    public Camera(Dimension windowSize,double fov){
        setUpDir(new Point3D(0,1,0));
        setOrigin(new Point3D(0,0,0));
        setPosition(new Point3D(0,0,0));
        setFov(fov);
        setLookPoint(new Point3D(0,0,1));
        setWindowSize(windowSize);
    }

    public Camera(Dimension windowSize,double fov,Point3D origin, Point3D position){
        setUpDir(new Point3D(0,1,0));
        setOrigin(origin);
        setPosition(position);
        setFov(fov);
        setLookPoint(new Point3D(0,0,1));
        setWindowSize(windowSize);
    }

    public Camera(Dimension windowSize, double fov, Point3D origin, Point3D lookPoint,Point3D position){
        setUpDir(new Point3D(0,1,0));
        setOrigin(origin);
        setPosition(position);
        setFov(fov);
        setLookPoint(lookPoint);
        setWindowSize(windowSize);
    }

    private Point3D transformToViewSpace(Point3D pointToTransform){
        Point3D toCameraOrigin = new Point3D(-origin.getX(), -origin.getY(), -origin.getZ());
        Point3D shouldDir = new Point3D(matMath.subtractMat(lookPoint.toColMatrix(), toCameraOrigin.toColMatrix()));
        Point3D lookDir = shouldDir.getNormalized(); //n
        Point3D camerasUpDir = matMath.crossProduct(getUpDir(), lookDir).getNormalized(); //u
        Point3D newYAxis = matMath.crossProduct(lookDir,camerasUpDir); //v

        double[][] newThreeAxisCoords = {
                {camerasUpDir.getX(),camerasUpDir.getY(), camerasUpDir.getZ(),0},
                {newYAxis.getX(),newYAxis.getY(), newYAxis.getZ(),0},
                {lookDir.getX(),lookDir.getY(), lookDir.getZ(),0},
                {0,0,0,1}
        };

        return new Point3D(matMath.multiplyMat(newThreeAxisCoords,pointToTransform.toColMatrix()));
    }

    private Point3D projectToPerspective(Point3D point){
        double width = -2 *near*Math.tan(fov/2);
        double height = width/getWidthToHeightRatio();

        double[][] projectionMatrix = {
                {(2*near)/width,0,0,0},
                {0,(2*near)/height,0,0},
                {0,0,-(far+near)/(far-near),(-(2*far*near)/(far-near))},
                {0,0,-1,0}
        };

        double[][] almostEndResult = matMath.multiplyMat(projectionMatrix,point.toColMatrix());
        Point3D endResultPoint = new Point3D(almostEndResult);
        endResultPoint.normalizeBy(almostEndResult[3][0]);

        return  endResultPoint;
    }

    public Point3D RealCameraProjection(Point3D point){
        Point3D newpoint = new Point3D(point.getX()- position.getX(),point.getY()-position.getY(),point.getZ()-position.getZ());
        return projectToPerspective(transformToViewSpace(newpoint));
    }

    public void MovePositionWithLookPoint(Point3D point){

        double[][] translateMat = {
                {1, 0, 0, point.getX()},
                {0, 1, 0, point.getY()},
                {0, 0, 1, point.getZ()},
                {0, 0, 0, 1}
        };

        setPosition(new Point3D(matMath.multiplyMat(translateMat, getPosition().toColMatrix())));
        setLookPoint(getLookPoint().addByPoint3D(getPosition()));
    }

    public void MovePosition(Point3D point){
        double[][] translateMat = {
                {1, 0, 0, point.getX()},
                {0, 1, 0, point.getY()},
                {0, 0, 1, point.getZ()},
                {0, 0, 0, 1}
        };
        setPosition(new Point3D(matMath.multiplyMat(translateMat, getPosition().toColMatrix())));
    }

    public void MoveLookPoint(Point3D point){
        double[][] transformMat = {
                {1,0,0,point.getX()},
                {0,1,0,point.getY()},
                {0,0,1, point.getZ()},
                {0,0,0,1}
        };

        setLookPoint(new Point3D(matMath.multiplyMat(transformMat, getLookPoint().toColMatrix())));
    }

    public Point3D getOrigin() {
        return origin;
    }

    public void setOrigin(Point3D origin) {
        this.origin = origin;
    }

    public Point3D getPosition() {
        return position;
    }

    public void setPosition(Point3D position) {
        this.position = position;
    }

    public Point3D getLookPoint() {
        return lookPoint;
    }

    public void setLookPoint(Point3D lookPoint) {
        this.lookPoint = lookPoint;
    }

    public double getFov() {
        return fov;
    }

    public void setFov(double fov) {
        this.fov = fov;
    }

    public double getNear() {
        return near;
    }

    public void setNear(double near) {
        this.near = near;
    }

    public double getFar() {
        return far;
    }

    public void setFar(double far) {
        this.far = far;
    }

    public Dimension getWindowSize() {
        return windowSize;
    }

    public void setWindowSize(Dimension windowSize) {
        this.windowSize = windowSize;
        setWidthToHeightRatio(getWindowSize().getWidth()/ getWindowSize().getHeight());
    }

    public double getWidthToHeightRatio() {
        return widthToHeightRatio;
    }

    private void setWidthToHeightRatio(double widthToHeightRatio) {
        this.widthToHeightRatio = widthToHeightRatio;
    }

    public Point3D getUpDir() {
        return upDir;
    }

    public void setUpDir(Point3D upDir) {
        this.upDir = upDir;
    }
}
