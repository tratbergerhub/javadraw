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
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.filechooser.FileSystemView;
import javax.swing.JColorChooser;

/**
 *
 * @author Tratberger Philip
 */
public class Application extends JFrame implements ActionListener {

    public static void main(String[] args) {
        Runnable gui = new Runnable() {

            @Override
            public void run() {
                try {
                    Application window = new Application();
                    window.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        SwingUtilities.invokeLater(gui);
    }

    final MyPanel panel;
    private JLabel statusBar;
    public static objectWindow ow;
    public FileManager fileManager = new FileManager();

    public static String resource = "ubersetzung.texte"; // Package + Prefix
    public static ResourceBundle bundle;

    String lastFile;

    //Window, menu, toolbar, gets created
    public Application() {
        super("JavaDraw - Tratberger - Unnamed");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        Container contentPane = getContentPane();

        panel = new MyPanel();
        JScrollPane scrollpane = new JScrollPane(panel);

        setPreferences();

        contentPane.add(scrollpane);
        ow = new objectWindow();

        JMenuBar menuBar = new JMenuBar();
        menuBar.add(createFileMenu());
        menuBar.add(createEditMenu());
        menuBar.add(createModeMenu());
        menuBar.add(createAnimationMenu());
        menuBar.add(createHelpMenu());
        add(createToolbar(), BorderLayout.NORTH);
        setJMenuBar(menuBar);

        statusBar = new JLabel("Punkt");
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        add(statusBar, BorderLayout.SOUTH);

        ow.setMyPanel(panel);
        panel.setJlist(ow.l);
        panel.setJTable(ow.t);

        fileManager.setPanel(panel);
        fileManager.setList(ow.l);

        Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            public void run() {
                try {
                    if (!panel.objects.isEmpty()) {
                        storePreferences();
                    }
                } catch (BackingStoreException ex) {
                    ex.printStackTrace();
                }
            }
        }));
    }

    public void changeTitle(String s) {
        String title = "JavaDraw - Tratberger - ";
        title += s;
        this.setTitle(title);
    }

    void storePreferences() throws BackingStoreException {
        Preferences prefs = Preferences.userNodeForPackage(getClass());

        prefs.putInt("size", panel.size);

        prefs.put("font-name", panel.font.getName());
        prefs.putInt("font-style", panel.font.getStyle());
        prefs.putInt("font-style", panel.font.getSize());

        prefs.putInt("width", this.getWidth());
        prefs.putInt("height", this.getHeight());

        Point location = this.getLocation();

        prefs.putInt("x-location", location.x);
        prefs.putInt("y-location", location.y);

        prefs.put("language", bundle.getLocale().getLanguage());

        File f = fileManager.getCurrentFile();

        if (f != null) {
            prefs.put("last-file", f.toString());
        } else {
            prefs.put("last-file", "");
        }

        prefs.flush();

    }

    void setPreferences() {
        Preferences prefs;

        prefs = Preferences.userNodeForPackage(getClass());

        panel.size = prefs.getInt("size", 20);

        this.setBounds(prefs.getInt("x-location", 100),
                prefs.getInt("y-location", 100),
                prefs.getInt("width", 800),
                prefs.getInt("height", 600));

        panel.font = new Font(prefs.get("font-name", "Comic Sans MS"),
                prefs.getInt("font-style", 0),
                prefs.getInt("font-size", panel.size + 10));

        String defaultLang = System.getProperty("user.language");

        this.bundle = ResourceBundle.getBundle(this.resource,
                new Locale(prefs.get("language", defaultLang)));

        lastFile = prefs.get("last-file", "no-file");
    }

    public void openLastFile() {
        Preferences prefs;

        prefs = Preferences.userNodeForPackage(getClass());

        File f = new File(prefs.get("last-file", ""));

        fileManager.openFile(f);

    }

    private void setCtrlAccelerator(JMenuItem mi, char acc) {
        KeyStroke ks = KeyStroke.getKeyStroke(acc, Event.CTRL_MASK);
        mi.setAccelerator(ks);
    }

    private void setShiftAccelerator(JMenuItem mi, char acc) {
        KeyStroke ks = KeyStroke.getKeyStroke(acc, Event.SHIFT_MASK);
        mi.setAccelerator(ks);
    }

    private void setCtrlShiftAccelerator(JMenuItem mi, char acc) {
        KeyStroke ks = KeyStroke.getKeyStroke(acc, Event.CTRL_MASK
                + Event.SHIFT_MASK);
        mi.setAccelerator(ks);
    }

