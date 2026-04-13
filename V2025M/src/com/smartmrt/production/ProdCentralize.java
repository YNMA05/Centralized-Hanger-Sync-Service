/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.smartmrt.production;

import com.smartmrt.AppLogger;
import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import com.toedter.calendar.JDateChooser;
import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;
import java.util.*;
import java.util.Set.*;
import java.text.*;
import java.io.File;
import java.sql.*;  //import all the JDBC classes
import javax.swing.border.*;
import javax.swing.table.*;
import com.jgoodies.forms.layout.*;
import com.jgoodies.forms.builder.*;
import com.jgoodies.forms.factories.*;
import com.jgoodies.swing.panels.SimpleInternalFrame;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import org.jfree.chart.*;
import java.util.Collections;
import javax.swing.*;
import java.awt.*;
import java.awt.*;
import java.io.FileWriter;
import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;
import java.util.Vector;
import java.util.stream.Collectors;



public class ProdCentralize extends JPanel {

    private SimpleInternalFrame mainFrame;
    private JTable table;
    private DefaultTableModel model;
    private JDateChooser fromDate;
    private JDateChooser toDate;
    private JComboBox<String> cmbLine;
    private JComboBox<String> cmbShift;
    private JLabel lblCount, lblCount1;
    private JTable detailTable;
    private JTable opTable;
    private String selectedProdId;
    private String selectedDesignId;
    private String OpcodeValue;
    private String OpDescValue;
    //private JTable opTable;
    private DefaultTableModel detailModel;
    private DefaultTableModel opModel;
    //private JFrame frame;
    private Set<Integer> checkedRows = new HashSet<>();
    private List<String> selectedProdIds = new ArrayList<>();
    private List<String> selectedDesignCodes = new ArrayList<>();
    
   public ProdCentralize() {

    initComponents();   // ? MUST FIRST
    loadLines();        // DB load AFTER combo exists

    setLayout(new BorderLayout());
    mainFrame = new SimpleInternalFrame("Centralized Production Report");
    mainFrame.setContent(createMainPanel());
    add(mainFrame, BorderLayout.CENTER);
}

   private JPanel createMainPanel() {

  /* FormLayout layout = new FormLayout(
        "10dlu, fill:pref:grow, 10dlu",
        "10dlu, pref, 10dlu, fill:100dlu:grow, 10dlu, pref, 10dlu"
       // "10dlu, pref, 10dlu, fill:pref:grow, 10dlu, pref, 10dlu"
    );
*/
FormLayout layout = new FormLayout(
    "10dlu, fill:pref:grow, 10dlu",
    "10dlu, pref, 10dlu, fill:100dlu:grow, 10dlu, fill:150dlu:grow, 10dlu, fill:100dlu:grow, 10dlu, pref, 10dlu"
);

    PanelBuilder builder = new PanelBuilder(layout);
    CellConstraints cc = new CellConstraints();

    builder.add(createFilterPanel(), cc.xy(2,2));
    builder.add(createTablePanel(), cc.xy(2,4));       // main production
    builder.add(createDetailPanel(), cc.xy(2,6));      // operation summary
    builder.add(createOperationPanel(), cc.xy(2,8));   // operation detail
    builder.add(createFooterPanel(), cc.xy(2,10));
    
    

    return builder.getPanel();
}
/*private JPanel createSplitPanel() {

    JPanel topPanel = createTablePanel();      // main list
    JPanel bottomPanel = createDetailPanel();  // detail info

    JSplitPane split = new JSplitPane(
        JSplitPane.VERTICAL_SPLIT,
        topPanel,
        bottomPanel
    );

    split.setResizeWeight(0.5);   // top takes 70%
    split.setDividerLocation(250);
    split.setContinuousLayout(true);

    JPanel p = new JPanel(new BorderLayout());
    p.add(split, BorderLayout.CENTER);

    return p;
}*/
private JPanel createDetailPanel() {

    JPanel p = new JPanel(new BorderLayout());
    p.setBorder(new TitledBorder("Production Details"));

    p.add(new JScrollPane(detailTable), BorderLayout.CENTER);

    return p;
}

    private JPanel createFilterPanel() {

   /* FormLayout layout = new FormLayout(
    "pref, 4dlu, pref, 10dlu, " +   // From
    "pref, 4dlu, pref, 10dlu, " +   // To
    "pref, 4dlu, pref, 10dlu, " +   // Line
    "pref, 4dlu, pref, 10dlu, " +   // Shift
    "pref",                        // Button
    "pref"
    );
*/
   FormLayout layout = new FormLayout(
    "pref, 5px, 120px, 10px, pref, 5px, 120px, 10px, pref",
    "pref, 10px, pref"
);
   PanelBuilder b = new PanelBuilder(layout);
    CellConstraints cc = new CellConstraints();

    b.setBorder(new TitledBorder("Filter Options"));

    JButton btnSearch = new JButton("Search");
    btnSearch.addActionListener(e -> loadReport());

    // Checkbox
    JCheckBox chkToday = new JCheckBox("Today");

    chkToday.addActionListener(e -> {
        boolean selected = chkToday.isSelected();

        if (selected) {
            java.util.Date today = new java.util.Date();
            fromDate.setDate(today);
            toDate.setDate(today);
        }

        fromDate.setEnabled(!selected);
        toDate.setEnabled(!selected);
    });

    // ===== ROW 1 =====
    b.addLabel("From:", cc.xy(1,1));
    b.add(fromDate, cc.xy(3,1));

    b.addLabel("To:", cc.xy(5,1));
    b.add(toDate, cc.xy(7,1));

    b.add(chkToday, cc.xy(9,1)); // nicely placed beside date

    // ===== ROW 2 =====
    b.addLabel("Line:", cc.xy(1,3));
    b.add(cmbLine, cc.xy(3,3));

    b.addLabel("Shift:", cc.xy(5,3));
    b.add(cmbShift, cc.xy(7,3));

    b.add(btnSearch, cc.xy(9,3));

    return b.getPanel();
}
    
