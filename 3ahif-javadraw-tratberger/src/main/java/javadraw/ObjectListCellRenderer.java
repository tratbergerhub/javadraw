package javadraw;

/*
 * Tratberger Philip 3AHIF
 * 3ahif-javadraw-tratberger
 * https://gitlab.htlwrn.ac.at/3ahif-javadraw-tratberger
 */
import java.awt.BasicStroke;
import java.awt.Color;
import javax.swing.JLabel;
import javax.swing.JList;
import java.awt.Component;
import javax.swing.ListCellRenderer;

/**
 *
 * @author Tratberger Philip   
 */
public class ObjectListCellRenderer extends JLabel
        implements ListCellRenderer {

    @Override
    public Component getListCellRendererComponent(JList arg0, Object arg1, int arg2, boolean isSelected, boolean hasFocus) {

        DrawObject drawObj = (DrawObject) arg1;

        this.setText(drawObj.getName());

        if (isSelected) {
            this.setBackground(Color.blue);
            this.setForeground(Color.blue);
            objectWindow.refreshTable(drawObj);
        } else {
            this.setBackground(Color.black);
            this.setForeground(Color.black);
        }
        return this;
    }

}
