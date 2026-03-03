package javadraw;

/*
 * Tratberger Philip 3AHIF
 * 3ahif-javadraw-tratberger
 * https://gitlab.htlwrn.ac.at/3ahif-javadraw-tratberger
 */
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Point;
import java.awt.Stroke;
import java.util.ArrayList;

/**
 *
 * @author Tratberger Philip
 */
public class FreeDraw extends DrawObject {

    public FreeDraw(int x, int y, Stroke st, Color c) {
        super(x, y, st, c);
    }

    public ArrayList<Point> pointList = new ArrayList<>();

    public int getFirstX() {
        return (int) pointList.get(pointList.size() - 1).getX();
    }

    public int getFirstY() {
        return (int) pointList.get(pointList.size() - 1).getY();
    }

}
