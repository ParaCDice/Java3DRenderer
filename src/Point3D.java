public class Point3D{

    private double x;
    private double y;
    private double z;

    public Point3D(double x, double y, double z){
        setLocation(x,y,z);
    }

    public Point3D(double[][] matCol){
        if(matCol.length>4 || matCol.length<3){
            setLocation(0,0,0);
        }else{
            setLocation(matCol[0][0],matCol[1][0],matCol[2][0]);
        }
    }

    public void setX(double x) {
        this.x = x;
    }

    public void setY(double y) {
        this.y = y;
    }

    public void setZ(double z) {
        this.z = z;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getZ(){
        return z;
    }

    public void setLocation(double x, double y, double z) {
        setX(x);
        setY(y);
        setZ(z);
    }

    public void translate(double dx, double dy, double dz){
        setX(getX()+dx);
        setY(getY()+dy);
        setZ(getZ()+dz);
    }

    public boolean equals(Object obj) {
        if (obj instanceof Point3D) {
            Point3D pt = (Point3D)obj;
            return (getX() == pt.getX()) && (getY() == pt.getY()) && (getZ() == pt.getZ());
        }
        return super.equals(obj);
    }

    public double[] toRowMatrix(){
        return new double[]{getX(),getY(),getZ()};
    }

    public double[][] toColMatrix(){
        return new double[][]{{getX()},{getY()},{getZ()},{1}};
    }

    public Point3D getNormalized(){
        double magnitude = Math.sqrt(Math.pow(getX(),2)+Math.pow(getY(),2)+Math.pow(getZ(),2));
        return new Point3D(getX()/magnitude,getY()/magnitude,getZ()/magnitude);
    }

    public Point3D getNormalizedBy(double normalizationNum){
        return new Point3D(getX()/normalizationNum,getY()/normalizationNum,getZ()/normalizationNum);
    }

    public void normalize(){
        double magnitude = Math.sqrt(Math.pow(getX(),2)+Math.pow(getY(),2)+Math.pow(getZ(),2));
        setLocation(getX()/magnitude,getY()/magnitude,getZ()/magnitude);
    }

    public void normalizeBy(double normalizationNum){
        setLocation(getX()/normalizationNum,getY()/normalizationNum,getZ()/normalizationNum);
    }

    public double getMagnitude(){
        return Math.sqrt(Math.pow(getX(),2)+Math.pow(getY(),2)+Math.pow(getZ(),2));
    }

    public Point3D addByPoint3D(Point3D point2){
        return(new Point3D((getX()+point2.getX()),(getY()+point2.getY()),(getZ()+point2.getZ())));
    }

    public Point3D subtractByPoint3D(Point3D point2){
        return(new Point3D((getX()-point2.getX()),(getY()-point2.getY()),(getZ()-point2.getZ())));
    }

    public Point3D addByDouble(double num){
        return(new Point3D((getX()+num),(getY()+num),(getZ()+num)));
    }

    public Point3D subtractByDouble(double num){
        return(new Point3D((getX()-num),(getY()-num),(getZ()-num)));
    }

    public Point3D toNegative(){
        return new Point3D(-getX(),-getY(),-getZ());
    }

    public double distanceFrom(Point3D point){
        return Math.sqrt(
                ((getX())*(point.getX()))+
                ((getY())*(point.getY()))+
                ((getZ())*(point.getZ()))
        );
    }

    public Point3D roundTo(double decimalPlaces){
        double num = Math.pow(10,decimalPlaces);
        return (new Point3D(((Math.round(getX()*num))/num), ((Math.round(getY()*num))/num), ((Math.round(getZ()*num))/num)));
    }

    @Override
    public String toString() {
        return getClass().getName() + "[x=" + x + ",y=" + y + ",z=" + z + "]";
    }

}
