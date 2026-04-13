/*********************************************************
 * Help Term: is a real-time help alert panel to notify
 *            supervisor if any station is in need of help
 *            show when help key is pressed at the terminal
 *********************************************************/
package com.smartmrt.main.help;

import com.smartmrt.BTrek;
import com.smartmrt.utils.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.*;
import javax.swing.border.*;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

public final class HelpTerm
            extends JFrame
            implements WindowListener
{
    private JTable helpTable;
    private JScrollPane helpScrollPane;
    private JLabel alertBlicker;
    private final Color WhiteLight = Color.WHITE;
    private final Color RedLight = Color.RED;
    private final Color YellowLight = Color.YELLOW;

    ActionListener blickActionListener;
    javax.swing.Timer blickTimer;
    private int colorMode;
    private final int WHITE_COLOR = 0;
    private final int RED_COLOR = 1;
    private final int YELLOW_COLOR = 2;
    private HelpTerm thisHT;

    public HelpTerm() {
        super("Help Alert");

        thisHT = this;
        thisHT.setResizable(false);
        thisHT.addWindowListener(this);
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);

        // --------- creating the table for station help alert --------

        TableCellRenderer defaultRenderer;
        String [] colNameStr = {"St.","EmpID","Attended"};
        Vector colNameVec = new Vector();
        Vector rowDataVec = new Vector();

        for(int i=0; i < colNameStr.length; i++){
            colNameVec.add(colNameStr[i]);
        }

        Vector newRow = null;
        String newStr = null;

        /* //********  dummy data for testing ***********
        for(int j=0; j < 3; j++){
            newRow = new Vector();
            newRow.add(new Integer(j+1));
            newStr = "00"+(j+1);
            newRow.add(newStr);
            newRow.add(new JButton());
            rowDataVec.add(newRow);
        }
        */	

        MyTableModel newTable = new MyTableModel(rowDataVec, colNameVec);

        helpTable = new JTable(newTable);
        defaultRenderer = helpTable.getDefaultRenderer(JButton.class);
        helpTable.setDefaultRenderer(JButton.class,
                                     new JTableButtonRenderer(defaultRenderer));
        helpTable.setPreferredScrollableViewportSize(new Dimension(200, 100));
        helpTable.addMouseListener(new JTableButtonMouseListener(helpTable, thisHT));

        helpScrollPane = new JScrollPane(helpTable);
        helpScrollPane.setBorder(BorderFactory.createMatteBorder(0,
                                 1,
                                 0,
                                 0,
                                 Color.LIGHT_GRAY));
        helpScrollPane.getViewport().setBackground(Color.WHITE);

        helpTable.getTableHeader().setReorderingAllowed(false);

        TableColumnModel tcm = helpTable.getColumnModel();
        TableColumn tc = tcm.getColumn(1); ;
        DefaultTableCellRenderer nextCell = new DefaultTableCellRenderer();
        nextCell.setHorizontalAlignment(SwingConstants.CENTER);
        tc.setCellRenderer((TableCellRenderer)nextCell);

        TableColumn column = null;
        int [] widthSize = {20,80,40};
        for(int i=0; i < widthSize.length; i++){
            column = helpTable.getColumnModel().getColumn(i);
            column.setPreferredWidth(widthSize[i]); //sport column is bigger
        }

        // ----------- create the alert blicker ------------
        alertBlicker = new JLabel("");
        alertBlicker.setPreferredSize(new Dimension(20,20));
        alertBlicker.setMinimumSize(new Dimension(20,20));
        alertBlicker.setMaximumSize(new Dimension(20,20));

        alertBlicker.setOpaque(true);
        alertBlicker.setBorder(new LineBorder(Color.GRAY));
        alertBlicker.setBackground(Color.WHITE);

        JPanel blickerPane = new JPanel();
        blickerPane.add(alertBlicker);

        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.add(helpScrollPane, BorderLayout.CENTER);
        contentPane.add(blickerPane, BorderLayout.WEST);

        setContentPane(contentPane);

        // ----------- create and set blick Timer --------------
        //initialise refresh action listener
        colorMode = WHITE_COLOR;

        blickActionListener = new ActionListener() {
                                  public void actionPerformed(ActionEvent e) {
                                      //System.out.println("blicking alert light");
                                      switch(colorMode){
                                      case WHITE_COLOR:
                                          alertBlicker.setBackground(WhiteLight);
                                          // next color and new delay
                                          colorMode = RED_COLOR;
                                          blickTimer.setDelay(250);
                                          break;
                                      case RED_COLOR:
                                          alertBlicker.setBackground(RedLight);
                                          // next color and new delay
                                          colorMode = WHITE_COLOR;
                                          blickTimer.setDelay(500);
                                          break;
                                      case YELLOW_COLOR:
                                          alertBlicker.setBackground(YellowLight);
                                          // next color and new delay
                                          colorMode = RED_COLOR;
                                          blickTimer.setDelay(250);
                                          break;
                                      }

                                  }
                              };


        blickTimer = new javax.swing.Timer(1000, blickActionListener); // 1 sec

    }

    public void startBlicker(){
        blickTimer.start();
    }

    public void stopBlicker(){
        blickTimer.stop();
        colorMode = WHITE_COLOR;
        alertBlicker.setBackground(WhiteLight);
    }

    public void addStationAlert(String station){
        try{
            Integer stationNum = new Integer(station);

            boolean foundFlag = false;
            for(int i=0; i < helpTable.getRowCount(); i++){
                //check if the station already exist in the table.
                if(stationNum.compareTo((Integer)helpTable.getValueAt(i,0)) == 0){
                    foundFlag = true;
                    break;
                }
            }

            if(!foundFlag){
                String empNameQuery = "SELECT LEDName FROM Station WHERE StationID=\'"+station+"\' "+
                                      "AND ProdLine=\'"+BTrek.getProductionLine()+"\'";
                Vector empNameVec = BTrek.getDB().queryToVector(empNameQuery);

                if(empNameVec.size() <= 0)
                    return;

                Vector newEntry = new Vector();
                newEntry.add(stationNum);
                newEntry.add(empNameVec.elementAt(0).toString());
                newEntry.add(new JButton());

                //remove the attended row
                MyTableModel tableModel = (MyTableModel)helpTable.getModel();
                tableModel.addRow(newEntry);
            }

            if(!blickTimer.isRunning()){
                blickTimer.start();
            }

            if(!thisHT.isShowing()){
                thisHT.pack();
                thisHT.setVisible(true);
                Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
                Dimension HTSize = thisHT.getSize();
                int XPos = screenSize.width - HTSize.width;
                thisHT.setLocation(XPos,0);
                thisHT.setVisible(true);
            }
            if(thisHT.getState() == Frame.ICONIFIED){
                thisHT.setState(Frame.NORMAL);
            }

            thisHT.toFront();

        } catch (Exception ex){
            JOptionPane.showMessageDialog(null,ex, BTrek.getRBString("Message"), 1);
        }
    }


    /**********************
     * Create InternalFrameEventListener
     **********************/

    public void windowOpened(WindowEvent e){
        //Called just after the listened-to internal frame has been shown for the first time.
        //System.out.println("IF opened");
    }

    public void windowClosing(WindowEvent e){
        //Called before it is closed
        //System.out.println("IF closing");
        blickTimer.stop();
        //System.out.println("Stop blicker");
    }

    public void windowClosed(WindowEvent e){
        //Called just after the listened-to internal frame has been disposed of.
        //System.out.println("IF closed");
    }
    public void windowIconified(WindowEvent e){
        //System.out.println("IF iconified");
        blickTimer.stop();
        //System.out.println("Stop blicker");
    }
    public void windowDeiconified(WindowEvent e){
        //Called just after the listened-to internal frame is iconified or deiconified, respectively.
        //System.out.println("IF deiconfied");
    }
    public void windowActivated(WindowEvent e){
        Image icon = null;
        try {        
            icon = ImageIO.read(getClass().getResource("/com/smartmrt/smartMRT.png"));
        } catch (IOException ex) {
            Logger.getLogger(HelpTerm.class.getName()).log(Level.SEVERE, null, ex);
        }
        setIconImage(icon);
        //System.out.println("IF actived");

    }
    public void windowDeactivated(WindowEvent e){
        //Called just after the listened-to internal frame is activated or deactivated, respectively.
        //System.out.println("IF deactiv
    }

}


