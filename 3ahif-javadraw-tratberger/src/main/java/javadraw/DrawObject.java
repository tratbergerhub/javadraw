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
 * @author Philip Tratberger
 */
public class DrawObject {

    private Color color;

    private int stroke;
    private int stroke_cap;
    private int stroke_join;

    private String name;

    protected int x;

    protected int y;

    public DrawObject(int x, int y, Stroke st, Color c) {
        this.x = x;
        this.y = y;
        BasicStroke bt = (BasicStroke) st;
        this.stroke = (int) bt.getLineWidth();
        this.stroke_cap = bt.getEndCap();
        this.stroke_join = bt.getLineJoin();
        this.color = c;
        this.name = this.createName();
        objectWindow.dlm.addElement(this);
        System.out.println(name);
    }

    public int getStroke_cap() {
        return stroke_cap;
    }

    public void setStroke_cap(int stroke_cap) {
        this.stroke_cap = stroke_cap;
    }

    public int getStroke_join() {
        return stroke_join;
    }

    public void setStroke_join(int stroke_join) {
        this.stroke_join = stroke_join;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public String createName() {
        if (this instanceof Points) {
            Points p = (Points) this;
            MyPanel.objectCount.put("Points",
                    MyPanel.objectCount.get("Points") + 1);
            return "Point" + MyPanel.objectCount.get("Points");
        } else if (this instanceof Line) {
            MyPanel.objectCount.put("Line",
                    MyPanel.objectCount.get("Line") + 1);
            return "Line" + MyPanel.objectCount.get("Line");
        } else if (this instanceof Ellipse) {
            MyPanel.objectCount.put("Ellipse",
                    MyPanel.objectCount.get("Ellipse") + 1);
            return "Ellipse" + MyPanel.objectCount.get("Ellipse");
        } else if (this instanceof Rectangle) {
            MyPanel.objectCount.put("Rectangle",
                    MyPanel.objectCount.get("Rectangle") + 1);
            return "Rectangle" + MyPanel.objectCount.get("Rectangle");
        } else if (this instanceof FreeDraw) {
            MyPanel.objectCount.put("FreeDraw",
                    MyPanel.objectCount.get("FreeDraw") + 1);
            return "FreeDraw" + MyPanel.objectCount.get("FreeDraw");
        } else if (this instanceof Text) {
            MyPanel.objectCount.put("Text",
                    MyPanel.objectCount.get("Text") + 1);
            return "Text" + MyPanel.objectCount.get("Text");
        } else {
            return "";
        }
    }

    public void setName(String s) {
        this.name = s;
    }

    public String getName() {
        return name;
    }

    public int getStroke() {
        return stroke;
    }

    public void setStroke(BasicStroke bt) {
        this.stroke = (int) bt.getLineWidth();
        this.stroke_cap = bt.getEndCap();
        this.stroke_join = bt.getLineJoin();
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }
}