    private JPanel createOperationPanel() {
   // opTable.setRowHeight(28);
   // opTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

     opModel = new DefaultTableModel(
        new String[]{
            "Employee ID",
            "Employee Name",           
            "Production",
            "Total_Seconds",
            "Average Unit/Hour",
            "Average Efficiency%"
        },0
    ){    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }};    
  /*  private JPanel createDetailPanel() {

    JPanel p = new JPanel(new BorderLayout());
    p.setBorder(new TitledBorder(" Details"));

    p.add(new JScrollPane(detailTable), BorderLayout.CENTER);

    return p;
}
    */
  
    opTable = new JTable(opModel);
    opTable.setRowHeight(24);
    opTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
    JScrollPane scroll = new JScrollPane(opTable);
    opTable.addMouseListener(new MouseAdapter() {
    public void mouseClicked(MouseEvent e) {

        if (e.getClickCount() == 1) {   // or 2 if you prefer double click

            int row = opTable.getSelectedRow();

            if (row >= 0) {

                
                String empId = opModel.getValueAt(row, 0).toString();
                String empName = opModel.getValueAt(row, 1).toString();
                String prod = opModel.getValueAt(row, 2).toString();

                //JOptionPane.showMessageDialog(null,"prodId  :"+selectedProdIds  + "Design Code:"+selectedDesignCodes,"test1" + empId + "SAM VALUE : " + empName, JOptionPane.INFORMATION_MESSAGE); //Yuha 23 01 24
                // BTrek.getProdCentrEmp().showFrame();
                showOperationDetails(empId,empName,prod);
            }
        }
    }
});
    JPanel p = new JPanel(new BorderLayout());
    p.setBorder(BorderFactory.createTitledBorder("Operation Details"));
    p.add(scroll, BorderLayout.CENTER);

