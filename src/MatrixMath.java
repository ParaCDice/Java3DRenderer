import java.util.*;

public class MatrixMath {

    public double[][] addMat(double[][] mat1, double[][] mat2){
        if(mat1.length != mat2.length && mat1[0].length != mat2[0].length){
            return new double[0][0];
        }
        double[][] res = new double[mat1.length][mat1[0].length];
        for (int matRow = 0; matRow < mat1.length; matRow++) {
            for (int matCol = 0; matCol < mat1[0].length; matCol++) {
                res[matRow][matCol] = mat1[matRow][matCol] + mat2[matRow][matCol];
            }
        }
        return res;
    }

    public double[][] subtractMat(double[][] mat1, double[][] mat2){
        if(mat1.length != mat2.length && mat1[0].length != mat2[0].length){
            return new double[0][0];
        }
        double[][] res = new double[mat1.length][mat1[0].length];
        for (int matRow = 0; matRow < mat1.length; matRow++) {
            for (int matCol = 0; matCol < mat1[0].length; matCol++) {
                res[matRow][matCol] = mat1[matRow][matCol] - mat2[matRow][matCol];
            }
        }
        return res;
    }

    public double[][] makeMatNegative(double[][] mat){
        double[][] res = new double[mat[0].length][mat.length];
        for (int matRow = 0; matRow < mat.length; matRow++) {
            for (int element = 0; element < mat[0].length; element++) {
                res[matRow][element] = -(mat[matRow][element]);
            }
        }
        return res;
    }

    public double[][] scalarMultMat(double[][] mat, double scalar){
        double[][] res = new double[mat[0].length][mat.length];
        for (int matRow = 0; matRow < mat.length; matRow++) {
            for (int element = 0; element < mat[0].length; element++) {
                res[matRow][element] = scalar*(mat[matRow][element]);
            }
        }
        return res;
    }


    public double[][] transposeMat(double[][] mat){
        double[][] res = new double[mat[0].length][mat.length];
        for (int matRow = 0; matRow < mat.length; matRow++) {
            for (int element = 0; element < mat[0].length; element++) {
                res[element][matRow] = mat[matRow][element];
            }
        }
        return res;
    }

    public double[][] multiplyMat(double[][] mat1, double[][] mat2)
    {
        if(mat1[0].length!=mat2.length){
            return new double[0][0];
        }
        double[][] res = new double[mat1.length][mat2[0].length];
        for (int mat1Row = 0; mat1Row < mat1.length; mat1Row++) {
            for (int mat2Col = 0; mat2Col < mat2[0].length; mat2Col++) {
                res[mat1Row][mat2Col] = 0;
                for (int element = 0; element < mat1[0].length; element++) {
                    res[mat1Row][mat2Col] += roundNumTo((mat1[mat1Row][element] * mat2[element][mat2Col]), 4);
                }
            }
        }
        return res;
    }

    public double[] flattenMat(double[][] mat){
        return Arrays.stream(mat).flatMapToDouble(Arrays::stream).toArray();
    }

    public double[][] inflateMat(double[] mat, int col){
        if(mat.length%col!=0){
            throw new IllegalArgumentException("col is invalid, col: "+col);
        }
        double [][] res = new double[mat.length/col][col];
        for (int row = 0; row < mat.length/ col; row++) {
            for (int column = 0; column < col; column++) {
                res[row][column] = mat[(row*col)+column];
            }
        }
        return res;
    }

    public double findMatDet(double[][] mat){
        return findMatDeterminant(mat,mat.length);
    }

    public double[][] intMatToDoubleMat(int[][] mat){
        double[][] res = new double[mat[0].length][mat.length];
        for (int matRow = 0; matRow < mat.length; matRow++) {
            for (int element = 0; element < mat[0].length; element++) {
                res[matRow][element] = mat[matRow][element];
            }
        }
        return res;
    }


    //STOLE THIS FROM GEEKS4GEEKS LOL (I'm not smart enough to figure this out on my own ;-;)
    private double findMatDeterminant(double[][] mat, int n)
    {
        int index;
        double num1, num2, total = 1,det=1;// Initialize result

        // temporary array for storing row
        double[] temp = new double[n + 1];

        // loop for traversing the diagonal elements
        for (int i = 0; i < n; i++) {
            index = i; // initialize the index

            // finding the index which has non zero value
            while (mat[index][i] == 0 && index < n) {
                index++;
            }
            if (index == n) // if there is non zero element
            {
                // the determinant of matrix as zero
                continue;
            }
            if (index != i) {

                // loop for swapping the diagonal element row
                // and index row
                for (int j = 0; j < n; j++) {
                    swap(mat, index, j, i, j);
                }
                // determinant sign changes when we shift
                // rows go through determinant properties
                det = (int)(det * Math.pow(-1, index - i));
            }

            // storing the values of diagonal row elements
            for (int j = 0; j < n; j++) {
                temp[j] = mat[i][j];
            }

            // traversing every row below the diagonal
            // element
            for (int j = i + 1; j < n; j++) {
                num1 = temp[i]; // value of diagonal element
                num2 = mat[j]
                        [i]; // value of next row element

                // traversing every column of row
                // and multiplying to every row
                for (int k = 0; k < n; k++) {

                    // multiplying to make the diagonal
                    // element and next row element equal
                    mat[j][k] = (num1 * mat[j][k])
                            - (num2 * temp[k]);
                }
                total = total * num1; // Det(kA)=kDet(A);
            }
        }

        // multiplying the diagonal elements to get
        // determinant
        for (int i = 0; i < n; i++) {
            det = det * mat[i][i];
        }
        return (det / total); // Det(kA)/k=Det(A);
    }
    private double[][] swap(double[][] arr, int i1, int j1, int i2, int j2)
    {
        double temp = arr[i1][j1];
        arr[i1][j1] = arr[i2][j2];
        arr[i2][j2] = temp;
        return arr;
    }

    public double dotProduct(Point3D point1, Point3D point2){
        return (point1.getX()*point2.getX())+(point1.getY()*point2.getY())+(point1.getZ()*point2.getZ());
    }

    public double roundNumTo(double num, int decimalPlaces){
        double roundPlaces = Math.pow(10,decimalPlaces);
        return (double) Math.round(num * roundPlaces) /roundPlaces;
    }

    public Point3D crossProduct(Point3D vectorOne, Point3D vectorTwo){
        double newX = (vectorOne.getY()*vectorTwo.getZ()) - (vectorOne.getZ()*vectorTwo.getY());
        double newY = (vectorOne.getZ()*vectorTwo.getX()) - (vectorOne.getX()*vectorTwo.getZ());
        double newZ = (vectorOne.getX()*vectorTwo.getY()) - (vectorOne.getY()*vectorTwo.getX());
        return new Point3D(newX,newY,newZ);
    }

}