class JTableButtonRenderer implements TableCellRenderer {
    private TableCellRenderer default_Renderer;

    public JTableButtonRenderer(TableCellRenderer renderer) {
        default_Renderer = renderer;
    }

    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected,
            boolean hasFocus,
            int row, int column){
        if(value instanceof Component){
            return (Component)value;
        }
        return default_Renderer.getTableCellRendererComponent(table, value,
                isSelected, hasFocus,
                row, column);
    }
}

class JTableButtonMouseListener implements MouseListener {
    private JTable thisTable;
    private HelpTerm thisHT;

    private void forwardEventToButton(MouseEvent e) {
        TableColumnModel columnModel = thisTable.getColumnModel();
        int column = columnModel.getColumnIndexAtX(e.getX());
        int row    = e.getY() / thisTable.getRowHeight();
        Object value;
        JButton button;
        MouseEvent buttonEvent;

        if(row >= thisTable.getRowCount() || row < 0 ||
                column >= thisTable.getColumnCount() || column < 0)
            return;

        value = thisTable.getValueAt(row, column);

        if(!(value instanceof JButton))
            return;

        //remove the attended row
        MyTableModel tableModel = (MyTableModel)thisTable.getModel();
        tableModel.removeRow(row);

        if(thisTable.getRowCount() == 0){
            thisHT.stopBlicker();
        }

        //button = (JButton)value;

        //buttonEvent =
        //(MouseEvent)SwingUtilities.convertMouseEvent(thisTable, e, button);
        //button.dispatchEvent(buttonEvent);
        // This is necessary so that when a button is pressed and released
        // it gets rendered properly.  Otherwise, the button may still appear
        // pressed down when it has been released.
        //thisTable.repaint();
    }

    public JTableButtonMouseListener(JTable table, HelpTerm ht) {
        thisTable = table;
        thisHT = ht;
    }

    public void mouseClicked(MouseEvent e) {
        forwardEventToButton(e);
    }

    public void mouseEntered(MouseEvent e) {
    }

    public void mouseExited(MouseEvent e) {
    }

    public void mousePressed(MouseEvent e) {
    }

    public void mouseReleased(MouseEvent e) {
    }
}


