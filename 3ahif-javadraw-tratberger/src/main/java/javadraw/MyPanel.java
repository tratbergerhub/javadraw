package javadraw;

/*
 * Tratberger Philip 3AHIF
 * 3ahif-javadraw-tratberger
 * https://gitlab.htlwrn.ac.at/3ahif-javadraw-tratberger
 */
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.Font;
import java.awt.event.KeyAdapter;
import static java.awt.event.KeyEvent.VK_ALT;
import static java.awt.event.KeyEvent.VK_C;
import static java.awt.event.KeyEvent.VK_CONTROL;
import java.awt.event.KeyListener;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.*;
import java.lang.System.Logger;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Scanner;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.filechooser.FileSystemView;
import javax.swing.JColorChooser;

/**
 *
 * @author Tratberger Philip
 */
public class MyPanel extends JPanel {

    public static Color color = Color.BLACK;
    public static Color fillColor = Color.RED;
    public static Color background;
    public static int modus = 1;
    public static int size = 20;
    public static Font font = new Font("Comic Sans MS", 0, size + 10);
    public static ArrayList<DrawObject> objects = new ArrayList<>();
    public static ArrayList<DrawObject> undoList = new ArrayList<>();
    public static HashMap<String, Integer> objectCount = new HashMap<>();
    public static BufferedImage image;
    public JList jlist;
    public JTable jtable;
    public Point currentPoint = new Point(0, 0);
    public DrawObject clipboard;
    public DrawObject mainObject;
    public ArrayList<DrawObject> objects2 = new ArrayList<>();
    public boolean runningAnim = false;
    public int animationTime = 500;

    public MyPanel() {
        MouseAdapt mouseAdapt = new MouseAdapt();
        addMouseListener(mouseAdapt);
        addMouseMotionListener(mouseAdapt);

        objectCount.put("Points", 0);
        objectCount.put("Ellipse", 0);
        objectCount.put("FreeDraw", 0);
        objectCount.put("Rectangle", 0);
        objectCount.put("Line", 0);
        objectCount.put("Text", 0);
    }

    public void setJlist(JList l) {
        jlist = l;
    }

    public void setJTable(JTable t) {
        jtable = t;
    }

    public BufferedImage getPicture() {
        int w = super.getWidth();
        int h = super.getHeight();

        BufferedImage image = new BufferedImage(w, h,
                BufferedImage.TYPE_INT_ARGB);

        synchronized (super.getTreeLock()) {
            super.paint(image.createGraphics());
        }

        return image;
    }

    //draws every object out of the objects arraylist
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setBackground(Color.BLUE);

