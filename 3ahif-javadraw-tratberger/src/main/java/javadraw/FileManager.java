package javadraw;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;
import javax.swing.JFileChooser;
import javax.swing.JList;
import javax.swing.filechooser.FileFilter;
import javax.imageio.ImageIO;

public class FileManager {

    private MyPanel panel;
    private JList list;

    private File currentFile = null;
    private String savingDirectory;

    private static BufferedImage picture;

    public void setList(JList l) {
        list = l;
    }

    public void setPanel(MyPanel panel) {
        this.panel = panel;
    }

    public void setFile(File f) {
        currentFile = f;
    }

    public File getCurrentFile() {
        return currentFile;
    }

    public void saveFileAs() {

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(Application.bundle.getString("speichern_unter"));
        chooser.setSelectedFile(new File("javadraw.json"));
        int returnWert = chooser.showSaveDialog(null);
        if (returnWert == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            currentFile = file;
            String currentFileString = file.toString() + ".json";
            try {
                Gson gson = new Gson();
                String s;
                String testFile = file.toString();
                if (testFile.contains(".json")) {
                    FileWriter writer = new FileWriter(file);
                    for (DrawObject e : panel.objects) {
                        s = gson.toJson(e);
                        writer.write(s + "\n");
                    }
                    writer.flush();
                    writer.close();
                } else {
                    System.out.println(Application.bundle.getString("kein_json"));
                }
            } catch (IOException e) {
            }
        }
    }

    public void saveFile() {
        try {
            Gson gson = new Gson();
            String s;
            FileWriter writer = new FileWriter(currentFile);
            for (DrawObject e : panel.objects) {
                s = gson.toJson(e);
                writer.write(s + "\n");
            }

            writer.flush();
            writer.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void save() {
        if (currentFile == null) {
            saveFileAs();
        } else {
            saveFile();
        }
    }

    public void openFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(Application.bundle.getString("datei_öffnen"));
        int returnWert = chooser.showOpenDialog(null);
        if (returnWert == JFileChooser.APPROVE_OPTION) {
            File selectedFile = chooser.getSelectedFile();
            try {
                Scanner sc = new Scanner(selectedFile);
                Gson gson = new Gson();
                String stringObject = "";
                java.lang.reflect.Type type;
                while (sc.hasNextLine()) {
                    stringObject = sc.nextLine();
                    if (stringObject.contains("Point")) {
                        type = new TypeToken<Points>() {
                        }.getType();
                        Points object = gson.fromJson(stringObject, type);
                        panel.objects.add(object);
                    } else if (stringObject.contains("Line")) {
                        type = new TypeToken<Line>() {
                        }.getType();
                        Line object = gson.fromJson(stringObject, type);
                        panel.objects.add(object);
                    } else if (stringObject.contains("FreeDraw")) {
                        type = new TypeToken<FreeDraw>() {
                        }.getType();
                        FreeDraw object = gson.fromJson(stringObject, type);
                        panel.objects.add(object);
                    } else if (stringObject.contains("Rectangle")) {
                        type = new TypeToken<Rectangle>() {
                        }.getType();
                        Rectangle object = gson.fromJson(stringObject, type);
                        panel.objects.add(object);
                    } else if (stringObject.contains("Ellipse")) {
                        type = new TypeToken<Ellipse>() {
                        }.getType();
                        Ellipse object = gson.fromJson(stringObject, type);
                        panel.objects.add(object);
                    } else if (stringObject.contains("Text")) {
                        type = new TypeToken<Text>() {
                        }.getType();
                        Text object = gson.fromJson(stringObject, type);
                        panel.objects.add(object);
                    }
                }
                for (int i = 0; i < MyPanel.objects.size(); i++) {
                    objectWindow.dlm.addElement(MyPanel.objects.get(i));
                }
                list.setSelectedIndex(MyPanel.objects.size() - 1);
            } catch (JsonSyntaxException | FileNotFoundException e) {
                System.out.println(Application.bundle.getString("nicht_gelesen"));
            }
        }
    }

    public void openFile(File file) {
        try {
            Scanner sc = new Scanner(file);
            Gson gson = new Gson();
            String stringObject = "";
            java.lang.reflect.Type type;
            while (sc.hasNextLine()) {
                stringObject = sc.nextLine();
                if (stringObject.contains("Point")) {
                    type = new TypeToken<Points>() {
                    }.getType();
                    Points object = gson.fromJson(stringObject, type);
                    panel.objects.add(object);
                } else if (stringObject.contains("Line")) {
                    type = new TypeToken<Line>() {
                    }.getType();
                    Line object = gson.fromJson(stringObject, type);
                    panel.objects.add(object);
                } else if (stringObject.contains("FreeDraw")) {
                    type = new TypeToken<FreeDraw>() {
                    }.getType();
                    FreeDraw object = gson.fromJson(stringObject, type);
                    panel.objects.add(object);
                } else if (stringObject.contains("Rectangle")) {
                    type = new TypeToken<Rectangle>() {
                    }.getType();
                    Rectangle object = gson.fromJson(stringObject, type);
                    panel.objects.add(object);
                } else if (stringObject.contains("Ellipse")) {
                    type = new TypeToken<Ellipse>() {
                    }.getType();
                    Ellipse object = gson.fromJson(stringObject, type);
                    panel.objects.add(object);
                } else if (stringObject.contains("Text")) {
                    type = new TypeToken<Text>() {
                    }.getType();
                    Text object = gson.fromJson(stringObject, type);
                    panel.objects.add(object);
                }
            }
            for (int i = 0; i < MyPanel.objects.size(); i++) {
                objectWindow.dlm.addElement(MyPanel.objects.get(i));
            }
            list.setSelectedIndex(MyPanel.objects.size() - 1);

            currentFile = file;
        } catch (JsonSyntaxException | FileNotFoundException e) {
            System.out.println(Application.bundle.getString("nicht_gelesen"));
        }
    }

    public void exportFile() {
        if (MyPanel.image != null) {
            JFileChooser chooser = new JFileChooser(savingDirectory);
            chooser.setDialogTitle("Export");
            chooser.setSelectedFile(new File("javadraw.png"));
            int rueckgabeWert = chooser.showSaveDialog(null);
            if (rueckgabeWert == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                String currentFileString = file.toString();
                currentFile = new File(currentFileString);
                picture = MyPanel.image;
                try {
                    ImageIO.write(picture, "png", currentFile);
                } catch (IOException e) {
                    System.out.println("IOException occured :(");
                }
            }
        }
    }
}
