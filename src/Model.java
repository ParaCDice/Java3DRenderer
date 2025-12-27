import java.awt.*;
import java.util.Arrays;

public class Model {

    private Point3D[] vertices;
    private int[][] faces;
    // faces[faces][vertex indices]
    // stored as triangles !!!! omg
    // faces = {
    //  {1,2,3},{1,3,4},
    //  {5,6,7},{5,7,8},
    // }
    // faces[0][1] = 2 = verticies[2]
    //
    private Point3D position;
    private final MatrixMath matMath = new MatrixMath();
    private double totalRotationX;
    private double totalRotationY;
    private double totalRotationZ;
    private String modelName;

    public Model(Point3D[] vertices, int[][] faces){
        position = new Point3D(0,0, 0);
        setVertices(vertices);
        setFaces(faces);
        resetVariables();
    }

    private void resetVariables() {
        totalRotationX = 0;
        totalRotationY = 0;
        totalRotationZ = 0;
    }

    public int[][] getFaces() {
        return faces;
    }

    public Point3D[] getVertices() {
        return vertices;
    }

    public Point3D getPosition() {
        return position;
    }

    public double getTotalRotationX() {
        return totalRotationX;
    }

    public double getTotalRotationY() {
        return totalRotationY;
    }

    public double getTotalRotationZ() {
        return totalRotationZ;
    }

    public Point3D getTotalRotationPoint3D(){
        return new Point3D(getTotalRotationX(),getTotalRotationY(),getTotalRotationY());
    }

    private Point3D rotatePointX(Point3D point, double degrees) {
        double theta = Math.toRadians(degrees);
        double[][] rotationXMat = {
                {1, 0, 0, 0},
                {0, Math.cos(theta), -Math.sin(theta), 0},
                {0, Math.sin(theta), Math.cos(theta), 0},
                {0, 0, 0, 1}
        };
        double[][] convertedPointToMat = point.toColMatrix();
        Point3D returnPoint = new Point3D((matMath.multiplyMat(rotationXMat, convertedPointToMat))).roundTo(4);
        return returnPoint;
    }

    private Point3D rotatePointY(Point3D point, double degrees) {
        double theta = Math.toRadians(degrees);
        double[][] rotationYMat = {
                {Math.cos(theta), 0, Math.sin(theta), 0},
                {0, 1, 0, 0},
                {-Math.sin(theta), 0, Math.cos(theta), 0},
                {0, 0, 0, 1}
        };
        double[][] convertedPointToMat = point.toColMatrix();
        Point3D returnPoint = new Point3D((matMath.multiplyMat(rotationYMat, convertedPointToMat))).roundTo(4);
        return returnPoint;
    }

    private Point3D rotatePointZ(Point3D point, double degrees) {
        double theta = Math.toRadians(degrees);
        double[][] rotationZMat = {
                {Math.cos(theta), -Math.sin(theta), 0, 0},
                {Math.sin(theta), Math.cos(theta), 0, 0},
                {0, 0, 1, 0},
                {0, 0, 0, 1}
        };
        double[][] convertedPointToMat = point.toColMatrix();
        Point3D returnPoint = new Point3D((matMath.multiplyMat(rotationZMat, convertedPointToMat))).roundTo(4);
        return returnPoint;
    }

    private Point3D translatePointOffset(Point3D point, Point3D offset) {
        double[][] translateMat = {
                {1, 0, 0, offset.getX()},
                {0, 1, 0, offset.getY()},
                {0, 0, 1, offset.getZ()},
                {0, 0, 0, 1}
        };
        double[][] convertedPointToMat = point.toColMatrix();
        return new Point3D(matMath.multiplyMat(translateMat, convertedPointToMat));
    }

