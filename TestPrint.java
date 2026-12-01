
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.print.PrinterException;
import java.text.MessageFormat;

public class TestPrint {
    public static void main(String[] args) {
        String[] zutabeak = {\"ID\", \"Name\"};
        DefaultTableModel model = new DefaultTableModel(zutabeak, 0);
        model.addRow(new Object[]{\"1\", \"Test\"});
        JTable table = new JTable(model);
        try {
            table.print(JTable.PrintMode.FIT_WIDTH, new MessageFormat(\"Header\"), new MessageFormat(\"Footer\"));
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.exit(0);
    }
}