        for (int i = 0; i < objects.size(); i++) {
            g2.setPaint(objects.get(i).getColor());

            DrawObject obj = objects.get(i);

            BasicStroke b = new BasicStroke(obj.getStroke(), obj.getStroke_cap(),
                    obj.getStroke_join());

            g2.setStroke(b);
            if (objects.get(i) instanceof Points) {
                Points p = (Points) objects.get(i);
                int pSize = (int) b.getLineWidth();
                g2.fillOval(p.getX() - (pSize / 2), p.getY() - (pSize / 2),
                        pSize, pSize);
            } else if (objects.get(i) instanceof Line) {
                Line l = (Line) objects.get(i);
                g2.drawLine(l.getX(), l.getY(), l.getEndX(),
                        l.getEndY());
            } else if (objects.get(i) instanceof FreeDraw) {
                FreeDraw f = (FreeDraw) objects.get(i);
                for (int j = 0; j < f.pointList.size() - 1; j++) {
                    g2.drawLine((int) f.pointList.get(j).getX(),
                            (int) f.pointList.get(j).getY(),
                            (int) f.pointList.get(j + 1).getX(),
                            (int) f.pointList.get(j + 1).getY());
                }
            } else if (objects.get(i) instanceof Rectangle) {

                Rectangle r = (Rectangle) objects.get(i);

                int w = r.getW() - r.getX();
                int h = r.getH() - r.getY();
                int x = r.getX();
                int y = r.getY();
                if (h < 0) {
                    h *= -1;
                }
                if (w < 0) {
                    w *= -1;
                }

                if (r.isFilled()) {
                    if (r.isSquare()) {
                        if (r.getDir() == 1) {
                            g2.setPaint(r.getFillColor());
                            g2.fill(new Rectangle2D.Float(x, y, w, w));
                            g2.setPaint(r.getColor());
                            g2.draw(new Rectangle2D.Float(x, y, w, w));
                        } else if (r.getDir() == 2) {
                            g2.setPaint(r.getFillColor());
                            g2.fill(new Rectangle2D.Float(x, y - w, w, w));
                            g2.setPaint(r.getColor());
                            g2.draw(new Rectangle2D.Float(x, y - w, w, w));
                        } else if (r.getDir() == 3) {
                            g2.setPaint(r.getFillColor());
                            g2.fill(new Rectangle2D.Float(x - w, y, w, w));
                            g2.setPaint(r.getColor());
                            g2.draw(new Rectangle2D.Float(x - w, y, w, w));
                        } else if (r.getDir() == 4) {
                            g2.setPaint(r.getFillColor());
                            g2.fill(new Rectangle2D.Float(x - w, y - w, w, w));
                            g2.setPaint(r.getColor());
                            g2.draw(new Rectangle2D.Float(x - w, y - w, w, w));
                        }
                    } else {
                        if (r.getDir() == 1) {
                            g2.setPaint(r.getFillColor());
                            g2.fill(new Rectangle2D.Float(x, y, w, h));
                            g2.setPaint(r.getColor());
                            g2.draw(new Rectangle2D.Float(x, y, w, h));
                        } else if (r.getDir() == 2) {
                            g2.setPaint(r.getFillColor());
                            g2.fill(new Rectangle2D.Float(x, y - h, w, h));
                            g2.setPaint(r.getColor());
                            g2.draw(new Rectangle2D.Float(x, y - h, w, h));
                        } else if (r.getDir() == 3) {
                            g2.setPaint(r.getFillColor());
                            g2.fill(new Rectangle2D.Float(x - w, y, w, h));
                            g2.setPaint(r.getColor());
                            g2.draw(new Rectangle2D.Float(x - w, y, w, h));
                        } else if (r.getDir() == 4) {
                            g2.setPaint(r.getFillColor());
                            g2.fill(new Rectangle2D.Float(x - w, y - h, w, h));
                            g2.setPaint(r.getColor());
                            g2.draw(new Rectangle2D.Float(x - w, y - h, w, h));
                        }
                    }
                } else {
                    if (r.isSquare()) {
                        if (r.getDir() == 1) {
                            g2.draw(new Rectangle2D.Float(x, y, w, w));
                        } else if (r.getDir() == 2) {
                            g2.draw(new Rectangle2D.Float(x, y - w, w, w));
                        } else if (r.getDir() == 3) {
                            g2.draw(new Rectangle2D.Float(x - w, y, w, w));
                        } else if (r.getDir() == 4) {
                            g2.draw(new Rectangle2D.Float(x - w, y - w, w, w));
                        }
                    } else {
                        if (r.getDir() == 1) {
                            g2.draw(new Rectangle2D.Float(x, y, w, h));
                        } else if (r.getDir() == 2) {
                            g2.draw(new Rectangle2D.Float(x, y - h, w, h));
                        } else if (r.getDir() == 3) {
                            g2.draw(new Rectangle2D.Float(x - w, y, w, h));
                        } else if (r.getDir() == 4) {
                            g2.draw(new Rectangle2D.Float(x - w, y - h, w, h));
                        }
                    }
                }
            } else if (objects.get(i) instanceof Ellipse) {
                Ellipse r = (Ellipse) objects.get(i);

                int w = r.getW() - r.getX();
                int h = r.getH() - r.getY();
                int x = r.getX();
                int y = r.getY();
                if (h < 0) {
                    h *= -1;
                }
                if (w < 0) {
                    w *= -1;
                }

                if (r.isFilled()) {
                    if (r.isSquare()) {
                        if (x < r.getW() && y < r.getH()) {
                            g2.setPaint(r.getFillColor());
                            g2.fill(new Ellipse2D.Float(x, y, w, w));
                            g2.setPaint(r.getColor());
                            g2.draw(new Ellipse2D.Float(x, y, w, w));
                        } else if (x < r.getW() && y > r.getH()) {
                            g2.setPaint(r.getFillColor());
                            g2.fill(new Ellipse2D.Float(x, y - w, w, w));
                            g2.setPaint(r.getColor());
                            g2.draw(new Ellipse2D.Float(x, y - w, w, w));
                        } else if (x > r.getW() && y < r.getH()) {
                            g2.setPaint(r.getFillColor());
                            g2.fill(new Ellipse2D.Float(x - w, y, w, w));
                            g2.setPaint(r.getColor());
                            g2.draw(new Ellipse2D.Float(x - w, y, w, w));
                        } else if (x > r.getW() && y > r.getH()) {
                            g2.setPaint(r.getFillColor());
                            g2.fill(new Ellipse2D.Float(x - w, y - w, w, w));
                            g2.setPaint(r.getColor());
                            g2.draw(new Ellipse2D.Float(x - w, y - w, w, w));
                        }
                    } else {
                        if (x < r.getW() && y < r.getH()) {
                            g2.setPaint(r.getFillColor());
                            g2.fill(new Ellipse2D.Float(x, y, w, h));
                            g2.setPaint(r.getColor());
                            g2.draw(new Ellipse2D.Float(x, y, w, h));
                        } else if (x < r.getW() && y > r.getH()) {
                            g2.setPaint(r.getFillColor());
                            g2.fill(new Ellipse2D.Float(x, y - h, w, h));
                            g2.setPaint(r.getColor());
                            g2.draw(new Ellipse2D.Float(x, y - h, w, h));
                        } else if (x > r.getW() && y < r.getH()) {
                            g2.setPaint(r.getFillColor());
                            g2.fill(new Ellipse2D.Float(x - w, y, w, h));
                            g2.setPaint(r.getColor());
                            g2.draw(new Ellipse2D.Float(x - w, y, w, h));
                        } else if (x > r.getW() && y > r.getH()) {
                            g2.setPaint(r.getFillColor());
                            g2.fill(new Ellipse2D.Float(x - w, y - h, w, h));
                            g2.setPaint(r.getColor());
                            g2.draw(new Ellipse2D.Float(x - w, y - h, w, h));
                        }
                    }
                } else {
                    if (r.isSquare()) {
                        if (x < r.getW() && y < r.getH()) {
                            g2.draw(new Ellipse2D.Float(x, y, w, w));
                        } else if (x < r.getW() && y > r.getH()) {
                            g2.draw(new Ellipse2D.Float(x, y - w, w, w));
                        } else if (x > r.getW() && y < r.getH()) {
                            g2.draw(new Ellipse2D.Float(x - w, y, w, w));
                        } else if (x > r.getW() && y > r.getH()) {
                            g2.draw(new Ellipse2D.Float(x - w, y - w, w, w));
                        }
                    } else {
                        if (x < r.getW() && y < r.getH()) {
                            g2.draw(new Ellipse2D.Float(x, y, w, h));
                        } else if (x < r.getW() && y > r.getH()) {
                            g2.draw(new Ellipse2D.Float(x, y - h, w, h));
                        } else if (x > r.getW() && y < r.getH()) {
                            g2.draw(new Ellipse2D.Float(x - w, y, w, h));
                        } else if (x > r.getW() && y > r.getH()) {
                            g2.draw(new Ellipse2D.Float(x - w, y - h, w, h));
                        }
                    }
                }
            } else if (objects.get(i) instanceof Text) {
                Text t = (Text) objects.get(i);
                g2.setFont(t.getFont());
                t.setHeight(g2.getFontMetrics().getAscent());
                t.setWidth(g2.getFontMetrics().stringWidth(t.getS()));
                g2.drawString(t.getS(), t.getX(), t.getY());
            }
        }
    }

    public void animation() {
        runningAnim = true;
        objects2 = (ArrayList<DrawObject>) objects.clone();
        objects.clear();
        Timer delay = new Timer(animationTime, null);
        delay.addActionListener(new ActionListener() {

            int counter = 0;

            @Override
            public void actionPerformed(ActionEvent arg0) {
                if (counter > objects2.size() - 1) {
                    delay.stop();
                    runningAnim = false;
                } else {
                    objects.add(objects2.get(counter));
                    repaint();
                    counter++;
                }
            }
        });

        delay.start();

    }

    public void stopAnimation() {
        runningAnim = false;
        objects.clear();
        objects = (ArrayList<DrawObject>) objects2.clone();
        objects2.clear();
        repaint();
    }

    //use gson for json files
    class MouseAdapt extends MouseAdapter {

        public Point mainPoint;

        //Erarbeitet in Zusammenarbeit mit Phillip Tratberger und Lukas Ulovec
        public boolean isSelected(DrawObject object, MouseEvent e) {
            boolean selected = false;

            DrawObject obj = object;
            float iSt = obj.getStroke();
            iSt = iSt / 2;
            if (obj instanceof Points) {
                Points p = (Points) obj;
                if (e.getX() > p.getX() - iSt && e.getX() < p.getX() + iSt
                        && e.getY() > p.getY() - iSt && e.getY() < p.getY() + iSt) {
                    selected = true;
                }
            } else if (obj instanceof Line) {
                Line l = (Line) obj;
                Line2D.Float line = new Line2D.Float(l.getX(), l.getY(),
                        l.getEndX(), l.getEndY());
                if (line.ptSegDist(e.getPoint()) <= iSt) {
                    selected = true;
                }
            } else if (obj instanceof FreeDraw) {
                FreeDraw f = (FreeDraw) obj;
                boolean selectedFreeDraw = false;
                for (int i2 = 0; i2 < f.pointList.size() - 1
                        && selectedFreeDraw == false; i2++) {
                    Point p = f.pointList.get(i2);
                    Point p2 = f.pointList.get(i2 + 1);
                    Line2D.Float line = new Line2D.Float(p, p2);
                    if (line.ptSegDist(e.getPoint()) <= iSt) {
                        selectedFreeDraw = true;
                        selected = true;
                    }
                }
            } else if (obj instanceof Rectangle) {
                Rectangle r = (Rectangle) obj;
                Rectangle2D.Float bigR;

                int w = r.getW() - r.getX();
                int h = r.getH() - r.getY();
                if (w < 0) {
                    w = w * -1;
                }
                if (h < 0) {
                    h = h * -1;
                }

                int x = r.getX();
                int y = r.getY();

                if (r.getDir() == 2) {
                    y = y - h;
                } else if (r.getDir() == 3) {
                    x = x - w;
                } else if (r.getDir() == 4) {
                    x = x - w;
                    y = y - h;
                }

                bigR = new Rectangle2D.Float(x - iSt, y - iSt, w + iSt * 2,
                        h + iSt * 2);

                if (r.isFilled()) {
                    if (bigR.contains(e.getPoint())) {
                        selected = true;
                    }
                } else {
                    Rectangle2D.Float smallR;

                    smallR = new Rectangle2D.Float(x + iSt, y + iSt,
                            w - iSt * 2, h - iSt * 2);

                    if (!smallR.contains(e.getPoint())) {
                        if (bigR.contains(e.getPoint())) {
                            selected = true;
                        }
                    }
                }
            } else if (obj instanceof Ellipse) {
                Ellipse el = (Ellipse) obj;
                Ellipse2D.Float bigE;

                int w = el.getW() - el.getX();
                int h = el.getH() - el.getY();
                if (w < 0) {
                    w = w * -1;
                }
                if (h < 0) {
                    h = h * -1;
                }

                int x = el.getX();
                int y = el.getY();

                if (el.getDir() == 2) {
                    y = y - h;
                } else if (el.getDir() == 3) {
                    x = x - w;
                } else if (el.getDir() == 4) {
                    x = x - w;
                    y = y - h;
                }

                bigE = new Ellipse2D.Float(x - iSt, y - iSt, w + iSt * 2,
                        h + iSt * 2);

                if (el.isFilled()) {
                    if (bigE.contains(e.getPoint())) {
                        selected = true;
                    }
                } else {
                    Ellipse2D.Float smallE;

                    smallE = new Ellipse2D.Float(x + iSt, y + iSt, w - iSt * 2,
                            h - iSt * 2);

                    if (!smallE.contains(e.getPoint())) {
                        if (bigE.contains(e.getPoint())) {
                            selected = true;
                        }
                    }
                }
            } else if (obj instanceof Text) {
                Text t = (Text) obj;
                int height = t.getHeight();
                int width = t.getWidth();
                Rectangle2D.Float textR = new Rectangle2D.Float(t.getX(),
                        t.getY() - height, width, height);
                if (textR.contains(e.getPoint())) {
                    selected = true;
                }
            }
            return selected;
        }

        @Override
        public void mouseMoved(MouseEvent e) {
            currentPoint = e.getPoint();
        }

        //creates objects when mouse gets pressed
        @Override
        public void mousePressed(MouseEvent e) {
            super.mousePressed(e);

            if (runningAnim) {
                stopAnimation();
            }

            if (modus == 1) {
                objects.add(new Points(e.getX(), e.getY(),
                        new BasicStroke(size, 1, 1), color));
            } else if (modus == 2) {
                objects.add(new Line(e.getX(), e.getY(), e.getX(), e.getY(),
                        new BasicStroke(size, 1, 1), color));
            } else if (modus == 3) {
                objects.add(new FreeDraw(e.getX(), e.getY(),
                        new BasicStroke(size, 1, 1), color));
            } else if (modus == 4) {
                objects.add(new Rectangle(e.getX(), e.getY(), e.getX(), e.getY(),
                        new BasicStroke(size, 0, 0), color, fillColor));
            } else if (modus == 5) {
                objects.add(new Ellipse(e.getX(), e.getY(), e.getX(), e.getY(),
                        new BasicStroke(size, 1, 1), color, fillColor));
            } else if (modus == 6) {
                String input;
                input = (JOptionPane.showInputDialog(Application.bundle.getString("text_eingeben")));
                if (input != null) {
                    objects.add(new Text(input, e.getX(), e.getY(),
                            new BasicStroke(size, 1, 1), color, font));
                }
            } else if (modus == 7) {
                mainPoint = e.getPoint();
                boolean selected = false;
                for (int i = objects.size() - 1; i >= 0 && selected == false; i--) {
                    if (isSelected(objects.get(i), e)) {
                        mainObject = objects.get(i);
                        jlist.setSelectedIndex(i);
                        selected = true;
                    } else {
                        mainObject = null;
                    }
                }
                if (selected == false) {
                    jlist.clearSelection();
                    objectWindow.refreshTable(null);
                }
            }
            repaint();

        }

        //alters x/y points of various objects when mouse is dragged
        @Override
        public void mouseDragged(MouseEvent e) {
            super.mouseDragged(e);
            if (modus == 2) {
                Line l = (Line) objects.get(objects.size() - 1);
                l.setEndX(e.getX());
                l.setEndY(e.getY());
            } else if (modus == 3) {
                FreeDraw f = (FreeDraw) objects.get(objects.size() - 1);
                f.pointList.add(e.getPoint());
            } else if (modus == 4) {
                Rectangle r = (Rectangle) objects.get(objects.size() - 1);
                if (e.isShiftDown()) {
                    r.setSquare(true);
                } else {
                    r.setSquare(false);
                }
                if (e.isControlDown()) {
                    r.setFilled(true);
                } else {
                    r.setFilled(false);
                }
                r.setW(e.getX());
                r.setH(e.getY());
                r.setDirection();
            } else if (modus == 5) {
                Ellipse c = (Ellipse) objects.get(objects.size() - 1);
                if (e.isShiftDown()) {
                    c.setSquare(true);
                } else {
                    c.setSquare(false);
                }
                if (e.isControlDown()) {
                    c.setFilled(true);
                } else {
                    c.setFilled(false);
                }
                c.setW(e.getX());
                c.setH(e.getY());
                c.setDirection();
            } else if (modus == 7) {
                boolean selected = false;
                DrawObject obj;

                if (mainObject != null) {
                    obj = mainObject;
                    int x_diff = e.getX() - (int) mainPoint.getX();
                    int y_diff = e.getY() - (int) mainPoint.getY();

                    int x = obj.getX();
                    int y = obj.getY();
                    obj.setX(obj.getX() + x_diff);
                    obj.setY(obj.getY() + y_diff);
                    if (obj instanceof Line) {
                        Line l = (Line) obj;
                        l.setEndX(l.getEndX() + x_diff);
                        l.setEndY(l.getEndY() + y_diff);
                    } else if (obj instanceof FreeDraw) {
                        FreeDraw f = (FreeDraw) obj;
                        for (int i2 = 0; i2 < f.pointList.size(); i2++) {
                            Point p = f.pointList.get(i2);
                            p.setLocation(p.x + x_diff, p.y + y_diff);
                        }
                    } else if (obj instanceof Rectangle) {
                        Rectangle r = (Rectangle) obj;
                        r.setW(r.getW() + x_diff);
                        r.setH(r.getH() + y_diff);
                    } else if (obj instanceof Ellipse) {
                        Ellipse r = (Ellipse) obj;
                        r.setW(r.getW() + x_diff);
                        r.setH(r.getH() + y_diff);
                    } else if (obj instanceof Text) {
                        Text t = (Text) obj;
                        t.setX(t.getX() + x_diff);
                        t.setY(t.getY() + y_diff);
                    }
                    mainPoint.setLocation(mainPoint.getX() + x_diff,
                            mainPoint.getY() + y_diff);
                }
            }
            repaint();
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            super.mouseReleased(e);

            image = getPicture();

        }

    }

}
