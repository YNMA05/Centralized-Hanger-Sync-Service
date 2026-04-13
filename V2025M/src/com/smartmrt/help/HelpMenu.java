
package com.smartmrt.help;

import com.smartmrt.BTrek;
import java.net.*;
import javax.help.*;
import javax.swing.*;
import java.awt.event.*;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class HelpMenu {

    static HelpSet hs;
    static HelpBroker hb;
String help = "Select motorstatus from pushercounter";
static PreparedStatement psProdSelQuery;
    public HelpMenu(){
        hs = getHelpSet("help/HelpSet.hs");
        hb = hs.createHelpBroker();
    }

    public HelpBroker getHp(){
        return hb;
    }
    public HelpSet getHelpSet(String helpsetfile) {
        HelpSet hs = null;
        String help = null;
        
      //   System.out.println("HelpSet: "+ee.getMessage());
        ClassLoader cl = this.getClass().getClassLoader();
        try {
           // psProdSelQuery=BTrek.getDB().getPreStat(help);
      //  ResultSet rs = psProdSelQuery.executeQuery();
      //  while(rs.next()){
       ///     help = rs.getString("motorstatus");
       // }
      //  if(help.equals("Y"))
      //  {
            URL hsURL = HelpSet.findHelpSet(cl, helpsetfile);
            hs = new HelpSet(null, hsURL);
           System.out.println("HelpSet12: "+ helpsetfile );
       // }
        } catch(Exception ee) {
            System.out.println("HelpSet: "+ee.getMessage());
            System.out.println("HelpSet: "+ helpsetfile );
        }
        return hs;
    }
}
