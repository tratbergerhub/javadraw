package javadraw;

/*
 * Tratberger Philip 3AHIF
 * 3ahif-javadraw-tratberger
 * https://gitlab.htlwrn.ac.at/3ahif-javadraw-tratberger
 */
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Collections;
import java.util.ResourceBundle;
import javax.swing.AbstractAction;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.event.ListSelectionListener;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javadraw.Application;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.KeyStroke;

/**
 *
 * @author Emilw
 */
public class objectWindow extends JDialog {

    JList l;
    public static DefaultListModel dlm;
    JPanel p;
    JScrollPane lp;
    JScrollPane tp;
    public MyPanel myp;
    JTable t;
    public static DefaultTableModel dtm;

    public objectWindow() {
        setResizable(false);
        setDefaultCloseOperation(2);
        setTitle(Application.bundle.getString("zeichenobjekte"));
        setSize(200, 485);
        //dialog.setLocationRelativeTo(null);
        setLocation(300, 250);
        p = new JPanel();
        createList();
        createButtons();
        createTable();
        add(p);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                setVisible(false);
            }
        });

        dtm.addTableModelListener(new TableModelListener() {

            @Override
            public void tableChanged(TableModelEvent e) {
                int row = e.getFirstRow();
                int column = e.getColumn();

                if (column == 1 && row >= 0) {
                    Object data = dtm.getValueAt(row, column);
                    String dataString = data.toString();
                    DrawObject obj = MyPanel.objects.get(l.getSelectedIndex());
                    if (row == 0) {
                        obj.setName((String) data);
                        l.repaint();
                    } else if (row == 2) {
                        BasicStroke b = new BasicStroke(obj.getStroke(),
                                obj.getStroke_cap(), obj.getStroke_join());
                        String s = (String) data;
                        try {
                            int i = Integer.parseInt(s);
                            int arg1 = b.getEndCap();
                            int arg2 = b.getLineJoin();
                            obj.setStroke(new BasicStroke(i, arg1, arg2));
                        } catch (NumberFormatException e2) {
                        }
                    }
                    if (obj instanceof Points) {
                        if (row == 3) {
                            Points p = (Points) obj;
                            try {
                                int x = Integer.parseInt(dataString);
                                p.setX(x);
                            } catch (NumberFormatException e3) {
                            }
                        } else if (row == 4) {
                            Points p = (Points) obj;
                            try {
                                int y = Integer.parseInt(dataString);
                                p.setY(y);
                            } catch (NumberFormatException e3) {
                            }
                        }
                    } else if (obj instanceof Line) {
                        if (row == 3) {
                            Line line = (Line) obj;
                            try {
                                int x = Integer.parseInt(dataString);
                                line.setX(x);
                            } catch (NumberFormatException e3) {
                            }
                        } else if (row == 4) {
                            Line line = (Line) obj;
                            try {
                                int y = Integer.parseInt(dataString);
                                line.setY(y);
                            } catch (NumberFormatException e3) {
                            }
                        } else if (row == 5) {
                            Line line = (Line) obj;
                            try {
                                int x2 = Integer.parseInt(dataString);
                                line.setEndX(x2);
                            } catch (NumberFormatException e3) {
                            }
                        } else if (row == 6) {
                            Line line = (Line) obj;
                            try {
                                int y2 = Integer.parseInt(dataString);
                                line.setEndY(y2);
                            } catch (NumberFormatException e3) {
                            }
                        }
                    } else if (obj instanceof FreeDraw) {
                        FreeDraw f = (FreeDraw) obj;
                        if (row == 3) {
                            try {
                                int x = Integer.parseInt(dataString);
                                int difference = x - f.getFirstX();
                                for (int i = 0; i < f.pointList.size(); i++) {
                                    double xP = f.pointList.get(i).getX();
                                    double yP = f.pointList.get(i).getY();
                                    f.pointList.get(i).setLocation(xP + difference, yP);
                                }
                            } catch (NumberFormatException e3) {
                            }
                        } else if (row == 4) {
                            try {
                                int y = Integer.parseInt(dataString);
                                int difference = y - f.getFirstY();
                                for (int i = 0; i < f.pointList.size(); i++) {
                                    double xP = f.pointList.get(i).getX();
                                    double yP = f.pointList.get(i).getY();
                                    f.pointList.get(i).setLocation(xP, yP + difference);
                                }
                            } catch (NumberFormatException e3) {
                            }
                        }
                    } else if (obj instanceof Rectangle) {
                        if (row == 3) {
                            Rectangle rectangle = (Rectangle) obj;
                            try {
                                int x1 = Integer.parseInt(dataString);
                                rectangle.setX(x1);
                            } catch (NumberFormatException e3) {
                            }
                        } else if (row == 4) {
                            Rectangle rectangle = (Rectangle) obj;
                            try {
                                int y1 = Integer.parseInt(dataString);
                                rectangle.setY(y1);
                            } catch (NumberFormatException e3) {
                            }
                        } else if (row == 5) {
                            Rectangle rectangle = (Rectangle) obj;
                            try {
                                int w1 = Integer.parseInt(dataString);
                                rectangle.setW(w1);
                            } catch (NumberFormatException e3) {
                            }
                        } else if (row == 6) {
                            Rectangle rectangle = (Rectangle) obj;
                            try {
                                int h1 = Integer.parseInt(dataString);
                                rectangle.setH(h1);
                            } catch (NumberFormatException e3) {
                            }
                        }
                    } else if (obj instanceof Ellipse) {
                        if (row == 3) {
                            Ellipse el = (Ellipse) obj;
                            try {
                                int x2 = Integer.parseInt(dataString);
                                el.setX(x2);
                            } catch (NumberFormatException e3) {
                            }
                        } else if (row == 4) {
                            Ellipse el = (Ellipse) obj;
                            try {
                                int y2 = Integer.parseInt(dataString);
                                el.setY(y2);
                            } catch (NumberFormatException e3) {
                            }
                        } else if (row == 5) {
                            Ellipse el = (Ellipse) obj;
                            try {
                                int w2 = Integer.parseInt(dataString);
                                el.setW(w2);
                            } catch (NumberFormatException e3) {
                            }
                        } else if (row == 6) {
                            Ellipse el = (Ellipse) obj;
                            try {
                                int h2 = Integer.parseInt(dataString);
                                el.setH(h2);
                            } catch (NumberFormatException e3) {
                            }
                        }
                    } else if (obj instanceof Text) {
                        if (row == 2) {
                            Text t = (Text) obj;
                            try {
                                Font f = t.getFont();
                                int stroke = Integer.parseInt(dataString);
                                Font f2 = new Font(f.getName(), f.getStyle(),
                                        stroke);
                                t.setFont(f2);
                            } catch (NumberFormatException e3) {
                            }
                        } else if (row == 4) {
                            Text t = (Text) obj;
                            t.setS(dataString);
                        } else if (row == 5) {
                            Text t = (Text) obj;
                            try {
                                int x3 = Integer.parseInt(dataString);
                                t.setX(x3);
                            } catch (NumberFormatException e3) {
                            }
                        } else if (row == 6) {
                            Text t = (Text) obj;
                            try {
                                int y3 = Integer.parseInt(dataString);
                                t.setY(y3);
                            } catch (NumberFormatException e3) {
                            }
                        }
                    }
                }
            }
        });

    }

    public void createTable() {
        dtm = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int col) {
                if (col == 1) {
                    return true;
                }
                return false;
            }
        };
        t = new JTable(dtm);
        dtm.addColumn(Application.bundle.getString("attribut"));
        dtm.addColumn(Application.bundle.getString("wert"));
        t.setVisible(true);
        t.getTableHeader().setReorderingAllowed(false);
        tp = new JScrollPane(t);
        tp.setPreferredSize(new Dimension(180, 200));
        p.add(tp);
        t.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = t.rowAtPoint(e.getPoint());
                int column = t.columnAtPoint(e.getPoint());
                DrawObject obj = MyPanel.objects.get(l.getSelectedIndex());
                if (column == 1 && row == 3) {
                    if (obj instanceof Text) {
                        Text t = (Text) obj;
                        Font f = JFontChooser.showDialog(new Frame(),
                                Application.bundle.getString("fontchooser"), t.getFont());
                        if (f != null) {
                            t.setFont(f);
                        }
                    }
                } else if (column == 1 && row == 1) {
                    Color color = JColorChooser.showDialog(null,
                            Application.bundle.getString("colorchooser"), null);
                    if (color != null) {
                        obj.setColor(color);
                        myp.repaint();
                        t.repaint();
                    }
                } else if (column == 1 && row == 7) {
                    if (obj instanceof Ellipse) {
                        Ellipse el = (Ellipse) obj;
                        Color color = JColorChooser.showDialog(null,
                                Application.bundle.getString("fillcolorchooser"), null);
                        if (color != null) {
                            el.setFillColor(color);
                            myp.repaint();
                            t.repaint();
                        }
                    } else if (obj instanceof Rectangle) {
                        Rectangle el = (Rectangle) obj;
                        Color color = JColorChooser.showDialog(null,
                                Application.bundle.getString("fillcolorchooser"), null);
                        if (color != null) {
                            el.setFillColor(color);
                            myp.repaint();
                            t.repaint();
                        }
                    }
                }
            }
        });
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table,
                    Object value, boolean isSelected, boolean hasFocus,
                    int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value,
                        isSelected, hasFocus, row, column);

                if (row == 1 && column == 1) {
                    this.setText("");
                    Color color = (Color) value;
                    c.setForeground(color);
                    c.setBackground(color);
                    if (l.getSelectedIndex() != -1) {
                        objectWindow.refreshTable(
                                MyPanel.objects.get(l.getSelectedIndex()));
                    }
                } else if (row == 7 && column == 1 && l.getSelectedIndex() != -1) {
                    DrawObject obj = MyPanel.objects.get(l.getSelectedIndex());
                    if (obj instanceof Ellipse) {
                        Ellipse e = (Ellipse) obj;
                        if (e.isFilled()) {
                            setText("");
                            c.setBackground(e.getFillColor());
                            c.setForeground(e.getFillColor());
                        } else {
                            setText("/");
                        }
                    } else if (obj instanceof Rectangle) {
                        Rectangle e = (Rectangle) obj;
                        if (e.isFilled()) {
                            this.setText("");
                            c.setBackground(e.getFillColor());
                            c.setForeground(e.getFillColor());
                        } else {
                            setText("/");
                        }
                    }
                } else {
                    c.setBackground(Color.white);
                    c.setForeground(Color.black);
                }
                //myp.repaint();
                t.repaint();
                return this;
            }
        });
    }

    public static void refreshTable(DrawObject drawObj) {
        for (int i = objectWindow.dtm.getRowCount() - 1; i > - 1; i--) {
            objectWindow.dtm.removeRow(i);
        }

        if (drawObj == null) {
            return;
        }

        if (MyPanel.objects.size() > 0) {

            BasicStroke b = new BasicStroke(drawObj.getStroke(),
                    drawObj.getStroke_cap(), drawObj.getStroke_join());
            int stroke = (int) b.getLineWidth();

            objectWindow.dtm.addRow(new Object[]{
                Application.bundle.getString("name"), drawObj.getName()});
            objectWindow.dtm.addRow(new Object[]{
                Application.bundle.getString("farbe"), drawObj.getColor()});
            objectWindow.dtm.addRow(new Object[]{
                Application.bundle.getString("stroke"), stroke});
            if (drawObj instanceof Points) {
                Points p = (Points) drawObj;
                objectWindow.dtm.addRow(new Object[]{"X", p.getX()});
                objectWindow.dtm.addRow(new Object[]{"Y", p.getY()});
            } else if (drawObj instanceof Line) {
                Line l = (Line) drawObj;
                objectWindow.dtm.addRow(new Object[]{
                    Application.bundle.getString("x_start"), l.getX()});
                objectWindow.dtm.addRow(new Object[]{
                    Application.bundle.getString("y_start"), l.getY()});
                objectWindow.dtm.addRow(new Object[]{
                    Application.bundle.getString("x_ende"), l.getEndX()});
                objectWindow.dtm.addRow(new Object[]{
                    Application.bundle.getString("y_ende"), l.getEndY()});
            } else if (drawObj instanceof FreeDraw) {
                FreeDraw f = (FreeDraw) drawObj;
                objectWindow.dtm.addRow(new Object[]{"X", f.getFirstX()});
                objectWindow.dtm.addRow(new Object[]{"Y", f.getFirstY()});
            } else if (drawObj instanceof Rectangle) {
                Rectangle r = (Rectangle) drawObj;
                objectWindow.dtm.addRow(new Object[]{"X", r.getX()});
                objectWindow.dtm.addRow(new Object[]{"Y", r.getY()});
                objectWindow.dtm.addRow(new Object[]{"X2", r.getW()});
                objectWindow.dtm.addRow(new Object[]{"Y2", r.getH()});
                objectWindow.dtm.addRow(new Object[]{
                    Application.bundle.getString("füllfarbe"), drawObj.getColor()});
            } else if (drawObj instanceof Ellipse) {
                Ellipse e = (Ellipse) drawObj;
                objectWindow.dtm.addRow(new Object[]{"X", e.getX()});
                objectWindow.dtm.addRow(new Object[]{"Y", e.getY()});
                objectWindow.dtm.addRow(new Object[]{"X2", e.getW()});
                objectWindow.dtm.addRow(new Object[]{"Y2", e.getH()});
                objectWindow.dtm.addRow(new Object[]{
                    Application.bundle.getString("füllfarbe"), drawObj.getColor()});
            } else if (drawObj instanceof Text) {
                Text t = (Text) drawObj;
                Font f = t.getFont();
                objectWindow.dtm.removeRow(2);
                objectWindow.dtm.addRow(new Object[]{
                    Application.bundle.getString("stroke"), f.getSize()});
                objectWindow.dtm.addRow(new Object[]{
                    Application.bundle.getString("schriftart"), f.getName()});
                objectWindow.dtm.addRow(new Object[]{
                    Application.bundle.getString("inhalt"), t.getS()});
                objectWindow.dtm.addRow(new Object[]{"X", t.getX()});
                objectWindow.dtm.addRow(new Object[]{"Y", t.getY()});
            }
        }
    }

    public void createList() {
        dlm = new DefaultListModel();
        l = new JList(dlm);
        l.setCellRenderer(new ObjectListCellRenderer());
        lp = new JScrollPane(l);
        lp.setViewportView(l);
        lp.setPreferredSize(new Dimension(180, 200));
        p.add(lp);

        l.setBackground(getBackground());
        l.setBorder(null);
        lp.setBorder(null);
    }

    public void createButtons() {
        JButton up = new JButton(new ImageIcon(getClass().getClassLoader().
                getResource("images/up.png")));
        up.setPreferredSize(new Dimension(getWidth() / 3 - 10, 30));
        up.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!l.isSelectionEmpty() && l.getSelectedIndex() != 0) {
                    int index = l.getSelectedIndex();
                    Collections.swap(MyPanel.objects, index, index - 1);
                    Object index1 = MyPanel.objects.get(index - 1);
                    Object index2 = MyPanel.objects.get(index);

                    dlm.setElementAt(index2, index);
                    dlm.setElementAt(index1, index - 1);

                    l.setSelectedIndex(index - 1);
                    myp.repaint();
                }
            }
        });
        p.add(up);

        JButton down = new JButton(new ImageIcon(getClass().getClassLoader().
                getResource("images/down.png")));
        down.setPreferredSize(new Dimension(getWidth() / 3 - 10, 30));
        down.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!l.isSelectionEmpty()
                        && l.getSelectedIndex() != MyPanel.objects.size() - 1) {
                    int index = l.getSelectedIndex();
                    Collections.swap(MyPanel.objects, index, index + 1);
                    Object index1 = MyPanel.objects.get(index + 1);
                    Object index2 = MyPanel.objects.get(index);

                    dlm.setElementAt(index2, index);
                    dlm.setElementAt(index1, index + 1);

                    l.setSelectedIndex(index + 1);
                    myp.repaint();
                }
            }
        });

        p.add(down);

        JButton del = new JButton(new ImageIcon(getClass().getClassLoader().
                getResource("images/delete.png")));
        del.setPreferredSize(new Dimension(getWidth() / 3 - 10, 30));

        del.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).
                put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "DELETE");

        Action action = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                delete();
            }
        };
        del.getActionMap().put("DELETE", action);
        del.addActionListener(action);

        del.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                delete();
            }
        });
        p.add(del);

    }

    public void setMyPanel(MyPanel p) {
        myp = p;
    }

    public void delete() {
        if (!l.isSelectionEmpty()) {
            int index = l.getSelectedIndex();
            MyPanel.objects.remove(index);

            dlm.remove(index);
            if (index != 0) {
                l.setSelectedIndex(index - 1);
                refreshTable(MyPanel.objects.get(l.getSelectedIndex()));
            } else {
                l.setSelectedIndex(0);
                for (int i = objectWindow.dtm.getRowCount() - 1; i > - 1; i--) {
                    objectWindow.dtm.removeRow(i);
                }
            }
            myp.repaint();
        }
    }
}
