package javadraw;

/*
 * Tratberger Philip 3AHIF
 * 3ahif-javadraw-tratberger
 * https://gitlab.htlwrn.ac.at/3ahif-javadraw-tratberger
 */
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Stroke;

/**
 *
 * @author Tratberger Philip
 */
public class Text extends DrawObject {

    private String s;

    private int fStyle;

    private int fSize;

    private String fName;

    private int height;

    private int width;

    public Text(String s, int x, int y, Stroke st, Color c, Font f) {
        super(x, y, st, c);
        fName = f.getName();
        fSize = f.getSize();
        fStyle = f.getStyle();
        this.s = s;
    }

    public Font getFont() {
        Font font1 = new Font(fName, fStyle, fSize);
        return font1;
    }

    public void setFont(Font f) {
        fName = f.getName();
        fSize = f.getSize();
        fStyle = f.getStyle();
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public String getS() {
        return s;
    }

    public void setS(String s) {
        this.s = s;
    }
}
