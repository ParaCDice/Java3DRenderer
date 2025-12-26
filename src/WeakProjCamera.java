import java.awt.*;
import java.awt.geom.Point2D;

public class WeakProjCamera {

    private MatrixMath matMath = new MatrixMath();
    private float focalLength;
    private Dimension windowSize = new Dimension(0,0);

    public WeakProjCamera(Dimension windowSize,float focalLength){
        this.windowSize = windowSize;
        this.focalLength = focalLength;
    }

    public Point weakLazyProjection(Point3D point){
        if(windowSize.width<=0){
            return new Point(0,0);
        }
        int pointx = (int) (windowSize.getWidth()/2 + (focalLength* point.getX())/(focalLength+point.getZ())*100);
        int pointy = (int) (windowSize.getHeight()/2 + (focalLength* point.getY())/(focalLength+point.getZ())*100);
        return new Point(
                pointx,
                pointy
        );
    }

    public void setFocalLength(float focalLength) {
        this.focalLength = focalLength;
    }

    public float getFocalLength(){
        return focalLength;
    }
}
