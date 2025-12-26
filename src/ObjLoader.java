import java.awt.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Arrays;

public class ObjLoader {

    private static Model model;
    private static int vertexCount = 0;
    private static Point3D[] vertices = new Point3D[0];
    private static int facesCount = 0;
    private static int[][] faces = new int[0][0];

    public static Model load(String filePath) {
        vertexCount = 0;
        vertices = new Point3D[0];
        facesCount = 0;
        faces = new int[0][0];
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // Process each line of the OBJ file by storing vertices, normals, or faces
                parseLine(line);
            }
        } catch (IOException e) {
            System.err.println("Error reading the file: " + e.getMessage());
        }
        model = new Model(vertices,faces);
        return model;
    }

    private static void addFaceToFaces(int[] face){
        int[][] facesCopy = new int[facesCount+1][face.length];
        if(facesCount>0){
            for (int facesIndex = 0; facesIndex < faces.length; facesIndex++) {
                facesCopy[facesIndex] = faces[facesIndex];
            }
        }
        facesCount++;
        facesCopy[faces.length] = face;
        faces = facesCopy;
    }

    private static void addVertexToVertices(Point3D vertex){
        Point3D[] verticesCopy = new Point3D[vertexCount+1];
        if(vertexCount>0){
            for (int vertexIndex = 0; vertexIndex < vertices.length; vertexIndex++) {
                verticesCopy[vertexIndex] = vertices[vertexIndex];
            }
        }
        vertexCount++;
        verticesCopy[vertices.length] = vertex;
        vertices = verticesCopy;
    }

    private static void parseLine(String line) {
        if (line.startsWith("v ")) {
            line = line.replaceAll("v ","");
            String[] unprocessed = line.split(" ");
            double x = 0;
            double y = 0;
            double z = 0;
            for (int unprocessedIndex = 0; unprocessedIndex < unprocessed.length; unprocessedIndex++) {
                switch (unprocessedIndex){
                    case 0 -> x = Double.parseDouble((unprocessed[unprocessedIndex].split(" ")[0]));
                    case 1 -> y = Double.parseDouble((unprocessed[unprocessedIndex].split(" ")[0]));
                    case 2 -> z = Double.parseDouble((unprocessed[unprocessedIndex].split(" ")[0]));
                    default -> System.err.println("wtf not a 3d vertex?");
                }
            }
            addVertexToVertices(new Point3D(x,y,z));
        } else if (line.startsWith("vn ")) {
            // Handle vertex normal data
            // NOT DOING THIS YET ;-;
        } else if (line.startsWith("f ")) {
            line = line.replaceAll("f ","");
            String[] unprocessed = line.split(" ");
            int[] face = new int[unprocessed.length];
            for (int unprocessedIndex = 0; unprocessedIndex < unprocessed.length; unprocessedIndex++) {
                String[] unprocessedFace = unprocessed[unprocessedIndex].split("/");
                face[unprocessedIndex] = Integer.parseInt(unprocessedFace[0])-1; // [0]=v,[1]=vt,[2]=vn
            }
            addFaceToFaces(face);
        }
    }
}