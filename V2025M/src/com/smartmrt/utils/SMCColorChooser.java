//$Id: SMCColorChooser.java,v 1.4 2006/01/19 00:56:08 Singapore Machinery Exp $

/****
 * created by Singapore Machinery Phipatanasuphorn
 ****/

package com.smartmrt.utils;

import java.awt.*;  // for GUI API
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.colorchooser.*;

import java.util.*;
import java.util.Set.*;

import javax.swing.border.*;
import javax.swing.table.*;
import com.jgoodies.forms.factories.*;
import com.smartmrt.BTrek;

public class SMCColorChooser extends JFrame
{

    JFrame thisFrame;
    //JFrame thisFrame;
    JColorChooser jcc;
    JLabel previewLabel;
    JComponent ipCompo;
    JButton okButton, cancelButton;

    /*********
     * create a JFrame containing color choosers
     *
     *********/


    /********
     * create default SMC colorChooser without initial color
     *
     * Note: need to execute setImpactComponent if need
     *       to reflect the result of the color to an
     *       external component
     ********/

    public SMCColorChooser(){
        super(BTrek.getRBString("CChFrameTitle"));

        //add internalFrameListener
        //this.addInternalFrameListener(this);
        thisFrame = this;

        //initialise
        jcc = new JColorChooser();
        previewLabel = new JLabel("");
        createContent();
    }

    /*********
     * create new SMC colorChooser with initial color
     * from the input component's background
     *********/

    public SMCColorChooser(JComponent jcompo){
        super(BTrek.getRBString("CChFrameTitle"));

        //add internalFrameListener
        //this.addInternalFrameListener(this);
        thisFrame = this;

        ipCompo = jcompo;

        //System.out.println("JCC initial color: "+ipCompo.getBackground()+
        //		   "\nint value: "+ipCompo.getBackground().getRGB());

        //initialise
        jcc = new JColorChooser(ipCompo.getBackground());
        previewLabel = new JLabel("");

        previewLabel.setBackground(ipCompo.getBackground());
        createContent();
    }

    private void createContent (){

        Container cpContentPane =thisFrame.getContentPane();

        JPanel colorChooserPane = new JPanel();
        colorChooserPane.setLayout(new BorderLayout());
        cpContentPane.add(colorChooserPane);

        //remove the default previewPanel
        jcc.setPreviewPanel(new JPanel());

        //create my own previewPane
        JPanel previewPane = new JPanel();
        Border padding = new EmptyBorder(10,10,5,10);
        Border ptitle = new TitledBorder(BTrek.getRBString("CChPreview"));
        previewPane.setBorder(new CompoundBorder(padding,ptitle));

        previewLabel.setEnabled(true);
        previewLabel.setPreferredSize(new Dimension(100,30));
        previewLabel.setMinimumSize(new Dimension(100,30));
        previewLabel.setBorder(new LineBorder(Color.BLACK));
        previewLabel.setOpaque(true);
        previewPane.add(previewLabel);


        //create buttons pane
        okButton = new JButton(BTrek.getRBString("OKButton"));
        cancelButton = new JButton(BTrek.getRBString("CancelButton"));
        JPanel buttonPane = ButtonBarFactory.buildRightAlignedBar(okButton, cancelButton);
        buttonPane.setBorder(new EmptyBorder(10,10,10,10));

        colorChooserPane.add(jcc, BorderLayout.NORTH);
        colorChooserPane.add(previewPane, BorderLayout.CENTER);
        colorChooserPane.add(buttonPane, BorderLayout.SOUTH);

        thisFrame.pack();

        //add changelistener
        jcc.getSelectionModel().addChangeListener(new ChangeListener() {
                    public void stateChanged(ChangeEvent e) {
                        // System.out.println("changelistener activated");
                        // System.out.println("JCC color: "+jcc.getColor()+
                        // "\nint value: "+jcc.getColor().getRGB());

                        previewLabel.setBackground(jcc.getColor());
                    }
                });

        //add action listener
        okButton.addActionListener(new ActionListener() {
                                       public void actionPerformed(ActionEvent e) {
                                           ipCompo.setBackground(previewLabel.getBackground());
                                           thisFrame.setVisible(false);
                                       }
                                   });

        //add action listener
        cancelButton.addActionListener(new ActionListener() {
                                           public void actionPerformed(ActionEvent e) {
                                               thisFrame.setVisible(false);
                                           }
                                       });
    }

    /*************************************************
      * Overload the generic "show()" function for
      * JFrame.  Need to refresh all the database
      * tables as they may have been changed in previous
      * GUI, and clear the form
      *************************************************/

    public void showFrame(){
        //call the generic show()
        thisFrame.show();
        if(thisFrame.getState() == Frame.ICONIFIED){
            thisFrame.setState(Frame.NORMAL);
        }
        thisFrame.toFront();
    }


    /********
     * set the external input component where you want to have the impact
     * of the OK button
     ********/
    public void setImpactComponent(JComponent inputCompo){
        ipCompo = inputCompo;
        jcc.setColor(ipCompo.getBackground());
        previewLabel.setBackground(ipCompo.getBackground());
    }

    public void setColor(Color newColor){
        jcc.setColor(newColor);
    }

}