    private Point3D unUniformPointScale(Point3D point, Point3D scaleFactor) {
        double[][] scaleMat = {
                {scaleFactor.getX(), 0, 0, 0},
                {0, scaleFactor.getY(), 0, 0},
                {0, 0, scaleFactor.getZ(), 0},
                {0, 0, 0, 1}
        };
        double[][] convertedPointToMat = point.toColMatrix();
        return new Point3D(matMath.multiplyMat(scaleMat, convertedPointToMat));
    }

    private Point3D uniformPointScale(Point3D point, double scaleFactor) {
        double[][] scaleMat = {
                {scaleFactor, 0, 0, 0},
                {0, scaleFactor, 0, 0},
                {0, 0, scaleFactor, 0},
                {0, 0, 0, 1}
        };
        double[][] convertedPointToMat = point.toColMatrix();
        return new Point3D(matMath.multiplyMat(scaleMat, convertedPointToMat));
    }

    public void rotateX(double degrees) {
        Point3D[] verticesCopy = getVertices();
        Point3D originalPosition = getPosition();
        translate(new Point3D(-getPosition().getX(), -getPosition().getY(), -getPosition().getZ()));
        for (int verticiesIndex = 0; verticiesIndex < vertices.length; verticiesIndex++) {
            verticesCopy[verticiesIndex] = rotatePointX(vertices[verticiesIndex],degrees);
        }
        translate(originalPosition);
        vertices = verticesCopy;
        totalRotationX += degrees;
    }

    public void rotateY(double degrees) {
        Point3D[] verticesCopy = getVertices();
        Point3D originalPosition = getPosition();
        translate(new Point3D(-getPosition().getX(), -getPosition().getY(), -getPosition().getZ()));
        for (int verticiesIndex = 0; verticiesIndex < vertices.length; verticiesIndex++) {
            verticesCopy[verticiesIndex] = rotatePointY(vertices[verticiesIndex],degrees);
        }
        translate(originalPosition);
        vertices = verticesCopy;
        totalRotationY += degrees;
    }

    public void rotateZ(double degrees) {
        Point3D[] verticesCopy = vertices;
        Point3D originalPosition = position;
        translate(new Point3D(-getPosition().getX(), -getPosition().getY(), -getPosition().getZ()));
        for (int verticiesIndex = 0; verticiesIndex < vertices.length; verticiesIndex++) {
            verticesCopy[verticiesIndex] = rotatePointZ(vertices[verticiesIndex],degrees);
        }
        translate(originalPosition);
        vertices = verticesCopy;
        totalRotationZ += degrees;
    }

    public void translate(Point3D offset) {
        Point3D[] verticesCopy = vertices;
        for (int verticiesIndex = 0; verticiesIndex < vertices.length; verticiesIndex++) {
            verticesCopy[verticiesIndex] = translatePointOffset(vertices[verticiesIndex],offset);
        }
        position = new Point3D(matMath.addMat(offset.toColMatrix(), (position.toColMatrix())));
        vertices = verticesCopy;
    }

    public void unUniformScale(Point3D scaleFactor) {
        Point3D[] verticesCopy = vertices;
        for (int verticiesIndex = 0; verticiesIndex < vertices.length; verticiesIndex++) {
            verticesCopy[verticiesIndex] = unUniformPointScale(vertices[verticiesIndex],scaleFactor);
        }
        vertices = verticesCopy;
    }

    public void uniformScale(double scaleFactor) {
        Point3D[] verticesCopy = vertices;
        for (int verticiesIndex = 0; verticiesIndex < vertices.length; verticiesIndex++) {
            verticesCopy[verticiesIndex] = uniformPointScale(vertices[verticiesIndex],scaleFactor);
        }
        vertices = verticesCopy;
    }

    public void resetToOrigin() {
        translate(new Point3D(-getPosition().getX(),-getPosition().getY(),-getPosition().getZ()));
    }

    public void resetRotation() {
        Point3D ogPos = position;
        resetVariables();
        position = ogPos;
    }

    public void setVertices(Point3D[] vertices) {
        this.vertices = vertices;
    }


    public void setFaces(int[][] faces) {
        this.faces = faces;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }
}