    public void reset() {
        changeTitle("Unnamed");
        panel.objects.clear();
        fileManager.setFile(null);
        objectWindow.dlm.clear();
        objectWindow.refreshTable(null);
        repaint();
    }

    //sets up toolbar
    private JToolBar createToolbar() {
        JToolBar tbar = new JToolBar();

        Icon icon = new ImageIcon(getClass().getClassLoader().
                getResource("images/arrow.png"));
        JButton b = new JButton(icon);
        tbar.add(b);
        //b.addKeyListener(panel.kl);
        b.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                panel.modus = 7;
            }
        });

        icon = new ImageIcon(getClass().getClassLoader().
                getResource("images/point.png"));
        b = new JButton(icon);
        tbar.add(b);
        b.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                MyPanel.modus = 1;
                statusBar.setText(bundle.getString("punkt"));
            }
        });

        icon = new ImageIcon(getClass().getClassLoader().getResource("images/straight_line.png"));
        b = new JButton(icon);
        tbar.add(b);
        b.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                MyPanel.modus = 2;
                statusBar.setText(bundle.getString("linie"));
            }
        });

        icon = new ImageIcon(getClass().getClassLoader().
                getResource("images/free_line.png"));
        b = new JButton(icon);
        tbar.add(b);
        b.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                MyPanel.modus = 3;
                statusBar.setText(bundle.getString("freihand"));
            }
        });

        icon = new ImageIcon(getClass().getClassLoader().
                getResource("images/rectangle.png"));
        b = new JButton(icon);
        tbar.add(b);
        b.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                MyPanel.modus = 4;
                statusBar.setText(bundle.getString("rechteck"));
            }
        });

        icon = new ImageIcon(getClass().getClassLoader().
                getResource("images/ellipse.png"));
        b = new JButton(icon);
        tbar.add(b);
        b.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                MyPanel.modus = 5;
                statusBar.setText(bundle.getString("ellipse"));
            }
        });

        icon = new ImageIcon(getClass().getClassLoader().
                getResource("images/text.png"));
        b = new JButton(icon);
        tbar.add(b);
        b.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                MyPanel.modus = 6;
                statusBar.setText(bundle.getString("text"));
            }
        });

        tbar.addSeparator();

        icon = new ImageIcon(getClass().getClassLoader().
                getResource("images/objectWindow.png"));
        b = new JButton(icon);
        tbar.add(b);
        b.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ow.setVisible(true);
            }
        });

        tbar.addSeparator();

        icon = new ImageIcon(getClass().getClassLoader().
                getResource("images/pen_color.png"));
        b = new JButton(icon);
        tbar.add(b);
        b.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Color c = JColorChooser.showDialog(null, bundle.getString("colorchooser"), null);
                if (c != null) {
                    panel.color = c;
                }
            }
        });

        icon = new ImageIcon(getClass().getClassLoader().
                getResource("images/line_width.png"));
        b = new JButton(icon);
        tbar.add(b);
        b.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    int input;
                    input = Integer.parseInt(JOptionPane.
                            showInputDialog(bundle.getString("grösse_setzen")));
                    panel.size = input;
                } catch (NumberFormatException n) {
                    errorMessage();
                }
            }
        });

        icon = new ImageIcon(getClass().getClassLoader().
                getResource("images/font.png"));
        b = new JButton(icon);
        tbar.add(b);
        b.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Font f = JFontChooser.showDialog(
                        new Frame(), bundle.getString("fontchooser"), panel.font);
                if (f != null) {
                    panel.font = f;
                }
            }
        });

        icon = new ImageIcon(getClass().getClassLoader().
                getResource("images/fill_color.png"));
        b = new JButton(icon);
        tbar.add(b);
        b.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Color c = JColorChooser.showDialog(null, bundle.getString("fillcolorchooser"), null);
                if (c != null) {
                    panel.fillColor = c;
                }
            }
        });

        icon = new ImageIcon(getClass().getClassLoader().
                getResource("images/background_color.png"));
        b = new JButton(icon);
        tbar.add(b);
        b.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Color c = JColorChooser.showDialog(null, bundle.getString("backgroundcolorchooser"), null);
                if (c != null) {
                    panel.background = c;
                    repaint();
                }
            }
        });

        tbar.addSeparator();

        icon = new ImageIcon(getClass().getClassLoader().
                getResource("images/saveas.png"));
        b = new JButton(icon);
        tbar.add(b);
        b.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                fileManager.saveFile();
                repaint();
                changeTitle(fileManager.getCurrentFile().toString());
            }
        });

        icon = new ImageIcon(getClass().getClassLoader().
                getResource("images/open.png"));
        b = new JButton(icon);
        tbar.add(b);
        b.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                reset();
                fileManager.openFile();
                repaint();
            }
        });

        return tbar;

    }

    //sets up help menu
    private JMenu createHelpMenu() {
        JMenu ret = new JMenu(bundle.getString("hilfe"));
        ret.setMnemonic('H');
        JMenuItem mi;

        mi = new JMenuItem(bundle.getString("über"), 'n');

        mi.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0));
        mi.addActionListener(this);
        ret.add(mi);

        return ret;
    }

    //sets up file menu
    private JMenu createFileMenu() {
        JMenu ret = new JMenu(bundle.getString("datei"));
        ret.setMnemonic(bundle.getString("datei").charAt(0));
        JMenuItem mi;

        mi = new JMenuItem(bundle.getString("neu"), 'n');
        setCtrlAccelerator(mi, 'N');
        mi.addActionListener(this);
        ret.add(mi);

        mi = new JMenuItem(bundle.getString("öffnen"),
                bundle.getString("öffnen").charAt(0));
        setCtrlAccelerator(mi, 'O');
        mi.addActionListener(this);
        ret.add(mi);

        mi = new JMenuItem(bundle.getString("speichern"));
        setCtrlAccelerator(mi, 'S');
        mi.addActionListener(this);
        ret.add(mi);

        mi = new JMenuItem(bundle.getString("speichern_unter"));
        mi.addActionListener(this);
        ret.add(mi);

        mi = new JMenuItem(bundle.getString("export"));
        setCtrlAccelerator(mi, 'E');
        mi.addActionListener(this);
        ret.add(mi);

        mi = new JMenuItem(bundle.getString("print"));
        mi.addActionListener(this);
        ret.add(mi);

        mi = new JMenuItem(bundle.getString("open_last_file"));
        mi.addActionListener(this);
        ret.add(mi);

        ret.addSeparator();

        mi = new JMenuItem(bundle.getString("beenden"));
        setCtrlAccelerator(mi, 'Q');
        mi.addActionListener(this);
        ret.add(mi);
        return ret;
    }

    private JMenu createLanguageMenu() {
        JMenu ret = new JMenu(bundle.getString("sprache"));
        ret.setMnemonic(bundle.getString("sprache").charAt(0));
        JMenuItem mi;

        mi = new JMenuItem(bundle.getString("englisch"));
        mi.addActionListener(this);
        ret.add(mi);

        mi = new JMenuItem(bundle.getString("deutsch"));
        mi.addActionListener(this);
        ret.add(mi);

        return ret;
    }

    private JMenu createAnimationMenu() {
        JMenu ret = new JMenu(bundle.getString("animation"));
        ret.setMnemonic(bundle.getString("animation").charAt(0));
        JMenuItem mi;

        mi = new JMenuItem(bundle.getString("Start"));
        mi.addActionListener(this);
        ret.add(mi);

        mi = new JMenuItem(bundle.getString("Stop"));
        mi.addActionListener(this);
        ret.add(mi);

        return ret;
    }

    //Edit menu
    private JMenu createEditMenu() {
        JMenu ret = new JMenu(bundle.getString("edit"));
        ret.setMnemonic(bundle.getString("edit").charAt(0));

        JMenuItem mi;

        mi = new JMenuItem(bundle.getString("cut"));
        mi.addActionListener(this);
        this.setCtrlAccelerator(mi, 'X');
        ret.add(mi);

        mi = new JMenuItem(bundle.getString("copy"));
        mi.addActionListener(this);
        this.setCtrlAccelerator(mi, 'C');
        ret.add(mi);

        mi = new JMenuItem(bundle.getString("paste"));
        mi.addActionListener(this);
        this.setCtrlAccelerator(mi, 'V');
        ret.add(mi);

        mi = new JMenuItem(bundle.getString("undo"));
        mi.addActionListener(this);
        this.setCtrlAccelerator(mi, 'Z');
        ret.add(mi);

        mi = new JMenuItem(bundle.getString("redo"));
        mi.addActionListener(this);
        this.setCtrlAccelerator(mi, 'Y');
        ret.add(mi);

        mi = new JMenuItem(bundle.getString("delete"));
        mi.addActionListener(this);
        mi.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0));
        ret.add(mi);

        return ret;
    }

    /// Modus Menü
    private JMenu createModeMenu() {
        JMenu ret = new JMenu(bundle.getString("tools"));
        ret.setMnemonic(bundle.getString("tools").charAt(0));
        JMenuItem mi;

        // Select
        mi = new JMenuItem(bundle.getString("select"));
        mi.addActionListener(this);
        ret.add(mi);
        // Punkt        
        mi = new JMenuItem(bundle.getString("punkt"));
        mi.addActionListener(this);
        mi.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_P, 0));
        ret.add(mi);
        //Freihand
        mi = new JMenuItem(bundle.getString("freihand"));
        mi.addActionListener(this);
        mi.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F, 0));
        ret.add(mi);
        // Linie
        mi = new JMenuItem(bundle.getString("linie"));
        mi.addActionListener(this);
        mi.setAccelerator((KeyStroke.getKeyStroke(KeyEvent.VK_L, 0)));
        ret.add(mi);
        //Rechtecke
        mi = new JMenuItem(bundle.getString("rechteck"));
        mi.addActionListener(this);
        mi.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_R, 0));
        ret.add(mi);
        //Ellipsen
        mi = new JMenuItem(bundle.getString("ellipse"));
        mi.addActionListener(this);
        mi.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_E, 0));
        ret.add(mi);
        //Text
        mi = new JMenuItem(bundle.getString("text"));
        mi.addActionListener(this);
        mi.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_T, 0));
        ret.add(mi);

        mi = new JMenuItem(bundle.getString("farbe"));
        mi.addActionListener(this);
        ret.add(mi);

        mi = new JMenuItem(bundle.getString("füllfarbe"));
        mi.addActionListener(this);
        ret.add(mi);

        mi = new JMenuItem(bundle.getString("stroke"));
        mi.addActionListener(this);
        ret.add(mi);

        mi = new JMenuItem(bundle.getString("size"));
        mi.addActionListener(this);
        ret.add(mi);

        mi = new JMenuItem(bundle.getString("sprache"));
        mi.addActionListener(this);
        ret.add(mi);

        mi = new JMenuItem(bundle.getString("animation_time"));
        mi.addActionListener(this);
        ret.add(mi);

        return ret;
    }

    //performs action from the menus
    @Override
    public void actionPerformed(ActionEvent e) {
        String action = e.getActionCommand();
        if (action.equals(bundle.getString("beenden"))) {
            System.exit(0);
        }
        if (action.equals(bundle.getString("open_last_file"))) {
            if (!lastFile.equals("")) {
                reset();
                openLastFile();
                repaint();
                changeTitle(fileManager.getCurrentFile().toString());
            }
        } else if (action.equals(bundle.getString("neu"))) {
            reset();
        } else if (action.equals(bundle.getString("print"))) {
            new Thread(new PrintActionListener(panel.image)).start();
        } else if (action.equals(bundle.getString("export"))) {
            fileManager.exportFile();
        } else if (action.equals(bundle.getString("öffnen"))) {
            reset();
            fileManager.openFile();
            repaint();
        } else if (action.equals(bundle.getString("speichern"))) {
            fileManager.save();
            repaint();
            if (fileManager.getCurrentFile() != null) {
                this.changeTitle(fileManager.getCurrentFile().toString());
            }
        } else if (action.equals(bundle.getString("speichern_unter"))) {
            fileManager.saveFileAs();
            repaint();
            if (fileManager.getCurrentFile() != null) {
                this.changeTitle(fileManager.getCurrentFile().toString());
            }
        } else if (action.equals(bundle.getString("copy"))) {
            copy();
        } else if (action.equals(bundle.getString("paste"))) {
            paste();
            repaint();
        } else if (action.equals(bundle.getString("cut"))) {
            cut();
            repaint();
        } else if (action.equals(bundle.getString("undo"))) {
            undo();
            repaint();
        } else if (action.equals(bundle.getString("redo"))) {
            redo();
            repaint();
        } else if (action.equals(bundle.getString("delete"))) {
            ow.delete();
        } else if (action.equals(bundle.getString("sprache"))) {
            try {
                languageDialog();
            } catch (BackingStoreException bse) {
                bse.printStackTrace();
            }
        } else if (action.equals(bundle.getString("punkt"))) {
            statusBar.setText(bundle.getString("punkt"));
            MyPanel.modus = 1;
        } else if (action.equals(bundle.getString("linie"))) {
            statusBar.setText(bundle.getString("linie"));
            MyPanel.modus = 2;
        } else if (action.equals(bundle.getString("freihand"))) {
            statusBar.setText(bundle.getString("freihand"));
            MyPanel.modus = 3;
        } else if (action.equals(bundle.getString("rechteck"))) {
            statusBar.setText(bundle.getString("rechteck"));
            MyPanel.modus = 4;
        } else if (action.equals(bundle.getString("ellipse"))) {
            statusBar.setText(bundle.getString("ellipse"));
            MyPanel.modus = 5;
        } else if (action.equals(bundle.getString("text"))) {
            statusBar.setText(bundle.getString("text"));
            MyPanel.modus = 6;
        } else if (action.equals(bundle.getString("Start"))) {
            panel.animation();
        } else if (action.equals(bundle.getString("Stop"))) {
            panel.stopAnimation();
        } else if (action.equals(bundle.getString("animation_time"))) {
            animationTimeDialog();
        } else if (action.equals(bundle.getString("size"))) {
            canvasSizeDialog();
        } else if (action.equals(bundle.getString("stroke"))) {
            strokeDialog();
        } else if (action.equals(bundle.getString("über"))) {
            JOptionPane.showMessageDialog(this, "JavaDraw \n "
                    + "Versionsnummer: v1.7.0 \n "
                    + "Autor(en): Tratberger Philip \n "
                    + "3AHIF");
        }
    }

    public void languageDialog() throws BackingStoreException {
        Object[] options
                = {bundle.getString("englisch"), bundle.getString("deutsch"), "Cancel"};

        int selected = JOptionPane.showOptionDialog(null,
                bundle.getString("sprache"), bundle.getString("sprache"),
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null, options, options[0]);

        if (selected == 0) {
            changeLanguage("en");
        } else if (selected == 1) {
            changeLanguage("de");
        } else {
            //errorMessage();
        }

    }

    public void changeLanguage(String lang) throws BackingStoreException {
        //storePreferences();
        Preferences prefs = Preferences.userNodeForPackage(getClass());
        prefs.put("language", lang);
        setVisible(false);
        ow.setVisible(false);
        new Application().setVisible(true);
        for (int i = 0; i < panel.objects.size(); i++) {
            objectWindow.dlm.addElement(panel.objects.get(i));
        }
    }

    public void animationTimeDialog() {
        try {
            int input;
            input = Integer.parseInt(JOptionPane.showInputDialog(bundle.getString("animation_time")));

            if (input > 0) {
                panel.animationTime = input;
            } else {
                //errorMessage();
            }
        } catch (NumberFormatException n) {
            errorMessage();
        }
    }

    public void canvasSizeDialog() {
        //int height = -1;
        //int width = -1;

        JTextField widthField = new JTextField();
        JTextField heightField = new JTextField();

        Object[] message = {"Width", widthField,
            "Height", heightField};

        JOptionPane pane = new JOptionPane(message,
                JOptionPane.PLAIN_MESSAGE,
                JOptionPane.OK_CANCEL_OPTION);
        pane.createDialog(null, bundle.getString("size")).setVisible(true);

        try {
            int width = Integer.parseInt(widthField.getText());
            int height = Integer.parseInt(heightField.getText());

            if (width > 0 && height > 0) {
                //this.setSize(width, height);
                this.setBounds(100, 100, width, height);
            }

        } catch (NumberFormatException n) {
            errorMessage();
        }
    }

    public void strokeDialog() {
        try {
            int input;
            input = Integer.parseInt(JOptionPane.showInputDialog(bundle.getString("grösse_setzen")));
            panel.size = input;
        } catch (NumberFormatException n) {
            errorMessage();
        }
    }

    public void copy() {
        if (panel.jlist.getSelectedIndex() != -1) {
            panel.clipboard = panel.objects.get(panel.jlist.getSelectedIndex());
        }
    }

    public void paste() {
        if (panel.clipboard != null) {
            DrawObject obj = panel.clipboard;
            int x_diff = (int) panel.currentPoint.getX() - obj.getX();
            int y_diff = (int) panel.currentPoint.getY() - obj.getY();

            if (panel.clipboard instanceof Points) {
                Points p = (Points) obj;
                panel.objects.add(new Points((int) panel.currentPoint.getX(),
                        (int) panel.currentPoint.getY(),
                        new BasicStroke(p.getStroke(), p.getStroke_cap(),
                                p.getStroke_join()), p.getColor()));
            } else if (panel.clipboard instanceof Line) {
                Line l = (Line) obj;
                int endX = l.getEndX() + x_diff;
                int endY = l.getEndY() + y_diff;

                panel.objects.add(new Line((int) panel.currentPoint.getX(),
                        (int) panel.currentPoint.getY(), endX, endY,
                        new BasicStroke(l.getStroke(), l.getStroke_cap(),
                                l.getStroke_join()), l.getColor()));
            } else if (obj instanceof FreeDraw) {
                FreeDraw f = (FreeDraw) obj;
                FreeDraw f2 = new FreeDraw(f.getFirstX(), f.getFirstY(),
                        new BasicStroke(f.getStroke(), f.getStroke_cap(),
                                f.getStroke_join()), f.getColor());
                for (int i2 = 0; i2 < f.pointList.size(); i2++) {
                    Point p = f.pointList.get(i2);
                    Point p2 = new Point(p.x + x_diff, p.y + y_diff);
                    f2.pointList.add(p2);
                }
                panel.objects.add(f2);
            } else if (obj instanceof Rectangle) {

                Rectangle r = (Rectangle) obj;;
                Rectangle r2 = new Rectangle((int) panel.currentPoint.getX(),
                        (int) panel.currentPoint.getY(), r.getW() + x_diff,
                        r.getH() + y_diff, new BasicStroke(r.getStroke(),
                        r.getStroke_cap(), r.getStroke_join()), r.getColor(),
                        r.getFillColor());
                r2.setFilled(r.isFilled());
                r2.setSquare(r.isSquare());
                System.out.println(r2.isSquare());
                panel.objects.add(r2);
            } else if (obj instanceof Ellipse) {
                Ellipse r = (Ellipse) obj;
                System.out.println(r.getFillColor().toString());
                Ellipse r2 = new Ellipse((int) panel.currentPoint.getX(),
                        (int) panel.currentPoint.getY(), r.getW(), r.getH(),
                        new BasicStroke(r.getStroke(), r.getStroke_cap(),
                                r.getStroke_join()), r.getColor(), r.getFillColor());
                System.out.println(y_diff);
                r2.setW(r.getW() + x_diff);
                r2.setH(r.getH() + y_diff);
                r2.setFilled(r.isFilled());
                r2.setSquare(r.isSquare());
                panel.objects.add(r2);
            } else if (obj instanceof Text) {
                Text p = (Text) obj;
                panel.objects.add(new Text(p.getS(),
                        (int) panel.currentPoint.getX(),
                        (int) panel.currentPoint.getY(),
                        new BasicStroke(p.getStroke(), p.getStroke_cap(),
                                p.getStroke_join()), p.getColor(), p.getFont()));
            }
            repaint();
        }
    }

    public void errorMessage() {
        JOptionPane.showMessageDialog(null,
                "An Error Occured",
                "Error",
                JOptionPane.WARNING_MESSAGE);

    }

    public void cut() {
        if (panel.jlist.getSelectedIndex() != -1) {
            panel.clipboard = MyPanel.objects.get(panel.jlist.getSelectedIndex());
            MyPanel.objects.remove(panel.jlist.getSelectedIndex());
            objectWindow.dlm.remove(panel.jlist.getSelectedIndex());
            panel.jlist.setSelectedIndex(-1);
            objectWindow.refreshTable(null);
            repaint();
        }
    }

    public void undo() {
        if (MyPanel.objects.size() > 0) {
            MyPanel.undoList.add(MyPanel.objects.get(MyPanel.objects.size() - 1));
            MyPanel.objects.remove(MyPanel.objects.size() - 1);
            objectWindow.dlm.remove(MyPanel.objects.size());
            repaint();
        }
    }

    public void redo() {
        if (MyPanel.undoList.size() > 0) {
            MyPanel.objects.add(MyPanel.undoList.get(MyPanel.undoList.size() - 1));
            objectWindow.dlm.addElement(MyPanel.objects.get(MyPanel.objects.size() - 1));
            MyPanel.undoList.remove(MyPanel.undoList.size() - 1);
            repaint();
        }
    }
}