    return p;
}
private JPanel createTablePanel() {
    JPanel p = new JPanel(new BorderLayout());

    table.setRowHeight(28);
    table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

    JScrollPane sp = new JScrollPane(table);
    sp.setBorder(new BevelBorder(BevelBorder.LOWERED));

    p.add(sp, BorderLayout.CENTER);
  /*  FormLayout prodForm = new FormLayout("5dlu, P, 5dlu",
                                             "2dlu, P, 0dlu, P, 0dlu, P, 0dlu, "+
                                             "P, 0dlu, P, 0dlu, P, 0dlu, P, 2dlu ,P, 2dlu "+
                                             "P, 2dlu"
                                            );*/
    FormLayout prodForm = new FormLayout(
        "5dlu, fill:pref:grow, 5dlu",
        "2dlu, 35dlu, 5dlu, fill:250dlu:grow, 5dlu, fill:150dlu:grow, 5dlu, fill:150dlu:grow, 5dlu, 30dlu, 2dlu"
    );
    PanelBuilder prodBuilder = new PanelBuilder(prodForm);
    CellConstraints cc = new CellConstraints();
    return p;
}
/*private JPanel createFooterPanel() {

    ButtonBarBuilder bb = new ButtonBarBuilder();

    JButton btnExport = new JButton("Export CSV");
    btnExport.addActionListener(e -> exportCSV());

    JButton btnView = new JButton("View Details");
    btnView.addActionListener(e -> loadDetailsForSelected());

    bb.addGridded(btnExport);
    bb.addRelatedGap();
    bb.addGridded(btnView);

    bb.addGlue(); // push labels to right

    bb.addGridded(lblCount);
    bb.addRelatedGap();
    bb.addGridded(lblCount1);

    JPanel footer = bb.getPanel();
    footer.setPreferredSize(new Dimension(10, 40)); // keep footer visible

    return footer;
}*/
private JPanel createFooterPanel() {

    JPanel footer = new JPanel(new BorderLayout());
    footer.setPreferredSize(new Dimension(10, 40));

    // LEFT SIDE (buttons)
    JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

    JButton btnExport = new JButton("Export CSV All List Prodution");
    btnExport.addActionListener(e -> exportCSV());
    
    JButton btnExport1 = new JButton("Export CSV Details Selected Production");
    btnExport1.addActionListener(e -> exportCSV1());

    JButton btnView = new JButton("View Details");
    btnView.addActionListener(e -> loadDetailsForSelected());

    JButton btnRefresh = new JButton("Refresh");
    btnRefresh.addActionListener(e -> loadLines());

    leftPanel.add(btnExport);
    leftPanel.add(btnExport1);
    leftPanel.add(btnView);
    leftPanel.add(btnRefresh);

    // RIGHT SIDE (statistics)
    JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 5));

   // JLabel lblEfficiency = new JLabel("Efficiency: 0%");

    rightPanel.add(lblCount);
    rightPanel.add(lblCount1);
    //rightPanel.add(lblEfficiency);

    footer.add(leftPanel, BorderLayout.WEST);
    footer.add(rightPanel, BorderLayout.EAST);

    return footer;
}

    private void loadLines() {
        if (fromDate.getDate() != null || toDate.getDate() != null)
         loadReport();
        /*try {
            Vector v = BTrek.getMasterDB().queryToVector(
                "SELECT DISTINCT PRODUCTIONLINE FROM CENTRALIZE_HANGER ORDER BY PRODUCTIONLINE"
            );
            for (Object o : v) {
                cmbLine.addItem(o.toString());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }*/

    }
    
    private void initComponents() {

    fromDate = new JDateChooser();
    toDate = new JDateChooser();
    fromDate.setDateFormatString("yyyy-MM-dd");
    toDate.setDateFormatString("yyyy-MM-dd");

    cmbLine = new JComboBox<>();
    cmbLine.addItem("ALL");

    cmbShift = new JComboBox<>();
    cmbShift.addItem("ALL");

    lblCount = new JLabel("Production: 0");
    lblCount1 = new JLabel(" Details: 0");

    model = new DefaultTableModel(
        new String[]{
            "Select",
            "Mono",
            "Article",
            "Description",
            "Color (RGB)",
            "Color",
            "ArtSize",
            "Set ID",
            "Set Size",
            "Design ID",
            "Design Desc",
            "Order Qty"
        }, 0
    ) {
    @Override
    public boolean isCellEditable(int row, int column) {
        return column == 0;   // ? Only checkbox column editable
    }
    

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return columnIndex == 0 ? Boolean.class : String.class;
    }
};
  
    detailModel = new DefaultTableModel(
        new String[]{"Num","Operation","Description","Production","Amount","StdTime/Unit","ActTime/Unit","Efficiency%","StdPiecesRate","Cost/Unit","Excess","Total Employee"}, 0
    ){    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }};

    detailTable = new JTable(detailModel);
    detailTable.setRowHeight(26);
    //detailTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
    JTableHeader header = detailTable.getTableHeader();
    header.setFont(header.getFont().deriveFont(Font.BOLD));
    DefaultTableCellRenderer renderer = (DefaultTableCellRenderer) header.getDefaultRenderer();
    renderer.setHorizontalAlignment(SwingConstants.CENTER);
    // auto numbering column
    /* TableColumnModel coldetailModel = detailTable.getColumnModel();

    detailcolModel.getColumn(0).setPreferredWidth(60);
    
    TableColumn numColumn = detailTable.getColumnModel().getColumn(0);
    numColumn.setCellRenderer((table, value, isSelected, hasFocus, row, column) -> {
        JLabel label = new JLabel(String.valueOf(row + 1), SwingConstants.CENTER);
        return label;
    });*/
    TableColumn numCol = detailTable.getColumnModel().getColumn(0);
    numCol.setMinWidth(50);
    numCol.setMaxWidth(60);
    numCol.setPreferredWidth(60);
    TableColumn numColumn = detailTable.getColumnModel().getColumn(0);
    numColumn.setCellRenderer((table, value, isSelected, hasFocus, row, column) -> {

        JLabel label = new JLabel(String.valueOf(row + 1), SwingConstants.CENTER);

        if (isSelected) {
            label.setBackground(table.getSelectionBackground());
            label.setForeground(table.getSelectionForeground());
            label.setOpaque(true);
        } else {
            label.setBackground(table.getBackground());
            label.setForeground(table.getForeground());
            label.setOpaque(true);
        }

        return label;
    });
    detailTable.addMouseListener(new MouseAdapter(){
        public void mouseClicked(MouseEvent e){
           // String OpcodeValue = "";
            if (e.getClickCount() == 2){
                int row = detailTable.getSelectedRow();                               
                OpcodeValue = detailModel.getValueAt(row,1).toString();
                OpDescValue = detailModel.getValueAt(row,2).toString();
                String SAMValue = detailModel.getValueAt(row, 5 ).toString();
                loadOperationTable(selectedProdIds, selectedDesignCodes, OpcodeValue, OpDescValue, SAMValue);
                //JOptionPane.showMessageDialog(null,"prodId  :"+selectedProdIds  + "Design Code:"+selectedDesignCodes,"test1" + OpcodeValue + "SAM VALUE : " + SAMValue, JOptionPane.INFORMATION_MESSAGE); //Yuha 23 01 24
            }
            // JOptionPane.showMessageDialog(null,"Opcode 1 "+OpcodeValue , "opcode" + opcode, JOptionPane.INFORMATION_MESSAGE);
             //  OpcodeValue = opcode;
        }   
    });
    table = new JTable(model);
    table.setRowHeight(28);
    table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
    
    table.addMouseListener(new MouseAdapter() {

    public void mouseClicked(MouseEvent e) {
       
        //List<String> prodIds = new ArrayList<>();
       // List<String> designCodes = new ArrayList<>();
        
        if (e.getClickCount() == 2) {

            int row = table.getSelectedRow();

            // 1?? Clear all checkboxes
            for (int i = 0; i < model.getRowCount(); i++) {
                model.setValueAt(false, i, 0);
            }
            // Clear operation table
               if (opModel != null) {
                   opModel.setRowCount(0);
               }
            // 2?? Tick the double-clicked row
            model.setValueAt(true, row, 0);

            // 3?? Build PRODID
            String mono = model.getValueAt(row,1).toString();
            String designId = model.getValueAt(row,2).toString();
            String color = model.getValueAt(row,5).toString();
            String size = model.getValueAt(row,6).toString();
            String setId = model.getValueAt(row,7).toString();
            String setSize = model.getValueAt(row,8).toString();
            String setDes = model.getValueAt(row,9).toString();

            String prodId = mono + color + setId + setSize + size + designId + setDes;
            
            
            //selectedProdIds = prodId;
            //selectedDesignIds = designId;
            
            List<String> prodIds = new ArrayList<>();
            prodIds.add(prodId);

            List<String> designIds = new ArrayList<>();
            designIds.add(designId);

            // set the global lists so other methods can use them
            selectedProdIds.clear();
            selectedProdIds.addAll(prodIds);

            selectedDesignCodes.clear();
            selectedDesignCodes.addAll(designIds);

            // now load details
            loadDetails(prodIds, designIds);
        }
    }
});
            
        model.addTableModelListener(e -> {

    if (e.getColumn() == 0) {

        int row = e.getFirstRow();
        Boolean checked = (Boolean) model.getValueAt(row, 0);

        if (checked != null && checked) {
            checkedRows.add(row);
        } else {
            checkedRows.remove(row);
        }

        if (checkedRows.isEmpty()) {
            detailModel.setRowCount(0);
            lblCount1.setText(" Details: 0");
        }

    }
    });
    addSelectAllCheckbox();
    TableColumnModel colModel = table.getColumnModel();

    colModel.getColumn(0).setPreferredWidth(60);
    colModel.getColumn(1).setPreferredWidth(150);
    colModel.getColumn(2).setPreferredWidth(150);
    colModel.getColumn(3).setPreferredWidth(300);
    colModel.getColumn(4).setPreferredWidth(110);
    colModel.getColumn(5).setPreferredWidth(80);
    colModel.getColumn(6).setPreferredWidth(80);
    colModel.getColumn(7).setPreferredWidth(80);
    colModel.getColumn(8).setPreferredWidth(100);
    colModel.getColumn(9).setPreferredWidth(100);
    colModel.getColumn(10).setPreferredWidth(300);
    colModel.getColumn(11).setPreferredWidth(100);


    // center checkbox
    table.getColumnModel().getColumn(0).setMaxWidth(60);

    // listeners

    fromDate.getDateEditor().addPropertyChangeListener("date", e -> loadShifts());
    toDate.getDateEditor().addPropertyChangeListener("date", e -> loadShifts());
}

    private void loadDetails(List<String> prodIds, List<String> designCodes){

    detailModel.setRowCount(0);

    new SwingWorker<Vector<Vector>, Void>() {

        protected Vector<Vector> doInBackground() throws Exception {

            Vector<Vector> results;

            String prodPlaceholders =
                    prodIds.stream().map(p -> "?").collect(Collectors.joining(","));

            String designPlaceholder =
                    designCodes.stream().map(p -> "?").collect(Collectors.joining(","));

            String sql =
                    "WITH PROD_SUMMARY AS\n" +
                    "(\n" +
                    "    SELECT\n" +
                    "        OPCODE,\n" +
                    "        SUM(TRY_CAST(PCS_COUNT AS INT)) AS PCS_COUNT,\n" +
                    "        SUM(TRY_CAST(TOTAL_SECONDS AS FLOAT)) AS TOTAL_SECONDS,\n" +
                    "        COUNT(DISTINCT EMPID) AS WORKING_EMPID\n" +
                    "    FROM CENTRALIZE_EMP_DAY_SUMMARY\n" +
                    "    WHERE PRODID IN (" + prodPlaceholders + ") \n" +
                    "      AND WORK_DATE >= ? \n" +
                    "      AND WORK_DATE < DATEADD(DAY,1,?)\n" +
                    "    GROUP BY OPCODE\n" +
                    "),\n" +
                    "\n" +
                    "DISTINCT_OP AS\n" +
                    "(\n" +
                    "    SELECT DISTINCT OPCODE, OPDESC, PIECERATE, SAM\n" +
                    "    FROM DESIGNSEQ\n" +
                    "    WHERE DESIGNCODE IN (" + designPlaceholder + ")\n" +
                    ")\n" +
                    "\n" +
                    "SELECT\n" +
                    "    DO.OPCODE,\n" +
                    "    DO.OPDESC,\n" +
                    "    PS.PCS_COUNT,\n" +
                    "\n" +
                    "    CAST(DO.PIECERATE * PS.PCS_COUNT AS DECIMAL(18,3)) AS AMOUNT,\n" +
                    "\n" +
                    "    DO.SAM,\n" +
                    "\n" +
                    "    ISNULL(ROUND((PS.TOTAL_SECONDS / 60.0) / NULLIF(PS.PCS_COUNT,0),3),0.000) AS ACTIVEUNIT,\n" +
                    "\n" +
                    "    ISNULL(ROUND((NULLIF(DO.SAM,0) / ((PS.TOTAL_SECONDS / 60.0) / NULLIF(PS.PCS_COUNT,0))) * 100,3),0.000) AS EFFICIENCY,\n" +
                    "\n" +
                    "    DO.PIECERATE,\n" +
                    "\n" +
                    "    ISNULL(ROUND(DO.PIECERATE * ((PS.TOTAL_SECONDS / 60.0) / NULLIF(PS.PCS_COUNT,0)) / NULLIF(DO.SAM,0),3),0.000) AS COSTUNIT,\n" +
                    "\n" +
                    "    ISNULL(CAST(\n" +
                    "        CASE\n" +
                    "            WHEN (DO.PIECERATE * ((PS.TOTAL_SECONDS / 60.0) / NULLIF(PS.PCS_COUNT,0)) / NULLIF(DO.SAM,0) - DO.PIECERATE) < 0\n" +
                    "            THEN 0\n" +
                    "            ELSE (DO.PIECERATE * ((PS.TOTAL_SECONDS / 60.0) / NULLIF(PS.PCS_COUNT,0)) / NULLIF(DO.SAM,0) - DO.PIECERATE)\n" +
                    "        END AS DECIMAL(18,2)),0.00) AS EXCESS,\n" +
                    "\n" +
                    "    PS.WORKING_EMPID\n" +
                    "\n" +
                    "FROM DISTINCT_OP DO\n" +
                    "LEFT JOIN PROD_SUMMARY PS\n" +
                    "    ON PS.OPCODE = DO.OPCODE\n" +
                    "WHERE PS.WORKING_EMPID > 0\n" +
                    "ORDER BY DO.OPCODE";

            PreparedStatement ps = BTrek.getMasterDB().getPreStat(sql);

            int index = 1;

            for (String prodId : prodIds) {
                ps.setString(index++, prodId);
            }

            ps.setTimestamp(index++, new Timestamp(fromDate.getDate().getTime()));
            ps.setTimestamp(index++, new Timestamp(toDate.getDate().getTime()));

            for (String dc : designCodes){
                ps.setString(index++, dc);
            }
            results = BTrek.getMasterDB().preQueryToVector(ps);

            return results;
        }

        protected void done() {

            try {

                Vector<Vector> rows = get();

                for (Vector r : rows) {

                    Vector newRow = new Vector();
                    newRow.add(null);
                    newRow.addAll(r);

                    detailModel.addRow(newRow);
                }

                lblCount1.setText(" Details : " + rows.size());

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

    }.execute();
}
     
   private void loadDetailsForSelected() {
       
       if (model.getRowCount() < 0)
       {
            JOptionPane.showMessageDialog(this, "Please tick any production id");
            return;
       }

    List<String> prodIds = new ArrayList<>();
    List<String> designCodes = new ArrayList<>();

    for (int i = 0; i < model.getRowCount(); i++) {

        Boolean checked = (Boolean) model.getValueAt(i, 0);

        if (checked != null && checked) {

            String mono = model.getValueAt(i,1).toString();
            String designId = model.getValueAt(i,2).toString();
            String color = model.getValueAt(i,5).toString();
            String size = model.getValueAt(i,6).toString();
            String setId = model.getValueAt(i,7).toString();
            String setSize = model.getValueAt(i,8).toString();
            String setDes = model.getValueAt(i,9).toString();

            String prodId = mono + color + setId + setSize + size + designId + setDes;

            prodIds.add(prodId);
            designCodes.add(designId);
        }
    }

    if (prodIds.isEmpty()) 
    {JOptionPane.showMessageDialog(this, "Please tick any Production Id");
             return;
    }
    selectedProdIds.clear();
    selectedProdIds.addAll(prodIds);

    selectedDesignCodes.clear();
    selectedDesignCodes.addAll(designCodes);

    loadDetails(selectedProdIds, designCodes);
}
    
    private void loadOperationTable(List<String> prodIds, List<String> designCodes, String opcode, String OpDesc, String sam){
        try
        {
           if (opModel != null) {
            opModel.setRowCount(0);  // clear previous data
        }
            
        new SwingWorker<Vector<Vector>, Void>() {

        protected Vector<Vector> doInBackground() throws Exception {

            Vector<Vector> results;

            String prodPlaceholders =
                    prodIds.stream().map(p -> "?").collect(Collectors.joining(","));

            String designPlaceholder =
                    designCodes.stream().map(p -> "?").collect(Collectors.joining(","));
            
            String sql =
             /*   "SELECT E.EMPID, E.FIRSTNAME, CE.PCS_COUNT, CE.TOTAL_SECONDS, " +
                "CAST(ROUND(Calc.AVGUNIT,3) AS DECIMAL(18,3)) AS AVGUNIT, " +
                "CAST(ROUND(Calc.AVGEFF,3) AS DECIMAL(18,3)) AS AVGEFF " +
                "FROM [ONLINE_GLOBALDB].[dbo].[CENTRALIZE_EMP_DAY_SUMMARY] CE " +
                "INNER JOIN [ONLINE_GLOBALDB].[dbo].[EMP] E ON E.EMPID = CE.EMPID " +
                "CROSS APPLY ( " +
                "SELECT AVGUNIT = (CAST(CE.PCS_COUNT AS DECIMAL(18,4)) * 3600)/NULLIF(CE.TOTAL_SECONDS,0), " +
                "AVGEFF = ((CAST(CE.PCS_COUNT AS DECIMAL(18,4)) * 3600)/NULLIF(CE.TOTAL_SECONDS,0)) / (60/?) " +
                ") CALC " +
                "WHERE CE.PRODID IN (" + prodPlaceholders + ") " +
                "AND CE.OPCODE = ? " +
                "AND CE.WORK_DATE >= ? AND CE.WORK_DATE < DATEADD(DAY,1,?)\n";
          */
                   "	SELECT \n" +
                    "    E.EMPID, \n" +
                    "    E.FIRSTNAME,\n" +
                    "    SUM(CE.PCS_COUNT) AS PCS_COUNT,\n" +
                    "    SUM(CE.TOTAL_SECONDS) AS TOTAL_SECONDS,\n" +
                    "\n" +
                    "    -- Recalculate based on total\n" +
                    "    CAST(ROUND(\n" +
                    "        (SUM(CAST(CE.PCS_COUNT AS DECIMAL(18,4))) * 3600) \n" +
                    "        / NULLIF(SUM(CE.TOTAL_SECONDS), 0)\n" +
                    "    ,3) AS DECIMAL(18,3)) AS AVGUNIT,\n" +
                    "\n" +
                    "    CAST(ROUND(\n" +
                    "        (\n" +
                    "            (SUM(CAST(CE.PCS_COUNT AS DECIMAL(18,4))) * 3600) \n" +
                    "            / NULLIF(SUM(CE.TOTAL_SECONDS), 0)\n" +
                    "        ) / (60 / ?)\n" +
                    "    ,3) AS DECIMAL(18,3)) AS AVGEFF\n" +
                    "\n" +
                    "FROM [ONLINE_GLOBALDB].[dbo].[CENTRALIZE_EMP_DAY_SUMMARY] CE\n" +
                    "INNER JOIN [ONLINE_GLOBALDB].[dbo].[EMP] E \n" +
                    "    ON E.EMPID = CE.EMPID \n" +
                    "\n" +
                    " WHERE CE.PRODID IN (" + prodPlaceholders + ") " +
                    "AND CE.OPCODE = ? " +
                    "AND CE.WORK_DATE >= ? " +
                    "AND CE.WORK_DATE < DATEADD(DAY,1,?)\n" +
                    "\n" +
                    "GROUP BY \n" +
                    "    E.EMPID, \n" +
                    "    E.FIRSTNAME" ;
                    
                    
            PreparedStatement ps = BTrek.getMasterDB().getPreStat(sql);

            int index = 1;

            /* SAM parameter first because it appears first in SQL */
            ps.setDouble(index++, Double.parseDouble(sam));

            /* PRODID parameters */
            for (String prodid : prodIds) {
                ps.setString(index++, prodid);
            }

            /* OPCODE parameter */
            ps.setString(index++, opcode);

            ps.setTimestamp(index++, new Timestamp(fromDate.getDate().getTime()));
            ps.setTimestamp(index++, new Timestamp(toDate.getDate().getTime()));
                        
            results = BTrek.getMasterDB().preQueryToVector(ps);
            return results;
        
        }
        protected void done() {
            try {
                Vector<Vector> rows = get();

                // rows already clear because of setRowCount(0)
                for (Vector r : rows) {
                    Vector<Object> newRow = new Vector<>();
                    newRow.addAll(r);
                    opModel.addRow(newRow);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        
        }.execute();
        }
       catch (Exception ex) {
         ex.printStackTrace();
       }
    }
private void addSelectAllCheckbox() {

    JCheckBox selectAll = new JCheckBox();
    selectAll.setHorizontalAlignment(SwingConstants.CENTER);

    JTableHeader header = table.getTableHeader();
    TableColumn selectColumn = table.getColumnModel().getColumn(0);

    selectColumn.setHeaderRenderer((tbl, value, isSel, hasFocus, row, col) -> selectAll);

    header.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseClicked(MouseEvent e) {

            int col = table.columnAtPoint(e.getPoint());
            if (col != 0) return;
            if (col == 0) {
                boolean checked = !selectAll.isSelected();
                selectAll.setSelected(checked);

            for (int i = 0; i < model.getRowCount(); i++) {
                model.setValueAt(checked, i, 0);
            }

            if (!checked) {
                detailModel.setRowCount(0);
                lblCount1.setText(" Details: 0");
            }

                header.repaint();
                loadDetailsForSelected(); // refresh details
            }
           
        }
    });
}
    private void loadReport() {

    if (fromDate.getDate() == null || toDate.getDate() == null) {
        JOptionPane.showMessageDialog(this, "Please select date range");
        return;
    }

    new SwingWorker<Vector<Vector>, Void>() {

   @Override
    protected Vector<Vector> doInBackground() throws Exception {

        StringBuilder sql = new StringBuilder(
            "SELECT B.MONO, B.DESIGNNO, B.DESIGNDESC AS ARTICLEDESC, B.RGB, B.DESIGNCOLOR, B.ARTICLESIZE, " +
            "B.SETID, B.SETSIZE, B.DESIGNID, D.Description AS DESIGNDESC, B.ORDERQTTY " +
            "FROM BKPRODUCTION B " +
            "JOIN ( " +
            "   SELECT DISTINCT MONO+DESIGNCOLOR+DESIGNSIZE AS PRODID, PRODUCTIONLINE, SHIFT " +
            "   FROM CENTRALIZE_HANGER " +
            "   WHERE HANGERLOGIN >= ? " +
            "   AND HANGERLOGIN < DATEADD(DAY,1,?) " +
            "   AND MONO+DESIGNCOLOR+DESIGNSIZE != '' " +
            ") H ON B.PRODID = H.PRODID " +
            "JOIN ONLINE_GLOBALDB.dbo.DSNnameDB D ON B.DESIGNID = D.DSNnameID " +
            "WHERE 1=1 "
        );

        boolean hasLine = !"ALL".equals(cmbLine.getSelectedItem());
        boolean hasShift = !"ALL".equals(cmbShift.getSelectedItem());

        if (hasLine) sql.append(" AND H.PRODUCTIONLINE=? ");
        if (hasShift) sql.append(" AND H.SHIFT=? ");

        PreparedStatement ps = BTrek.getMasterDB().getPreStat(sql.toString());

        int idx = 1;
        ps.setTimestamp(idx++, new Timestamp(fromDate.getDate().getTime()));
        ps.setTimestamp(idx++, new Timestamp(toDate.getDate().getTime()));

        if (hasLine) ps.setString(idx++, cmbLine.getSelectedItem().toString());
        if (hasShift) ps.setString(idx++, cmbShift.getSelectedItem().toString());

        return BTrek.getMasterDB().preQueryToVector(ps);
    }

        @Override
protected void done() {
    try {
        model.setRowCount(0);
        Vector<Vector> rows = get();

        for (Vector r : rows) {

            Vector newRow = new Vector();
            newRow.add(false);   // ? Column 0 = checkbox

            newRow.add(r.get(0)); // Mono
            newRow.add(r.get(1)); // Article
            newRow.add(r.get(2)); // Description
            newRow.add(r.get(3)); // RGB
            newRow.add(r.get(4)); // ArtSize
            newRow.add(r.get(5)); // Set ID
            newRow.add(r.get(6)); // Set Size
            newRow.add(r.get(7)); // Design ID
            newRow.add(r.get(8)); // Design Desc
            newRow.add(r.get(9)); // Order Qty
            newRow.add(r.get(10)); // Order Qty

            model.addRow(newRow);
        }

        lblCount.setText("Production : " + rows.size());

    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(ProdCentralize.this, "Error: " + e.getMessage());
    }
}
    }.execute();
}

    
    private void loadShifts() {

        if (fromDate.getDate() == null || toDate.getDate() == null) return;

        try {
            cmbShift.removeAllItems();
            cmbShift.addItem("ALL");

            String sql =
                "SELECT DISTINCT SHIFT " +
                "FROM CENTRALIZE_HANGER " +
                "WHERE HANGERLOGIN >= ? AND HANGERLOGIN < DATEADD(DAY,1,?) " +
                "AND SHIFT IS NOT NULL " +
                "ORDER BY SHIFT";

            PreparedStatement ps = BTrek.getMasterDB().getPreStat(sql);
            ps.setTimestamp(1, new Timestamp(fromDate.getDate().getTime()));
            ps.setTimestamp(2, new Timestamp(toDate.getDate().getTime()));

            Vector v = BTrek.getMasterDB().preQueryToVector(ps);

            for (Object o : v) {
                cmbShift.addItem(o.toString());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //public List<Shift> getAllshift(){
     //   List<Shift> shifts = new ArrayList<>();
        
   // }
    private void showOperationDetails(String empId, String empName, String production) {

  //  String sqlgetShift = "SELECT DISTINCT(SHIFT) FROM [ONLINE_LOCALDB].[dbo].[WORKSHIFT]";
   // PreparedStatement ps = BTrek.getMasterDB().getPreStat(sqlgetShift);
    BigDecimal totalNormal = BigDecimal.ZERO;
    BigDecimal totalOT = BigDecimal.ZERO;
    BigDecimal grandTotal = BigDecimal.ZERO;
    String prodPlaceholders =
    selectedProdIds.stream().map(p -> "?").collect(Collectors.joining(","));
    
    String sqlgetData = "SELECT A.*,\n" +
    "    P.MONO,\n" +
    "    P.DESIGNCOLOR,\n" +
    "    P.DESIGNSIZE,\n" +
    "	P.DESIGNNO,\n" +
    "	P.DESIGNDESC,\n" +
    "	P.SETID,\n" +
    "	P.SETSIZE,\n" +
    "	P.ARTICLESIZE\n" +
    "FROM (\n" +
    "    SELECT  WORK_DATE,\n" +
    "        CASE \n" +
    "            WHEN SHIFT >= 100 THEN SHIFT / 100\n" +
    "            ELSE SHIFT\n" +
    "        END AS BASE_SHIFT,\n" +
    "        STNID,\n" +
    "        PRODID,\n" +
    "        OPCODE,\n" +
    "\n" +
    "        SUM(CASE WHEN SHIFT < 100 THEN PCS_COUNT ELSE 0 END) AS NORMAL_AMT,\n" +
    "        SUM(CASE WHEN SHIFT >= 100 THEN PCS_COUNT ELSE 0 END) AS OT_AMT,\n" +
    "        SUM(PCS_COUNT) AS TOTAL_AMT\n" +
    "\n" +
    "    FROM CENTRALIZE_EMP_DAY_SUMMARY\n" +
    "    WHERE EMPID = ? \n" +
    "    AND OPCODE = ? \n" +
    "    AND WORK_DATE BETWEEN ? AND ? \n" +
    "    AND PRODID IN (" + prodPlaceholders + ") " +   // ? FIXED
    "    \n" +
    "    GROUP BY \n" +
    "        WORK_DATE,\n" +
    "        CASE \n" +
    "            WHEN SHIFT >= 100 THEN SHIFT / 100\n" +
    "            ELSE SHIFT\n" +
    "        END,\n" +
    "        STNID,\n" +
    "        PRODID,\n" +
    "        OPCODE\n" +
    ") A\n" +
    "JOIN BKPRODUCTION P ON A.PRODID = P.PRODID\n" +
    "ORDER BY WORK_DATE";
    
    JTable table = null;
    
    try (PreparedStatement ps = BTrek.getMasterDB().getPreStat(sqlgetData)) {
          /*  ps.setString(1, empId);
            ps.setString(2, OpcodeValue);
            ps.setTimestamp(3, new Timestamp(fromDate.getDate().getTime()));
            ps.setTimestamp(4, new Timestamp(toDate.getDate().getTime()));
            ps.setString(5, selectedProdIds.toString());
         */
          int index = 1;

            ps.setString(index++, empId);
            ps.setString(index++, OpcodeValue);
            ps.setTimestamp(index++, new Timestamp(fromDate.getDate().getTime()));
            ps.setTimestamp(index++, new Timestamp(toDate.getDate().getTime()));

            // ? loop for PRODIDs
            for (String prodId : selectedProdIds) {
                ps.setString(index++, prodId);
            }
            ResultSet rs = ps.executeQuery();   
                       
                // ===== TABLE =====
            String[] columnNames = {"Date", "Shift", "Station", "Mono", "Article","Article Description","Color","RGB","SetID",
                "SetSize","Normal Total Amount","Overtime Total Amount","Total Amount"};

            DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            while (rs.next()) {
                BigDecimal normal = rs.getBigDecimal("NORMAL_AMT");
                BigDecimal ot = rs.getBigDecimal("OT_AMT");
                BigDecimal total = rs.getBigDecimal("TOTAL_AMT");

                model.addRow(new Object[] {
                    rs.getDate("WORK_DATE"),
                    rs.getInt("BASE_SHIFT"),
                    rs.getInt("STNID"),
                    rs.getString("MONO"),
                    rs.getString("DESIGNNO"),
                    rs.getString("DESIGNDESC"),
                    rs.getString("DESIGNCOLOR"),
                    "",
                    rs.getString("SETID"),
                    rs.getString("SETSIZE"),
                    normal,
                    ot,
                    total
                });

                // ? accumulate totals
                if (normal != null) totalNormal = totalNormal.add(normal);
                if (ot != null) totalOT = totalOT.add(ot);
                if (total != null) grandTotal = grandTotal.add(total);

            }

            table = new JTable(model);  // ? assign to outer variable

            // column width here also OK
            table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

            // ===== COLUMN WIDTH =====
            int[] widths = {80, 50, 70, 120, 100, 200, 100, 50, 80, 80, 150, 150, 145};
            for (int i = 0; i < widths.length; i++) {
                table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            }
            
        }catch (Exception e) {
        e.printStackTrace();
    }
    
    if (table == null) {
        JOptionPane.showMessageDialog(null, "No data to display");
        return;
    }


    
    JDialog dialog = new JDialog((Frame) null, "Operation Details", true);
    dialog.setSize(1400, 850);
    dialog.setLocationRelativeTo(null);
    dialog.setLayout(new BorderLayout());

    // ===== TOP PANEL =====
    JPanel panel = new JPanel(new GridLayout(4,2,10,10));
    panel.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
    //JTextField txtEmpid = new JTextField(20);
    
    JTextField empIdField = new JTextField(empId);
    empIdField.setEditable(false);
    
    JTextField empNameField = new JTextField(empName);
    empNameField.setEditable(false);
    
    JTextField opcodeField = new JTextField(OpcodeValue);
    opcodeField.setEditable(false);
    
    JTextField opDescField = new JTextField(OpDescValue);
    opDescField.setEditable(false);
    
    JTextField NormAmtField = new JTextField(totalNormal.toString());
    NormAmtField.setEditable(false);

    JTextField OtAmtField = new JTextField(totalOT.toString());
    OtAmtField.setEditable(false);

    JTextField GrandField = new JTextField(grandTotal.toString());
    GrandField.setEditable(false);
         
    panel.add(new JLabel("Employee ID:"));
    panel.add(empIdField);

    panel.add(new JLabel("Employee Name:"));
    panel.add(empNameField);

    panel.add(new JLabel("Operation Code:"));
    panel.add(opcodeField);
    
    panel.add(new JLabel("Operation Description:"));
    panel.add(opDescField);
    
    panel.add(new JLabel("Total Normal Amount:"));
    panel.add(NormAmtField);
    
    panel.add(new JLabel("Total Overtime Amount:"));
    panel.add(OtAmtField);
    
    panel.add(new JLabel("Grand Total:"));
    panel.add(GrandField);

    //panel.add(new JLabel("PRODID involved:"));
   // panel.add(new JTextField(selectedProdIds.toString()));

    dialog.add(panel, BorderLayout.NORTH);

    // ===== ROW HEIGHT =====
    table.setRowHeight(25);

    // ===== ALIGNMENT =====
    // Right align numbers
    DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
    rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);

    table.getColumnModel().getColumn(10).setCellRenderer(rightRenderer);
    table.getColumnModel().getColumn(11).setCellRenderer(rightRenderer);
    table.getColumnModel().getColumn(12).setCellRenderer(rightRenderer);

    // Center align some columns
    DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
    centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

    table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer); // Shift
    table.getColumnModel().getColumn(2).setCellRenderer(centerRenderer); // Station

    // ===== SORT + FILTER =====
    TableRowSorter<TableModel> sorter = new TableRowSorter<>(table.getModel());
    table.setRowSorter(sorter);

    // ===== SEARCH BOX =====
    JTextField txtSearch = new JTextField(20);

    txtSearch.getDocument().addDocumentListener(new DocumentListener() {
        public void insertUpdate(DocumentEvent e) { filter(); }
        public void removeUpdate(DocumentEvent e) { filter(); }
        public void changedUpdate(DocumentEvent e) { filter(); }

        private void filter() {
            String text = txtSearch.getText();
            if (text.trim().length() == 0) {
                sorter.setRowFilter(null);
            } else {
                sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
            }
        }
    });

    // ===== TABLE PANEL (Search + Table) =====
    JPanel tablePanel = new JPanel(new BorderLayout());

    JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
    topBar.add(new JLabel("Search: "));
    topBar.add(txtSearch);

    tablePanel.add(topBar, BorderLayout.NORTH);
    tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);
{     
    // ? Replace this line:
    // dialog.add(scrollPane, BorderLayout.CENTER);

    // ? With this:
    dialog.add(tablePanel, BorderLayout.CENTER);

    // ===== FOOTER (EXPORT BUTTON) =====
    JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));

    JButton btnExport = new JButton("Export CSV");
    //btnExport.addActionListener(e -> exportTableToCSV(table));

    footer.add(btnExport);
    dialog.add(footer, BorderLayout.SOUTH);

    dialog.setVisible(true);
} }
    
    private void exportTableToCSV(JTable table) {
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setDialogTitle("Save CSV File");

    int userSelection = fileChooser.showSaveDialog(null);

    if (userSelection == JFileChooser.APPROVE_OPTION) {
        File fileToSave = fileChooser.getSelectedFile();

        try (FileWriter fw = new FileWriter(fileToSave + ".csv")) {

            // Write column headers
            for (int i = 0; i < table.getColumnCount(); i++) {
                fw.write(table.getColumnName(i));
                if (i < table.getColumnCount() - 1) fw.write(",");
            }
            fw.write("\n");

            // Write rows
            for (int i = 0; i < table.getRowCount(); i++) {
                for (int j = 0; j < table.getColumnCount(); j++) {
                    fw.write(String.valueOf(table.getValueAt(i, j)));
                    if (j < table.getColumnCount() - 1) fw.write(",");
                }
                fw.write("\n");
            }

            fw.flush();
            JOptionPane.showMessageDialog(null, "Export successful!");

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error exporting file!");
        }
    }
}
    
   private void exportCSV() {
    if (model.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this, "No data to export");
        return;
    }

    JFileChooser fc = new JFileChooser();
    fc.setSelectedFile(new File("Centralize_Report.csv"));

    if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

    File f = fc.getSelectedFile();

    try (BufferedWriter bw = new BufferedWriter(
            new OutputStreamWriter(new FileOutputStream(f), "UTF-8"))) {

        // Header
        for (int c = 0; c < model.getColumnCount(); c++) {
            bw.write(model.getColumnName(c));
            if (c < model.getColumnCount() - 1) bw.write(",");
        }
        bw.newLine();

        // Data
        for (int r = 0; r < model.getRowCount(); r++) {
            for (int c = 0; c < model.getColumnCount(); c++) {
                Object val = model.getValueAt(r, c);
                bw.write(val == null ? "" : val.toString());
                if (c < model.getColumnCount() - 1) bw.write(",");
            }
            bw.newLine();
        }

        JOptionPane.showMessageDialog(this,
            "CSV exported:\n" + f.getAbsolutePath());

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this,
            "Export failed: " + e.getMessage());
    }
}
  
   //csv get data selected prodid
      private void exportCSV1() {
    if (model.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this, "No data to export");
        return;
    }

    JFileChooser fc = new JFileChooser();
    fc.setSelectedFile(new File("Centralize_Report_Details.csv"));

    if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

    File f = fc.getSelectedFile();

    try (BufferedWriter bw = new BufferedWriter(
            new OutputStreamWriter(new FileOutputStream(f), "UTF-8"))) {

                for (int c = 0; c < model.getColumnCount(); c++) {
            bw.write(model.getColumnName(c));
            if (c < model.getColumnCount() - 1) bw.write(",");
        }
        bw.newLine();
        
        // Header
        for (int c = 1; c < model.getColumnCount(); c++) {
            bw.write(model.getColumnName(c));
            if (c < model.getColumnCount() - 1) bw.write(",");
        }
        bw.newLine();

        // Data
        for (int r = 0; r < model.getRowCount(); r++) {
            Boolean checked = (Boolean)model.getValueAt(r,0);
            if (checked != null && checked){
            for (int c = 1; c < model.getColumnCount(); c++) {
                Object val = model.getValueAt(r, c);
                bw.write(val == null ? "" : val.toString());
                if (c < model.getColumnCount() - 1) bw.write(",");
                }          
            bw.newLine();
            }
        }

        JOptionPane.showMessageDialog(this,
            "CSV exported:\n" + f.getAbsolutePath());

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this,
            "Export failed: " + e.getMessage());
    }
}
   
   

public void showFrame() {
    // DO NOT create JFrame here
    // Just reset / refresh screen if needed

        // Clear main table
    model.setRowCount(0);
    table.clearSelection();

    // Clear detail table
    detailModel.setRowCount(0);
    detailTable.clearSelection();

    // Clear operation table
    if (opModel != null) {
        opModel.setRowCount(0);
    }

    // Clear selected lists
    selectedProdIds.clear();
    selectedDesignCodes.clear();
    
    fromDate.setDate(null);
    toDate.setDate(null);
    
    // Reset labels
    lblCount.setText("Production: 0");
    lblCount1.setText("Details: 0");

    revalidate();
    repaint();
}


}
    