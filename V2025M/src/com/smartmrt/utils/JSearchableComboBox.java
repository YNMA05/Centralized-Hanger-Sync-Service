// $Id: JSearchableComboBox.java,v 1.4 2006/01/19 00:56:08 Singapore Machinery Exp $
/*********************************************************
 * Created by Singapore Machinery
 * Date: Apr 11, 2004
 * Copywrite to Singapore Machinery Co., Pte Ltd
 *
 * Cutting Department Software
 *
 * borrow code from Eric, modified by Singapore Machinery
 *********************************************************/
package com.smartmrt.utils;

import javax.swing.JComboBox;
import javax.swing.ComboBoxModel;
import java.awt.event.KeyEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import javax.swing.plaf.basic.BasicComboBoxEditor;
import javax.swing.border.LineBorder;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Dimension;

/**
 *         Enables efficient searching through a JComboBox.
 *         Based on code by Ron (rmlchan@yahoo.com)
 *
 *         @author Eric Lindauer
 *         @date 2002.9.24
 */
public class JSearchableComboBox extends JComboBox {
    public JSearchableComboBox () {
        super();
        init();
    }


    public JSearchableComboBox (Object[] elements) {
        super(elements);
        init();
    }


    public void setModel (ComboBoxModel model)
    {
        super.setModel (model);
        init ();
    }


    private void init () {
        // -- Singapore Machinery: added to bring about consistancy in the UI Look
        setBorder(new CompoundBorder(new LineBorder(Color.GRAY), new EmptyBorder(1,3,1,1)));
        setBackground(Color.WHITE);

        setEditable(true);
        setEditor(new SearchEditor (this));
    }


    private static class SearchEditor extends BasicComboBoxEditor {
        private TernarySearchTree _data = new TernarySearchTree ();

        public Object getItem () {
            Object returnObj = _data.get (super.getItem().toString());

            if(returnObj == null)
                return super.getItem();

            return returnObj;
        }


        public SearchEditor (final JSearchableComboBox cb) {
            // populate the search tree with the items in the list
            ComboBoxModel model = cb.getModel ();
            for (int i = 0; i < model.getSize (); i++)
            {
                Object data = model.getElementAt (i);
                _data.put (data.toString (), data);
            }

            // when the user types, search the data and guess what they want
            KeyAdapter listener = new KeyAdapter () {
                                      public void keyReleased (KeyEvent ev) {
                                          if ((ev.getKeyChar () >= 'a' && ev.getKeyChar () <= 'z') ||
                                                  (ev.getKeyChar () >= '0' && ev.getKeyChar () <= '9') ||
                                                  (ev.getKeyChar () >= 'A' && ev.getKeyChar () <= 'Z') ||
                                                  (ev.getKeyChar () == KeyEvent.VK_SPACE))
                                          {
                                              String startText = editor.getText ();
                                              // cb.showPopup (); ?uncomment for smaller data sets
                                              String finalText = _data.matchPrefixString (startText, 1);
                                              if (finalText.equals (""))
                                                  finalText = startText;

                                              if (! finalText.equals (startText))
                                              {
                                                  editor.setText (finalText);
                                                  editor.setSelectionStart (startText.length ());
                                                  editor.setSelectionEnd (finalText.length ());
                                              }

                                              //-- Singapore Machinery: remove to prevent rollback of the cursor
                                              //cb.setSelectedItem (_data.get (finalText));
                                          }
                                      }
                                  };
            editor.addKeyListener (listener);

            // register an action listener to keep the text area always up-to-date
            ActionListener actionListener = new ActionListener () {
                                                public void actionPerformed (ActionEvent e)
                                                {
                                                    if (cb.getSelectedItem () != null &&
                                                            ! editor.getText ().equals (cb.getSelectedItem ().toString ()))
                                                    {
                                                        editor.setText (cb.getSelectedItem ().toString ());
                                                    }
                                                }
                                            };
            cb.addActionListener (actionListener);
        }
    }


    //    public static void main(String[] args) {
    // 	java.awt.Frame f = new java.awt.Frame();

    // 	f.addWindowListener(new java.awt.event.WindowAdapter() {
    // 		public void windowClosing(java.awt.event.WindowEvent ev) {
    // 		    System.exit(0);
    // 		}
    // 	    }
    // 			    );
    // 	String[] stuff = new String[] {"first", "second", "second and some",
    // 				       "third", "three", "three+", "thrice", "four", "four-plus"};
    // 	JSearchableComboBox cb = new JSearchableComboBox (stuff);

    // 	f.add(cb);
    // 	f.pack();
    // 	f.show();
    //     }
}
