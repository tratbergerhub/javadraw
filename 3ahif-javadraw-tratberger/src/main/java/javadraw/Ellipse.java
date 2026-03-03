package javadraw;

/*
 * Tratberger Philip 3AHIF
 * 3ahif-javadraw-tratberger
 * https://gitlab.htlwrn.ac.at/3ahif-javadraw-tratberger
 */
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Stroke;

/**
 *
 * @author Tratberger Philip
 */
public class Ellipse extends DrawObject {

    private boolean Filled = true;
    private boolean Square = true;

    private int w;
    private int h;

    private Color fillColor;

    private int direction;

    public Ellipse(int x, int y, int w, int h, Stroke st, Color c, Color fc) {
        super(x, y, st, c);
        this.w = w;
        this.h = h;
        this.fillColor = fc;
        this.setDirection();
    }

    public void setDirection() {
        if (x < w && y < h) {
            direction = 1;
        } else if (x < w && y > h) {
            direction = 2;
        } else if (x > w && y < h) {
            direction = 3;
        } else if (x > w && y > h) {
            direction = 4;
        }
    }

    public int getDir() {
        return direction;
    }

    public Color getFillColor() {
        return fillColor;
    }

    public void setFillColor(Color fillColor) {
        this.fillColor = fillColor;
    }

    public boolean isFilled() {
        return Filled;
    }

    public void setFilled(boolean Filled) {
        this.Filled = Filled;
    }

    public boolean isSquare() {
        return Square;
    }

    public void setSquare(boolean isSquare) {
        this.Square = isSquare;
        if (isSquare == true) {
            h = w;
        }
    }

    public int getW() {
        return w;
    }

    public void setW(int w) {
        this.w = w;
    }

    public int getH() {
        return h;
    }

    public void setH(int h) {
        this.h = h;
    }
}
