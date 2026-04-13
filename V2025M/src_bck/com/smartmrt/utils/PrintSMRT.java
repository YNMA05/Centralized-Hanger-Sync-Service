// $Id: PrintSMRT.java,v 1.13 2006/02/20 02:46:19 Singapore Machinery Exp $

/*********************************************************
 * Created by Singapore Machinery
 * Date: 13 Aug 2004
 *
 *********************************************************/

package com.smartmrt.utils;

import com.smartmrt.BTrek;
import com.smartmrt.payroll.Payroll;
import com.smartmrt.utils.*;
import java.util.Vector;
import java.text.*;
import java.io.File;
import javax.swing.table.*;
import javax.swing.JOptionPane;
import org.jfree.report.modules.parser.base.ReportGenerator;
import org.jfree.report.JFreeReport;
import org.jfree.report.modules.gui.base.ReportPane;
import org.jfree.report.SimplePageDefinition;
import org.jfree.report.modules.misc.tablemodel.JoiningTableModel;
import static com.smartmrt.utils.PrintSMRT.resrcRootDir;
import javax.print.*;
import java.awt.print.*;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PrintSMRT {

    static ReportGenerator generator = ReportGenerator.getInstance();
    static String resrcRootDir = "printResrc/";

    public static void printMainCodePage(){
        try{
            String fileName = resrcRootDir+"MainCode.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            JFreeReport report = generator.parseReport(inFile);
            //reset the colName to allow XML colname matching to allow multi-language
            Vector colName = new Vector();
            colName.add("DATA_TCMDBCode");
            colName.add("DATA_TCMDBDesc");

            TableModel data = new MyTableModel(BTrek.getMainCode().getTableData(), colName);

            if(data != null){
                report.setData(data);
                report.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report.setProperty("MDBCode", BTrek.getRBString("MDBCode"));
                report.setProperty("TCMDBCode", BTrek.getRBString("TCMDBCode"));
                report.setProperty("TCMDBDesc", BTrek.getRBString("TCMDBDesc"));

                send2Print("MainCode", report);
            }
            else{
                System.out.println("No data to print");
            }

        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
    
        public static void printSetDBPage(){
        try{
            String fileName = resrcRootDir+"Set.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            JFreeReport report = generator.parseReport(inFile);
            //reset the colName to allow XML colname matching to allow multi-language
            Vector colName = new Vector();
            colName.add("DATA_SDBCodeShort");
            colName.add("DATA_SDBDesc");

            TableModel data = new MyTableModel(BTrek.getSetDB().getTableData(), colName);

            if(data != null){
                report.setData(data);
                report.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report.setProperty("SDBCode", BTrek.getRBString("SDBCode"));
                report.setProperty("SDBCodeShort", BTrek.getRBString("SDBCodeShort"));
                report.setProperty("SDBDesc", BTrek.getRBString("SDBDesc"));

                send2Print("Set", report);
            }
            else{
                System.out.println("No data to print");
            }

        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
    
    public static void printSetSizePage(){
        try{
            String fileName = resrcRootDir+"SetSize.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            JFreeReport report = generator.parseReport(inFile);
            //reset the colName to allow XML colname matching to allow multi-language
            Vector colName = new Vector();
            colName.add("DATA_SsizeDBCodeShort");
            colName.add("DATA_SsizeDBDesc");

            TableModel data = new MyTableModel(BTrek.getSetSize().getTableData(), colName);

            if(data != null){
                report.setData(data);
                report.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report.setProperty("SsizeDBCode", BTrek.getRBString("SsizeDBCode"));
                report.setProperty("SsizeDBCodeShort", BTrek.getRBString("SsizeDBCodeShort"));
                report.setProperty("SsizeDBDesc", BTrek.getRBString("SsizeDBDesc"));

                send2Print("SetSize", report);
            }
            else{
                System.out.println("No data to print");
            }

        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }    
     public static void printAdd_databasePage(String strfilename,Vector colname,Vector tabledata,
             String t1,String t2,String t3, String pt){
        try{
            String fileName = resrcRootDir+strfilename;
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            JFreeReport report = generator.parseReport(inFile);
            //reset the colName to allow XML colname matching to allow multi-language
//            Vector colName = new Vector();
//            colName.add("DATA_SsizeDBCodeShort");
//            colName.add("DATA_SsizeDBDesc");

            TableModel data = new MyTableModel(tabledata, colname);

            if(data != null){
                report.setData(data);
                report.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report.setProperty(t1, BTrek.getRBString(t1));
                report.setProperty(t2, BTrek.getRBString(t2));
                report.setProperty(t3, BTrek.getRBString(t3));

                send2Print(pt, report);
            }
            else{
                System.out.println("No data to print");
            }

        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }    

    public static void printMachineCodePage(){
        try{
            String fileName = resrcRootDir+"MachineCode.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            JFreeReport report = generator.parseReport(inFile);
            //reset the colName to allow XML colname matching to allow multi-language
            Vector colName = new Vector();
            colName.add("DATA_TCMCDBMachCode");
            colName.add("DATA_TCMCDBBrand");
            colName.add("DATA_TCMCDBModel");
            colName.add("DATA_TCMCDBAttach1");
            colName.add("DATA_TCMCDBAttach2");
            colName.add("DATA_TCMCDBQtty");
            colName.add("DATA_TCMCDBSerial");
            colName.add("DATA_TCMCDBPursDate");

            TableModel data = new MyTableModel(BTrek.getMachineCode().getTableData(), colName);
            if(data != null){
                //set the corresponding data to the report format
                //and print
                report.setData(data);
                report.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report.setProperty("MCDBMachCodeL", BTrek.getRBString("MCDBMachCodeL"));
                report.setProperty("TCMCDBMachCode", BTrek.getRBString("TCMCDBMachCode"));
                report.setProperty("TCMCDBBrand", BTrek.getRBString("TCMCDBBrand"));
                report.setProperty("TCMCDBModel", BTrek.getRBString("TCMCDBModel"));
                report.setProperty("TCMCDBAttach1", BTrek.getRBString("TCMCDBAttach1"));
                report.setProperty("TCMCDBAttach2", BTrek.getRBString("TCMCDBAttach2"));
                report.setProperty("TCMCDBQtty", BTrek.getRBString("TCMCDBQtty"));
                report.setProperty("TCMCDBSerial", BTrek.getRBString("TCMCDBSerial"));
                report.setProperty("TCMCDBPursDate", BTrek.getRBString("TCMCDBPursDate"));

                send2Print("MachineCode", report);
            }
            else{
                System.out.println("No data to print");
            }
        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
    
    public static void printEmpLoginCodePage(){
        try{
            String fileName = resrcRootDir+"EmployeeLogin.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            JFreeReport report = generator.parseReport(inFile);
            //reset the colName to allow XML colname matching to allow multi-language
            Vector colName = new Vector();
            colName.add("DATA_TCELStn");
            colName.add("DATA_TCELEmpID");
            colName.add("DATA_TCELEmpName");
            colName.add("DATA_TCELLoginTime");

            TableModel data = new MyTableModel(BTrek.getEmpLog().getTableData(), colName);
            if(data != null){
                //set the corresponding data to the report format
                //and print
                report.setData(data);
                report.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report.setProperty("ELLoginTitle", BTrek.getRBString("ELLoginTitle"));
                report.setProperty("TCELStn", BTrek.getRBString("TCELStn"));
                report.setProperty("TCELEmpID", BTrek.getRBString("TCELEmpID"));
                report.setProperty("TCELEmpName", BTrek.getRBString("TCELEmpName"));
                report.setProperty("TCELLoginTime", BTrek.getRBString("TCELLoginTime"));
                send2Print("EmployeeLogin", report);
            }
            else{
                System.out.println("No data to print");
            }
        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }

    public static void printOperationCodePage(){
        try{
            String fileName = resrcRootDir+"OperationCode.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            JFreeReport report = generator.parseReport(inFile);
            //reset the colName to allow XML colname matching to allow multi-language
            Vector colName = new Vector();
            colName.add("DATA_TCODBMainCode");
            colName.add("DATA_TCODBSubCode");
            colName.add("DATA_TCODBDesc");
            colName.add("DATA_TCODBPcsRate");
            colName.add("DATA_TCODBSAM");
            colName.add("DATA_TCODBMachCode");

            TableModel data = new MyTableModel(BTrek.getOperationCode().getTableData(), colName);

            if(data != null){
                report.setData(data);
                report.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report.setProperty("ODBOpCodeL", BTrek.getRBString("ODBOpCodeL"));
                report.setProperty("TCODBOpCode", BTrek.getRBString("TCODBOpCode"));
                report.setProperty("TCODBDesc", BTrek.getRBString("TCODBDesc"));
                report.setProperty("TCODBPcsRate", BTrek.getRBString("TCODBPcsRate"));
                report.setProperty("TCODBSAM", BTrek.getRBString("TCODBSAM"));
                report.setProperty("TCODBMachCode", BTrek.getRBString("TCODBMachCode"));

                send2Print("OperationCode", report);
            }
            else{
                System.out.println("No data to print");
            }
        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }

    public static void printDesignCodePage() {
        try{
            String fileName = resrcRootDir+"DesignCode.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            JFreeReport report = generator.parseReport(inFile);
            //reset the colName to allow XML colname matching to allow multi-language
            Vector colName = new Vector();
            colName.add("DATA_TCDDBDesignCode");
            colName.add("DATA_TCDDBDesc");
            colName.add("DATA_TCDDBCustomer");
            colName.add("DATA_TCDDBPicFile");
            
            colName.add("DATA_TCDDBConstructionID");
            colName.add("DATA_TCDDBBlendRatioID");
            colName.add("DATA_TCDDBLoomID");
            colName.add("DATA_TCDDBFinishedWidth");
            colName.add("DATA_TCDDBJacquardDesign");
            

            TableModel data = new MyTableModel(BTrek.getDesignCode().getTableData(), colName);
            if(data != null){
                report.setData(data);
                //set the corresponding data to the report format
                //and print
                report.setData(data);
                report.setProperty("FactoryName",BTrek.getRBString("GSFacName")+" \n"+BTrek.getFacName());
                report.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+" \n "+BTrek.getProductionLine());
                report.setProperty("DDBDesignCodeL", BTrek.getRBString("DDBDesignCodeL"));
                report.setProperty("TCDDBDesignCode", BTrek.getRBString("TCDDBDesignCode"));
                report.setProperty("TCDDBDesc", BTrek.getRBString("TCDDBDesc"));
                report.setProperty("TCDDBCustomer", BTrek.getRBString("TCDDBCustomer"));
                report.setProperty("TCDDBPicFile", BTrek.getRBString("TCDDBPicFile"));
                
                
                report.setProperty("TCDDBConstructionID", BTrek.getRBString("TCDDBConstructionID"));
                report.setProperty("TCDDBBlendRatioID", BTrek.getRBString("TCDDBBlendRatioID"));
                report.setProperty("TCDDBLoomID", BTrek.getRBString("TCDDBLoomID"));
                report.setProperty("TCDDBFinishedWidth", BTrek.getRBString("TCDDBFinishedWidth"));
                report.setProperty("TCDDBJacquardDesign", BTrek.getRBString("TCDDBJacquardDesign"));
                //send2Print("DesignCode", report);
                send2Print("DesignCode", report, PageFormat.LANDSCAPE);
            }
            else{
                System.out.println("No data to print");
            }
        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }

//    public static void printDesignSeqPage(){
//        try{
//            String fileName = resrcRootDir+"DesignSeq.xml";
//            File inFile = new File(fileName);
//            System.out.println("parsing xml file: "+fileName);
//            JFreeReport report = generator.parseReport(inFile);
//            //reset the colName to allow XML colname matching to allow multi-language
//            Vector colName = new Vector();
//            colName.add("DATA_TCDSDBSeq");
//            colName.add("DATA_TCODBOpCode");
//            colName.add("DATA_TCODBDesc");
//            colName.add("DATA_TCODBPcsRate");
//            colName.add("DATA_TCODBSAM");
//            TableModel data = new MyTableModel(BTrek.getDesignCode().getDesignSeq().getTableData(), colName);
//            if(data != null){
//                report.setData(data);
//                report.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
//                report.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
//                report.setProperty("DSDBDesignSeq", BTrek.getRBString("DSDBDesignSeq"));
//                report.setProperty("L_DesignDesc", BTrek.getRBString("DDBDesignCodeNDesc")+": "+
//                                   BTrek.getDesignCode().getDesignSeq().getDesignCode()+"   "+
//                                   BTrek.getDesignCode().getDesignSeq().getDesignDesc());
//                report.setProperty("TCDSDBSeq", BTrek.getRBString("TCDSDBSeq"));
//                report.setProperty("TCODBOpCode", BTrek.getRBString("TCODBOpCode"));
//                report.setProperty("TCODBDesc", BTrek.getRBString("TCODBDesc"));
//                report.setProperty("TCODBPcsRate", BTrek.getRBString("TCODBPcsRate"));
//                report.setProperty("TCODBSAM", BTrek.getRBString("TCODBSAM"));
//                report.setProperty("L_Total", BTrek.getRBString("TotalValue"));
//                report.setProperty("TotalSeq", BTrek.getDesignCode().getDesignSeq().getTotalSeq());
//                report.setProperty("TotalPcsRate", BTrek.getDesignCode().getDesignSeq().getTotalRate());
//                report.setProperty("TotalSAM", BTrek.getDesignCode().getDesignSeq().getTotalTime());
//                send2Print("DesignSeq", report);
//            }
//            else{
//                System.out.println("No data to print");
//            }
//        } catch(Exception ex){
//            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
//        }
//    }

        public static void printDesignSeqPage(String dCode,String dDesc){
        try{
            String fileName = resrcRootDir+"DesignSeq.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            JFreeReport report = generator.parseReport(inFile);
            //reset the colName to allow XML colname matching to allow multi-language
            Vector colName = new Vector();
            colName.add("DATA_TCDSDBSeq");
            colName.add("DATA_TCODBOpCode");
            colName.add("DATA_TCODBDesc");
            colName.add("DATA_TCODBPcsRate");
            colName.add("DATA_TCODBSAM");
            TableModel data = new MyTableModel(BTrek.getDesignCode().getDesignSeq().getTableData(dCode), colName);
            if(data != null){
                report.setData(data);
                report.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report.setProperty("DSDBDesignSeq", BTrek.getRBString("DSDBDesignSeq"));
//                report.setProperty("L_DesignDesc", BTrek.getRBString("DDBDesignCodeNDesc")+": "+
//                                   BTrek.getDesignCode().getDesignSeq().getDesignCode()+"   "+
//                                   BTrek.getDesignCode().getDesignSeq().getDesignDesc());
                
                 report.setProperty("L_DesignDesc", BTrek.getRBString("DDBDesignCodeNDesc")+": "+
                                   dCode+"   "+
                                   dDesc);
                report.setProperty("TCDSDBSeq", BTrek.getRBString("TCDSDBSeq"));
                report.setProperty("TCODBOpCode", BTrek.getRBString("TCODBOpCode"));
                report.setProperty("TCODBDesc", BTrek.getRBString("TCODBDesc"));
                report.setProperty("TCODBPcsRate", BTrek.getRBString("TCODBPcsRate"));
                report.setProperty("TCODBSAM", BTrek.getRBString("TCODBSAM"));
              //  report.setProperty("L_Total", BTrek.getRBString("TotalValue"));
                report.setProperty("TotalSeq", BTrek.getDesignCode().getDesignSeq().getTotalSeq());
                report.setProperty("TotalPcsRate", BTrek.getDesignCode().getDesignSeq().getTotalRate());
                report.setProperty("TotalSAM", BTrek.getDesignCode().getDesignSeq().getTotalTime());
                send2Print("DesignSeq", report);
            }
            else{
                System.out.println("No data to print");
            }
        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    } 
    
    public static void printColorNSize(String printType){
       	JFreeReport [] report = new JFreeReport[2];
        TableModel [] dataLocal = new TableModel[2];
        String [] repname = new String[2];
        repname[0] = "Color";
        repname[1] = "Size";
        
        try{
            if(printType.equals("Color"))
            {
                dataLocal[0] = null;
                String fileName = resrcRootDir+"Color.xml";
                File inFile = new File(fileName);
                System.out.println("parsing xml file: "+fileName);
                report[0] = generator.parseReport(inFile);
                //reset the colName to allow XML colname matching to allow multi-language
                Vector colColorName = new Vector();
                colColorName.add("DATA_CSDBColor");
                colColorName.add("DATA_CSDBCDesc");
                colColorName.add("DATA_CDSN");
                colColorName.add("DATA_CProcess");
                dataLocal[0] = new MyTableModel(BTrek.getColorSize().getTableData(1), colColorName);
                if(dataLocal[0] != null){
                    report[0].setData(dataLocal[0]);
                    report[0].setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                    report[0].setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                    report[0].setProperty("CSDBColor", BTrek.getRBString("CSDBColor"));
                    report[0].setProperty("TCCSDBColor", BTrek.getRBString("TCCSDBColor"));
                    report[0].setProperty("TCCSDBCDesc", BTrek.getRBString("TCCSDBCDesc"));
                    report[0].setProperty("CDSN", BTrek.getRBString("CDSN"));
                    report[0].setProperty("CProcess", BTrek.getRBString("CProcess"));
                }
                else{
                    System.out.println("No data to print");
                }
            }
            else
            {
                //reset the colName to allow XML colname matching to allow multi-language
                dataLocal[0] = null;
                String fileName2 = resrcRootDir+"Size.xml";
                File inFile2 = new File(fileName2);
                System.out.println("parsing xml file: "+fileName2);
                report[0] = generator.parseReport(inFile2);

                Vector colSizeName = new Vector();
                colSizeName.add("DATA_TCCSDBSize");
                colSizeName.add("DATA_TCCSDBSDesc");
                dataLocal[0] = new MyTableModel(BTrek.getSize().getTableData(2), colSizeName);
                if(dataLocal[0] != null){
                    report[0].setData(dataLocal[0]);
                    report[0].setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                    report[0].setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n "+BTrek.getProductionLine());
                    report[0].setProperty("TArticleSize", BTrek.getRBString("TArticleSize"));
                    report[0].setProperty("TCCSDBSize", BTrek.getRBString("TCCSDBSize"));
                    report[0].setProperty("TCCSDBSDesc", BTrek.getRBString("TCCSDBSDesc"));
                }
                else{
                    System.out.println("No data to print");
                }
            }

        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
        send2Print(repname, report);
    }

    public static void printEmployeeCode(){
        try{
            String fileName = resrcRootDir+"EmployeeCode.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            JFreeReport report = generator.parseReport(inFile);
            //reset the colName to allow XML colname matching to allow multi-language
            Vector colName = new Vector();
            colName.add("DATA_EDBEmpID");
            colName.add("DATA_EDBCardID");
            colName.add("DATA_EDBFName");
            colName.add("DATA_EDBLName");
            colName.add("DATA_EDBMName");
            colName.add("DATA_EDBLEDName");
            colName.add("DATA_EDBICNum");
            colName.add("DATA_EDBSex");
            colName.add("DATA_EDBBD");
            colName.add("DATA_EDBHDate");
            colName.add("DATA_EDBAddr");
            colName.add("DATA_EDBTel");
            colName.add("DATA_EDBZip");
            colName.add("DATA_EDBJobPos");
            colName.add("DATA_EDBNote");
            colName.add("DATA_EDBSkillLvl");
            colName.add("DATA_EDBPicFile");
            colName.add("DATA_EDBEFName");
            colName.add("DATA_EDBELName");
            colName.add("DATA_EDBRel");
            colName.add("DATA_EAddress");
            colName.add("DATA_ETel");
            colName.add("DATA_EZip");
            colName.add("DATA_ContractorID");
            TableModel data = new MyTableModel(BTrek.getEmployeeCode().getTableData(), colName);

            if(data != null){
                report.setData(data);
                report.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report.setProperty("EDBEmpParticular", BTrek.getRBString("EDBEmpParticular"));
                report.setProperty("EDBEmpID", BTrek.getRBString("EDBEmpID")+" : ");
                report.setProperty("EDBCardID", BTrek.getRBString("EDBCardID")+" : ");
                report.setProperty("ELEmpName", BTrek.getRBString("ELEmpName")+" : ");
                report.setProperty("EDBLEDName", BTrek.getRBString("EDBLEDName")+" : ");
                report.setProperty("EDBICNum", BTrek.getRBString("EDBICNum")+" : ");
                report.setProperty("EDBSex", BTrek.getRBString("EDBSex")+" : ");
                report.setProperty("EDBBD", BTrek.getRBString("EDBBD")+" : ");
                report.setProperty("EDBHDate", BTrek.getRBString("EDBHDate")+" : ");
                report.setProperty("EDBAddr", BTrek.getRBString("EDBAddr")+" : ");
                report.setProperty("EDBTel", BTrek.getRBString("EDBTel")+" : ");
                report.setProperty("EDBZip", BTrek.getRBString("EDBZip")+" : ");
                report.setProperty("EDBJobPos", BTrek.getRBString("EDBJobPos")+" : ");
                report.setProperty("EDBNote", BTrek.getRBString("EDBNote")+" : ");
                report.setProperty("EDBSkillLvl", BTrek.getRBString("EDBSkillLvl")+" : ");
                report.setProperty("ELEmpNameS", BTrek.getRBString("ELEmpNameS")+" : ");
                report.setProperty("EDBRel", BTrek.getRBString("EDBRel")+" : ");
                report.setProperty("EDBEmgContact", BTrek.getRBString("EDBEmgContact"));
                report.setProperty("TContractorID", BTrek.getRBString("TContractorID")+" : ");
                send2Print("EmployeeCode", report);
            }
            else{
                System.out.println("No data to print");
            }
        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }

    public static void printEditMO(){
    try{
            String fileName = resrcRootDir+"EditMO.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            JFreeReport report = generator.parseReport(inFile);

            //reset the colName to allow XML colname matching to allow multi-language
            Vector colName = new Vector();
            colName.add("DATA_Table");            
            
            TableModel data = new MyTableModel(BTrek.getEditMO().getTableData(), colName);
            
//[[   STRIPE         400      300      500                1200], [ WHITEPLUM        700      600      800                2100]]

            Vector MOInfoVec = BTrek.getEditMO().getMOPrintInfo();

            if(data != null){
                report.setData(data);
                report.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report.setProperty("MOTitle", BTrek.getRBString("MOTitle"));
                report.setProperty("MONo", MOInfoVec.elementAt(0).toString());
                report.setProperty("PO", MOInfoVec.elementAt(1).toString());
                report.setProperty("MODetailTitle", MOInfoVec.elementAt(2).toString());
                report.setProperty("design", MOInfoVec.elementAt(3).toString());
                report.setProperty("customer", MOInfoVec.elementAt(4).toString());
                report.setProperty("shipment", MOInfoVec.elementAt(5).toString());
                report.setProperty("shipMode", MOInfoVec.elementAt(6).toString());
                report.setProperty("remark", MOInfoVec.elementAt(7).toString());
                report.setProperty("orderTableTitle", MOInfoVec.elementAt(8).toString());
                report.setProperty("tableHeader1", MOInfoVec.elementAt(9).toString());
                report.setProperty("tableHeader2", MOInfoVec.elementAt(10).toString());
                report.setProperty("tableSummary", MOInfoVec.elementAt(11).toString());
				                
                send2Print("MO", report, PageFormat.LANDSCAPE);
            }
            else{
                System.out.println("No data to print");
            }
        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }

    public static void printPay(){
       	JFreeReport [] report = new JFreeReport[2];
   		TableModel [] dataLocal = new TableModel[2];
   		String [] repname = new String[2];
   		repname[0] = "PaybyDay";
   		repname[1] = "PaybySkill";
        try{
            dataLocal[0] = null;
            String fileName = resrcRootDir+"PaybyDay.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            report[0] = generator.parseReport(inFile);
            //reset the colName to allow XML colname matching to allow multi-language
            Vector colPayDayofWeek = new Vector();
            colPayDayofWeek.add("DATA_SHIFT");
            colPayDayofWeek.add("DATA_DAYOFWEEK");
            colPayDayofWeek.add("DATA_NORMAL");
            colPayDayofWeek.add("DATA_OVERTIME");
            colPayDayofWeek.add("DATA_OFFDAYFLAG");

            dataLocal[0] = new MyTableModel(BTrek.getPay().getTableData(1), colPayDayofWeek);
            if(dataLocal[0] != null){
                report[0].setData(dataLocal[0]);
                report[0].setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n "+BTrek.getFacName());
                report[0].setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report[0].setProperty("PDBPayCatDOW", BTrek.getRBString("PDBPayCatDOW"));
                report[0].setProperty("TCPDBShift", BTrek.getRBString("TCPDBShift"));
                report[0].setProperty("TCPDBDOW", BTrek.getRBString("TCPDBDOW"));
                report[0].setProperty("TCPDBNTRate", BTrek.getRBString("TCPDBNTRate"));
                report[0].setProperty("TCPDBOTRate", BTrek.getRBString("TCPDBOTRate"));
                report[0].setProperty("TCPDBOffDay", BTrek.getRBString("TCPDBOffDay"));
            }
            else{
                System.out.println("No data to print");
            }
            //reset the colName to allow XML colname matching to allow multi-language
            dataLocal[1] = null;
            String fileName2 = resrcRootDir+"PaybySkill.xml";
            File inFile2 = new File(fileName2);
            System.out.println("parsing xml file: "+fileName2);

            report[1] = generator.parseReport(inFile2);

            Vector colPaySkillName = new Vector();
            colPaySkillName.add("DATA_SKILLLEVEL");
            colPaySkillName.add("DATA_SKILLDESC");
            colPaySkillName.add("DATA_PERCENTDEV");
            colPaySkillName.add("DATA_DAILYBONUS");

            dataLocal[1] = new MyTableModel(BTrek.getPay().getTableData(2), colPaySkillName);
            if(dataLocal[1] != null){
                report[1].setData(dataLocal[1]);
                report[1].setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n "+BTrek.getFacName());
                report[1].setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report[1].setProperty("PDBPayCatSkl", BTrek.getRBString("PDBPayCatSkl"));
                report[1].setProperty("TCPDBSklLvl", BTrek.getRBString("TCPDBSklLvl"));
                report[1].setProperty("TCPDBSklDesc", BTrek.getRBString("TCPDBSklDesc"));
                report[1].setProperty("TCPDBSklRate", BTrek.getRBString("TCPDBSklRate"));
                report[1].setProperty("TCPDBDayBonus", BTrek.getRBString("TCPDBDayBonus"));
            }
            else{
                System.out.println("No data to print");
            }

        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
        send2Print(repname, report);
   }

    public static void printProdAssign(){
    	try{
            String fileName = resrcRootDir+"ProdAssign.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            JFreeReport report = generator.parseReport(inFile);

            //reset the colName to allow XML colname matching to allow multi-language
            Vector colName = new Vector();
            colName.add("DATA_TCDSDBLine");
            colName.add("DATA_TCDSDBSeq");
            colName.add("DATA_TCODBOpCode");
            colName.add("DATA_TCODBDesc");
            colName.add("DATA_TCODBPcsRate");
            colName.add("DATA_TCODBSAM");
            colName.add("DATA_ELStation");

            TableModel data = new MyTableModel(BTrek.getProdAssign().getTableData(), colName);

            if(data != null){
                report.setData(data);
                report.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report.setProperty("PAFrameTitle", BTrek.getRBString("PAFrameTitle"));
                report.setProperty("ProdAssignInfo", BTrek.getProdAssign().prodInfo());
                report.setProperty("TCDSDBLine", BTrek.getRBString("TCDSDBLine"));
                report.setProperty("TCDSDBSeq", BTrek.getRBString("TCDSDBSeq"));
                report.setProperty("TCODBOpCode", BTrek.getRBString("TCODBOpCode"));
                report.setProperty("TCODBDesc", BTrek.getRBString("TCODBDesc"));
                report.setProperty("TCODBPcsRate", BTrek.getRBString("TCODBPcsRate"));
                report.setProperty("TCODBSAM", BTrek.getRBString("TCODBSAM"));
                report.setProperty("ELStation", BTrek.getRBString("ELStation"));

                send2Print("ProdAssign", report, PageFormat.LANDSCAPE);
            }
            else{
                System.out.println("No data to print");
            }
        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
	}

    public static void printProduction(boolean printDetail){
        try{
            String fileName = resrcRootDir+"Production.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            //DebugLog("PrintSMRT.java(printButton),Observe 1\n");
            JFreeReport report = generator.parseReport(inFile);
            //DebugLog("PrintSMRT.java(printButton),Observe 2\n");
            //reset the colName to allow XML colname matching to allow multi-language
            Vector prodColName = new Vector();
            prodColName.add("DATA_TCMONo");
            prodColName.add("DATA_TCMODesign");
            prodColName.add("DATA_TCMODesignDescS");
            prodColName.add("DATA_TCCSDBColor");
            prodColName.add("DATA_TCCSDBSize");
            prodColName.add("DATA_SDBCodeShort");
            prodColName.add("DATA_SsizeDBCodeShort");
            prodColName.add("DATA_TCNPOrderQty");

            Vector thruPutColName = new Vector();
            thruPutColName.add("DATA_TCDSDBSeq");
            thruPutColName.add("DATA_TCODBOpCode");
            thruPutColName.add("DATA_TCODBDesc");
            thruPutColName.add("DATA_TCProdAmtProd");
            thruPutColName.add("DATA_TAmount");
            thruPutColName.add("DATA_TCProdStdTime");
            thruPutColName.add("DATA_TCProdActTime");
            thruPutColName.add("DATA_TCProdEff");
            thruPutColName.add("DATA_TCProdStdPcsRate");
            thruPutColName.add("DATA_TCProdcostunit");
            thruPutColName.add("DATA_TCProdExcess");
            thruPutColName.add("DATA_TCProdEmp");

            Vector prodDataVec = BTrek.getProdThruPut().getSelProdData();
            //DebugLog("PrintSMRT.java(printButton),Observe 3\n");
            Vector thruPutVec = BTrek.getProdThruPut().getProdThruPutData();
            //DebugLog("PrintSMRT.java(printButton),Observe 4\n");

            JoiningTableModel data = null;

            if(prodDataVec.size() != 0 && thruPutVec.size() != 0){
                TableModel prodTM = new MyTableModel(prodDataVec, prodColName);
                TableModel thruPutTM = new MyTableModel(thruPutVec, thruPutColName);

                data = new JoiningTableModel();
                data.addTableModel("Prod", prodTM);
                data.addTableModel("ThruPut", thruPutTM);

                BTrek.getProdThruPut().calcVarSum();
            }

            if(data != null){
                report.setData((TableModel)data);
                report.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
		report.setProperty("SubMProdReport", BTrek.getRBString("SubMProdReport"));
                report.setProperty("TotalDayNShift", BTrek.getProdThruPut().getTotalDateNShift());
                report.setProperty("TCMONo", BTrek.getRBString("TCMONo"));
                report.setProperty("TCMODesign", BTrek.getRBString("TCMODesign"));
                report.setProperty("TCMODesignDescS", BTrek.getRBString("TCMODesignDescS"));
                report.setProperty("TCCSDBColor", BTrek.getRBString("TCCSDBColor"));
                report.setProperty("TCCSDBSize", BTrek.getRBString("TCCSDBSize"));
                report.setProperty("SDBCodeShort", BTrek.getRBString("SDBCodeShort"));
                report.setProperty("SsizeDBCodeShort", BTrek.getRBString("SsizeDBCodeShort"));
                //report.setProperty("TCNPOrderQty", BTrek.getRBString("TCNPOrderQty")); //original
                report.setProperty("TCNDesignID", BTrek.getRBString("TCNDesignID")); //edit fiza 161121
                report.setProperty("TCDSDBSeq", BTrek.getRBString("TCDSDBSeq"));
                report.setProperty("TCODBOpCode", BTrek.getRBString("TCODBOpCode"));
                report.setProperty("TCODBDesc", BTrek.getRBString("TCODBDesc"));
                report.setProperty("TCProdAmtProd", BTrek.getRBString("TCProdAmtProd"));
                report.setProperty("TAmount", BTrek.getRBString("TAmount"));
                report.setProperty("TCProdStdTime1", BTrek.getRBString("TCProdStdTime1"));
                report.setProperty("TCProdActTime1", BTrek.getRBString("TCProdActTime1"));
                report.setProperty("TCProdEff", BTrek.getRBString("TCProdEff"));
                report.setProperty("TCProdStdPcsRate", BTrek.getRBString("TCProdStdPcsRate"));
                report.setProperty("TCProdcostunit", BTrek.getRBString("TCProdcostunit"));
                report.setProperty("TCProdExcess", BTrek.getRBString("TCProdExcess"));
                report.setProperty("TCProdEmp", BTrek.getRBString("TCProdEmp"));
                report.setProperty("ProdSumTitle", BTrek.getRBString("PTVarSumTitle"));
                report.setProperty("StdCostPU_Label", BTrek.getRBString("PTStdCostPerUnit"));
                report.setProperty("StdCostPU_Data", BTrek.getProdThruPut().getStdCostPU());
                report.setProperty("StdTimePU_Label", BTrek.getRBString("PTStdTimePerUnit")+" ("+ BTrek.getRBString("TimeMin")+")");
                report.setProperty("StdTimePU_Data", BTrek.getProdThruPut().getStdTimePU());
                report.setProperty("ActTimePU_Label", BTrek.getRBString("PTActTimePerUnit")+" ("+ BTrek.getRBString("TimeMin")+")");
                report.setProperty("ActTimePU_Data", BTrek.getProdThruPut().getActTimePU());
                report.setProperty("AvgEff_Label", BTrek.getRBString("PTAvgEff"));
                report.setProperty("AvgEff_Data", BTrek.getProdThruPut().getAvgEff());
                report.setProperty("AvgPayPHr_Label", BTrek.getRBString("PTAvgPayPerHr"));
                report.setProperty("AvgPayPHr_Data", BTrek.getProdThruPut().getAvgPayPHr());
                report.setProperty("TotalCost_Label", BTrek.getRBString("TotalValue")+" "+BTrek.getRBString("TAmount"));
                report.setProperty("TotalCost_Data", BTrek.getProdThruPut().getTotalCost());
                report.setProperty("TotalCostPU_Label", BTrek.getRBString("PTCostperunit"));
                report.setProperty("TotalCostPU_Data", BTrek.getProdThruPut().getTotalCostperUnit());//getTotalCost());
                report.setProperty("TotalCostEX_Label", BTrek.getRBString("PTExcess"));
                report.setProperty("TotalCostEX_Data", BTrek.getProdThruPut().getTotalExcessP()); //TotalValue
               

                if(printDetail){
                    String fileName2 = resrcRootDir+"ProductionDetail.xml";
                    //DebugLog("PrintSMRT.java(printButton),Observe 5\n");
	            File inFile2 = new File(fileName2);
    	       	    System.out.println("parsing xml file: "+fileName2);
                    //DebugLog("PrintSMRT.java(printButton),Observe 6\n");
        	    JFreeReport report2 = generator.parseReport(inFile2);
                    //DebugLog("PrintSMRT.java(printButton),Observe 7\n");

                    Vector thruPutDetailColName = new Vector();
                    thruPutDetailColName.add("DATA_TCDSDBSeq");   	 	            
                    thruPutDetailColName.add("DATA_TCODBOpCode");
                    thruPutDetailColName.add("DATA_TCODBDesc");
                    thruPutDetailColName.add("DATA_TCProdAmtProd");
                    thruPutDetailColName.add("DATA_TCProdStdTime");
                    thruPutDetailColName.add("DATA_TCProdActTime");
                    thruPutDetailColName.add("DATA_TCProdEff");
                    thruPutDetailColName.add("DATA_TCProdStdPcsRate");
                    thruPutDetailColName.add("DATA_TCProdcostunit");
                    thruPutDetailColName.add("DATA_TCProdExcess");
                    thruPutDetailColName.add("DATA_TCProdEmp");
                    thruPutDetailColName.add("DATA_TCELEmpID");
                    thruPutDetailColName.add("DATA_TCELEmpName");
                    thruPutDetailColName.add("DATA_TCProdAvgUnitHr");
                    thruPutDetailColName.add("DATA_TCProdAmtProdEmp");
                    thruPutDetailColName.add("DATA_TAmount");
                    thruPutDetailColName.add("DATA_TCOEFAvgEff");

                    TableModel dataDetail = new MyTableModel(BTrek.getProdThruPut().getThruPutDetailData(), thruPutDetailColName);
                    //DebugLog("PrintSMRT.java(printButton),Observe 8\n");
                    report2.setData(dataDetail);
                    //DebugLog("PrintSMRT.java(printButton),Observe 9\n");
                    report2.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                    report2.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                    report2.setProperty("OESFrameTitle", BTrek.getRBString("OESFrameTitle"));
                    report2.setProperty("TotalDayNShift", BTrek.getProdThruPut().getTotalDateNShift());
                    report2.setProperty("TCDSDBSeq", BTrek.getRBString("TCDSDBSeq"));
                    report2.setProperty("TCODBOpCode", BTrek.getRBString("TCODBOpCode"));
                    report2.setProperty("TCODBDesc", BTrek.getRBString("TCODBDesc"));
                    report2.setProperty("TCProdAmtProd", BTrek.getRBString("TCProdAmtProd"));
                    report2.setProperty("TCProdStdTime", BTrek.getRBString("TCProdStdTime"));
                    report2.setProperty("TCProdActTime", BTrek.getRBString("TCProdActTime"));
                    report2.setProperty("TCProdEff", BTrek.getRBString("TCProdEff"));
                    report2.setProperty("TCProdStdPcsRate", BTrek.getRBString("TCProdStdPcsRate"));
                    report2.setProperty("TCProdcostunit", BTrek.getRBString("TCProdcostunit"));
                    report2.setProperty("TCProdExcess", BTrek.getRBString("TCProdExcess"));
                    report2.setProperty("TCProdEmp", BTrek.getRBString("TCProdEmp"));
                    report2.setProperty("TCELEmpID", BTrek.getRBString("TCELEmpID"));
                    report2.setProperty("TCELEmpName", BTrek.getRBString("TCELEmpName"));
                    report2.setProperty("TCProdAvgUnitHr", BTrek.getRBString("TCProdAvgUnitHr"));
                    report2.setProperty("TCProdAmtProdEmp", BTrek.getRBString("TCProdAmtProd"));
                    report2.setProperty("TAmount", BTrek.getRBString("TAmount"));
                    report2.setProperty("TCOEFAvgEff", BTrek.getRBString("TCOEFAvgEff"));
		    //----- send 2 reports to print ----//
                    JFreeReport [] reportArray = new JFreeReport[2];
                    //DebugLog("PrintSMRT.java(printButton),Observe 10\n");
                    reportArray[0] = report;
                    reportArray[1] = report2;
                    String [] reportName = {"Production","ProductionDetail"};
                    //DebugLog("PrintSMRT.java(printButton),Observe 11\n");
                    send2Print(reportName, reportArray, PageFormat.LANDSCAPE);
                    //DebugLog("PrintSMRT.java(printButton),Observe 12\n");
                }
                else{
  	            send2Print("Production", report, PageFormat.LANDSCAPE);
                    //DebugLog("PrintSMRT.java(printButton),Observe 13\n");
                }
            }
            else{
                System.out.println("No data to print");
                //DebugLog("PrintSMRT.java(printButton),Observe 14\n");
            }
        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
            //DebugLog("PrintSMRT.java(printButton),Observe 15\n");
        }
    }

    public static void printTrackBundle(){
        try{
            String fileName = resrcRootDir+"TrackBundle.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            JFreeReport report = generator.parseReport(inFile);
            //reset the colName to allow XML colname matching to allow multi-language
            Vector colName = new Vector();
            colName.add("DATA_TCIndexNumber");
            colName.add("DATA_TCWSStartTS");
//            colName.add("DATA_TCELStn");
//            colName.add("DATA_TCDSDBSeq");
//            colName.add("DATA_TCODBOpCode");
//            colName.add("DATA_TCMDBDesc");
            
            colName.add("DATA_TCDSDBLine");
            colName.add("DATA_TCDSDBShift");
            colName.add("DATA_TCELStn");
            colName.add("DATA_TCDSDBDesign");
            colName.add("DATA_TCODBOpCode");
            colName.add("DATA_TCMDBDesc");
            colName.add("DATA_TCELEmpID");
            colName.add("DATA_TCELEmpNameS");
            TableModel data = new MyTableModel(BTrek.getTrackBundle().getTableData(), colName);
            if(data != null){
                String [] FormString = new String[5];
                FormString = BTrek.getTrackBundle().getFormData();
                //set the corresponding data to the report format and print
                report.setData(data);
                report.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report.setProperty("TBBundleInsp", BTrek.getRBString("TBBundleInsp"));
                report.setProperty("TCFormString1", FormString[0]);
                report.setProperty("TCFormString4", FormString[3]);
                report.setProperty("TCFormString5", FormString[4]);
                
                report.setProperty("TCIndexNumber", BTrek.getRBString("TCIndexNumber"));
                report.setProperty("TCWSStartTS", BTrek.getRBString("TCWSStartTS"));
                
                
                
//                report.setProperty("TCELStn", BTrek.getRBString("TCELStn"));
//                report.setProperty("TCDSDBSeq", BTrek.getRBString("TCDSDBSeq"));
//                report.setProperty("TCODBOpCode", BTrek.getRBString("TCODBOpCode"));
//                report.setProperty("TCMDBDesc", BTrek.getRBString("TCMDBDesc"));
//                report.setProperty("TCELEmpID", BTrek.getRBString("TCELEmpID"));
//                report.setProperty("TCELEmpNameS", BTrek.getRBString("TCELEmpNameS"));
                
                report.setProperty("TCDSDBLine", BTrek.getRBString("TCDSDBLine"));
                report.setProperty("TCDSDBShift", BTrek.getRBString("TCDSDBShift"));
                report.setProperty("TCELStn", BTrek.getRBString("TCELStn"));
                report.setProperty("TCDSDBDesign", BTrek.getRBString("TCDSDBDesign"));
                report.setProperty("TCODBOpCode", BTrek.getRBString("TCODBOpCode"));
                report.setProperty("TCMDBDesc", BTrek.getRBString("TCMDBDesc"));
                report.setProperty("TCELEmpID", BTrek.getRBString("TCELEmpID"));
                report.setProperty("TCELEmpNameS", BTrek.getRBString("TCELEmpNameS"));

                send2Print("TrackBundle", report, PageFormat.LANDSCAPE);
                // send2Print("EmpInsp", report, PageFormat.LANDSCAPE);
            }
            else{
                System.out.println("No data to print");
            }
        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }

    
//    public static void printTrackBundle(){
//        try{
//            String fileName = resrcRootDir+"TrackBundle.xml";
//            File inFile = new File(fileName);
//            System.out.println("parsing xml file: "+fileName);
//            JFreeReport report = generator.parseReport(inFile);
//            //reset the colName to allow XML colname matching to allow multi-language
//            Vector colName = new Vector();
//            colName.add("DATA_TCIndexNumber");
//            colName.add("DATA_TCWSStartTS");
//            colName.add("DATA_TCELStn");
//            colName.add("DATA_TCDSDBSeq");
//            colName.add("DATA_TCODBOpCode");
//            colName.add("DATA_TCMDBDesc");
//            colName.add("DATA_TCELEmpID");
//            colName.add("DATA_TCELEmpNameS");
//            TableModel data = new MyTableModel(BTrek.getTrackBundle().getTableData(), colName);
//            if(data != null){
//                String [] FormString = new String[5];
//                FormString = BTrek.getTrackBundle().getFormData();
//                //set the corresponding data to the report format and print
//                report.setData(data);
//                report.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
//                report.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
//                report.setProperty("TBBundleInsp", BTrek.getRBString("TBBundleInsp"));
//                report.setProperty("TCFormString1", FormString[0]);
//                report.setProperty("TCFormString4", FormString[3]);
//                report.setProperty("TCFormString5", FormString[4]);
//                report.setProperty("TCIndexNumber", BTrek.getRBString("TCIndexNumber"));
//                report.setProperty("TCWSStartTS", BTrek.getRBString("TCWSStartTS"));
//                report.setProperty("TCELStn", BTrek.getRBString("TCELStn"));
//                report.setProperty("TCDSDBSeq", BTrek.getRBString("TCDSDBSeq"));
//                report.setProperty("TCODBOpCode", BTrek.getRBString("TCODBOpCode"));
//                report.setProperty("TCMDBDesc", BTrek.getRBString("TCMDBDesc"));
//                report.setProperty("TCELEmpID", BTrek.getRBString("TCELEmpID"));
//                report.setProperty("TCELEmpNameS", BTrek.getRBString("TCELEmpNameS"));
//
//                send2Print("TrackBundle", report);
//            }
//            else{
//                System.out.println("No data to print");
//            }
//        } catch(Exception ex){
//            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
//        }
//    }
//private void DebugLog(String strMsg) { //original
public static void DebugLog(String strMsg) {
//        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.

        try {
            FileWriter fw = null; 
            BufferedWriter bw = null; 
            PrintWriter pw = null;
 
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd");  
            LocalDateTime now = LocalDateTime.now();
            String strDate = dtf.format(now);
            
            DateTimeFormatter dtf2 = DateTimeFormatter.ofPattern("yyyyMMdd  HH:mm:ss");
            String strDateTime = dtf2.format(now);
                        
            // System.out.println(dtf.format(now));
            String strAppDir = System.getProperty("user.dir"); //application directory
            String strFileName = "PrintLog_" + strDate + ".txt";
            //String strDir = strAppDir + "/" + strFileName;
            String strDir = "D:\\" + strFileName;
            Path path = Paths.get(strDir);

            strMsg = strDateTime + "    " + strMsg;
            
            if (Files.notExists(path)) {
                // file is not exist
                fw = new FileWriter(strDir);
                fw.write(strMsg);
                fw.close();
            }
            else{
                fw = new FileWriter(strDir, true); 
                bw = new BufferedWriter(fw); 
                bw.write(strMsg);
                bw.close();

            }
            //System.out.println("Successfully wrote to the file.");
            } 
        catch (IOException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }

    }
    public static void printEmpInsp(){
        try{
            String fileName = resrcRootDir+"EmpInsp.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            JFreeReport report = generator.parseReport(inFile);
            //reset the colName to allow XML colname matching to allow multi-language
            Vector colName = new Vector();
            colName.add("DATA_TCEmpInsNo");
            colName.add("DATA_TCEmpInsPcs");
            colName.add("DATA_TCEmpInsMONo");
            colName.add("DATA_TCEmpInsDesign");
            colName.add("DATA_DDBDesc");
            colName.add("DATA_TDsnColor");
            colName.add("DATA_TArticleSize");
            colName.add("DATA_SDBCodeShort");
            colName.add("DATA_SsizeDBCodeShort");
            colName.add("DATA_TCEmpInsOpCode");
            colName.add("DATA_ODBOpCodeNDesc");
            colName.add("DATA_TCEmpInsTime");
            colName.add("DATA_TCEmpInsShift");
            colName.add("DATA_TCEmpInsSt");
            colName.add("DATA_ProdLineNumber");

            TableModel data = new MyTableModel(BTrek.getEmpInsp().getTableData(), colName);

            if(data != null){
                //set the corresponding data to the report format and print
                report.setData(data);
                report.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report.setProperty("SubMEmpInsp", BTrek.getRBString("SubMEmpInsp"));
                report.setProperty("TCFormString1", BTrek.getEmpInsp().getFormData());
                report.setProperty("TCEmpInsNo", BTrek.getRBString("TCEmpInsNo"));
                report.setProperty("TCEmpInsPcs", BTrek.getRBString("TCEmpInsPcs"));
                report.setProperty("TCEmpInsMONo", BTrek.getRBString("TCEmpInsMONo"));
                report.setProperty("TCEmpInsDesign", BTrek.getRBString("TCEmpInsDesign"));
                report.setProperty("DDBDesc", BTrek.getRBString("DDBDesc"));
                report.setProperty("TDsnColor", BTrek.getRBString("TDsnColor"));
                //report.setProperty("TCEmpInsSize", BTrek.getRBString("TCEmpInsSize"));
                report.setProperty("TArticleSize", BTrek.getRBString("TArticleSize"));
                report.setProperty("SDBCodeShort", BTrek.getRBString("SDBCodeShort"));
                report.setProperty("SsizeDBCodeShort", BTrek.getRBString("SsizeDBCodeShort"));
                
                report.setProperty("TCEmpInsOpCode", BTrek.getRBString("TCEmpInsOpCode"));
                report.setProperty("ODBOpCodeNDesc", BTrek.getRBString("ODBOpCodeNDesc"));
                
                report.setProperty("TCEmpInsTime", BTrek.getRBString("TCEmpInsTime"));
                report.setProperty("TCEmpInsShift", BTrek.getRBString("TCEmpInsShift"));
                report.setProperty("TCEmpInsSt", BTrek.getRBString("TCEmpInsSt"));
                report.setProperty("ProdLineNumber", BTrek.getRBString("ProdLineNumber"));
                send2Print("EmpInsp", report, PageFormat.LANDSCAPE);
            }
            else{
                System.out.println("No data to print");
            }
        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
    

    public static void printBundleTag(MyTableModel dataTable){
        try{
            String fileName = resrcRootDir+"BundleTag.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            JFreeReport report = generator.parseReport(inFile);
            TableModel data = dataTable;
            if(data != null){
                report.setData(data);
                //put the report into the previewpane
                send2Print("BundleInfo", report);
            }
            else{
                System.out.println("No data to print");
            }
        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }

    public static void printPayrollSummary(boolean printDetail){
        try{
            String fileName = resrcRootDir+"Payroll.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            JFreeReport report = generator.parseReport(inFile);
            //reset the colName to allow XML colname matching to allow multi-language
            Vector colName = new Vector();
            colName.add("DATA_TCPRLNo");
            colName.add("DATA_TCELEmpID");
            colName.add("DATA_TCELEmpNameS");
            colName.add("DATA_TCProdAmtProd");
            colName.add("DATA_TCBundleCntS");
            colName.add("DATA_TCPRLNTPay");
            colName.add("DATA_TCPRLOTPay");
            colName.add("DATA_TCPRLTotalBonus");
            colName.add("DATA_TCPRLTotalPay");

            TableModel data = new MyTableModel(BTrek.getPayroll().getTableData(), colName);

            if(data != null){
                //set the corresponding data to the report format
                //and print
                report.setData(data);
                // header and footer
                report.setProperty("FactoryName",
                BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report.setProperty("ProdLine",
                BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                // report title
                report.setProperty("SubMPayrollReport", BTrek.getRBString("SubMPayrollReport"));
                report.setProperty("TotalDayNShift", BTrek.getPayroll().getTotalDateNShift());
                report.setProperty("TotalEmpNWage", BTrek.getPayroll().getTotalEmpNWage());
                // report field
                report.setProperty("TCPRLNo", BTrek.getRBString("TCPRLNo"));
                report.setProperty("TCELEmpID", BTrek.getRBString("TCELEmpID"));
                report.setProperty("TCELEmpNameS", BTrek.getRBString("TCELEmpNameS"));
                report.setProperty("TCProdAmtProd", BTrek.getRBString("TCProdAmtProd"));
                report.setProperty("TCBundleCntS", BTrek.getRBString("TCBundleCntS"));
                report.setProperty("TCPRLNTPay", BTrek.getRBString("TCPRLNTPay"));
                report.setProperty("TCPRLOTPay", BTrek.getRBString("TCPRLOTPay"));
                report.setProperty("TCPRLTotalBonus", BTrek.getRBString("TCPRLTotalBonus"));
                report.setProperty("TCPRLTotalPay", BTrek.getRBString("TCPRLTotalPay"));
                if(!printDetail){
                    send2Print("PayrollSummary", report, PageFormat.LANDSCAPE);
                }
                else{
                    PrinterJob curPrtJob = send2Print_RtnPtrJob("PayrollSummary", report, PageFormat.LANDSCAPE);
                    if(printDetail){
                        //loop through all the emp data details and print them
                        printAllEmpPayroll(curPrtJob);
                    }
                }
            }
            else{
                System.out.println("No data to print");
            }
        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }

     public static void printhourlydata(int prcount){ 
        try{
            String fileName="";
            if(prcount==1 || prcount==3)
              fileName = resrcRootDir+"Emphourlydata.xml";
            else
              fileName = resrcRootDir+"hourlydata.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            JFreeReport report = generator.parseReport(inFile);
            //reset the colName to allow XML colname matching to allow multi-language
            Vector prodColName = new Vector();
            if(prcount==1 || prcount==3)
            {
            prodColName.add("DATA_TCELEmpID");
            prodColName.add("DATA_ELEmpNameS");
            }
            prodColName.add("DATA_TCMONo");
            prodColName.add("DATA_TCMODesign");
            prodColName.add("DATA_TCCSDBColor");
            prodColName.add("DATA_TCCSDBSize");
            prodColName.add("DATA_Set");
            prodColName.add("DATA_SetSize");
            prodColName.add("DATA_TCODBOpCode");

            Vector thruPutColName = new Vector();
            thruPutColName.add("WSTimeTS1");
            thruPutColName.add("prodQTY");
            thruPutColName.add("ProdTarget");
            thruPutColName.add("TCProdEff");
            Vector prodDataVec = new Vector();
            Vector thruPutVec = new Vector();
            String totalqty="";
            String AvgEff="";
            String potTraget="";
            if(prcount==0){
                prodDataVec = BTrek.getEveryHourProd().getSelProdData();
                thruPutVec = BTrek.getEveryHourProd().getTableData();
                BTrek.getEveryHourProd().totalcal();
                totalqty = BTrek.getEveryHourProd().gettotalqtytxt();
                AvgEff = BTrek.getEveryHourProd().gettotaleff();
                potTraget = BTrek.getEveryHourProd().getprodTarget();
            }else if(prcount==1){
                prodDataVec = BTrek.getEveryHourEmpProd().getSelProdData();
                thruPutVec = BTrek.getEveryHourEmpProd().getTableData();
                BTrek.getEveryHourEmpProd().totalcal();
                totalqty = BTrek.getEveryHourEmpProd().gettotalqtytxt();
                AvgEff = BTrek.getEveryHourEmpProd().gettotaleff();
                potTraget = BTrek.getEveryHourEmpProd().getprodTarget();
            }else if(prcount==2){
                prodDataVec = BTrek.getEveryHourProdReport().getSelProdData();
                thruPutVec = BTrek.getEveryHourProdReport().getTableData();
                BTrek.getEveryHourProdReport().totalcal();
                totalqty = BTrek.getEveryHourProdReport().gettotalqtytxt();
                AvgEff = BTrek.getEveryHourProdReport().gettotaleff();
                potTraget = BTrek.getEveryHourProdReport().getprodTarget();
            }else if(prcount==3){
                prodDataVec = BTrek.getEveryHourEmpProdReport().getSelProdData();
                thruPutVec = BTrek.getEveryHourEmpProdReport().getTableData();
                BTrek.getEveryHourEmpProdReport().totalcal();
                totalqty = BTrek.getEveryHourEmpProdReport().gettotalqtytxt();
                AvgEff = BTrek.getEveryHourEmpProdReport().gettotaleff();
                potTraget = BTrek.getEveryHourEmpProdReport().getprodTarget();
            }
            JoiningTableModel data = null;

            if(prodDataVec.size() != 0 && thruPutVec.size() != 0){
                TableModel prodTM = new MyTableModel(prodDataVec, prodColName);
                TableModel thruPutTM = new MyTableModel(thruPutVec, thruPutColName);

                data = new JoiningTableModel();
                data.addTableModel("Prod", prodTM);
                data.addTableModel("ThruPut", thruPutTM);
            }
            SimpleDateFormat sf=new SimpleDateFormat("yyyy-MM-dd ");
            java.util.Date current_time = new java.util.Date();
            String cur_date=sf.format(current_time.getTime());

            if(data != null){
                report.setData((TableModel)data);
                report.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report.setProperty("Date", BTrek.getRBString("Date")+":              "+BTrek.getWorkShift().getCurWkDate()+" - "+cur_date);
		//report.setProperty("SubMProdReport", BTrek.getRBString("MenuProduction")+" "+BTrek.getRBString("TCgraphHD"));
                if(prcount==1 || prcount==3)
                {
                   report.setProperty("SubMProdReport", BTrek.getRBString("CPTCEmpHrlyData"));
                   report.setProperty("TCELEmpID", BTrek.getRBString("TCELEmpID"));
                   report.setProperty("ELEmpNameS", BTrek.getRBString("ELEmpNameS"));
                }
                else
                {
                   report.setProperty("SubMProdReport", BTrek.getRBString("MenuProduction")+" "+BTrek.getRBString("TCgraphHD")); 
                }
                report.setProperty("TCMONo", BTrek.getRBString("TCMONo"));
                report.setProperty("TCMODesign", BTrek.getRBString("TCMODesign"));
                report.setProperty("TCCSDBColor", BTrek.getRBString("TCCSDBColor"));
                report.setProperty("TCCSDBSize", BTrek.getRBString("TCCSDBSize"));
                report.setProperty("TCMOSetID", BTrek.getRBString("TCMOSetID"));
                report.setProperty("TCMOSetsizeID", BTrek.getRBString("TCMOSetsizeID"));
                report.setProperty("TCODBOpCode", BTrek.getRBString("TCODBOpCode"));
                report.setProperty("WSTimeTS1", BTrek.getRBString("WSTimeTS1"));
                report.setProperty("prodQTY", BTrek.getRBString("prodQTY"));
                report.setProperty("ProdTarget", BTrek.getRBString("ProdTarget"));
                report.setProperty("TCProdEff", BTrek.getRBString("TCProdEff"));
                report.setProperty("StdCostPU_Label", BTrek.getRBString("ProdTotalAmt"));
                report.setProperty("StdCostPU_Data", totalqty);
                report.setProperty("StdTimePU_Label",BTrek.getRBString("SklAvgEff"));//BTrek.getRBString("TCBPrtQTotal")+" "+BTrek.getRBString("TCProdEff"));
                report.setProperty("StdTimePU_Data", AvgEff);
                report.setProperty("ActTimePU_Label", BTrek.getRBString("ProdTarget"));
                report.setProperty("ActTimePU_Data", potTraget);
  	        send2Print("Production", report, PageFormat.PORTRAIT);
            }
            else{
                System.out.println("No data to print");
            }
           
        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }

    public static void printEmpPayroll(){
        try{
            String fileName = resrcRootDir+"EmpPayroll.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            JFreeReport report = generator.parseReport(inFile);
            //reset the colName to allow XML colname matching to allow multi-language
            Vector colName = new Vector();
            colName.add("DATA_TCPRLWkDate");
            colName.add("DATA_TCShiftS");
            colName.add("DATA_TCEDEOTS");
            colName.add("DATA_TCELStn");
            colName.add("DATA_TCMONo");
            colName.add("DATA_TCMODesign");
            colName.add("DATA_TCCSDBColor");
            colName.add("DATA_TCCSDBSize");//7
            //colName.add("DATA_TArticleSize");//7
            //colName.add("DATA_SDBCodeShort");//7
           // colName.add("DATA_SsizeDBCodeShort");//7
            colName.add("DATA_TCODBOpCode");
            colName.add("DATA_TCEDEAmt");
            colName.add("DATA_TCBundleCntS");
            colName.add("DATA_TCProdTime");
            colName.add("DATA_TCPDBPcsRate");
            colName.add("DATA_TCPDBTimeRate");
            colName.add("DATA_TCPDBSklRate");
            colName.add("DATA_TCPDBPayRate");
            colName.add("DATA_TCProdUnitHr");
            colName.add("DATA_TCAvgEffS");
            colName.add("DATA_TCProdWage");
            colName.add("DATA_TCPRLBonus");
            colName.add("DATA_TCEDEEditFlag");
            Vector print_Vec = new Vector();
             
            Vector data_row = Payroll.getEmpPayroll().getTableData();
            for(int j=0; j < data_row.size(); j++)
            {
                Vector curRow = (Vector)data_row.elementAt(j);
                Vector table_vec = new Vector();

                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
                java.util.Date curDateValue = new java.util.Date(0);
                curDateValue = (java.util.Date)(simpleDateFormat.parse(curRow.elementAt(0).toString()));

                table_vec.add(curDateValue);
                for(int loop_curRow=1;loop_curRow < curRow.size(); loop_curRow++)
                        table_vec.add(curRow.elementAt(loop_curRow).toString());
                print_Vec.add(table_vec);
            }
            TableModel data = new MyTableModel(print_Vec, colName);
            if(data != null){
                //set the corresponding data to the report format
                //and print
                report.setData(data);
                // header and footer
                report.setProperty("FactoryName",
                BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report.setProperty("ProdLine",
                BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                // report title
                report.setProperty("PRLFrameTitle", BTrek.getRBString("PRLFrameTitle"));
                report.setProperty("TotalDayNShift", Payroll.getEmpPayroll().getTotalDateNShift());
                report.setProperty("EmpNameNSkill", Payroll.getEmpPayroll().getEmpNameNSkill());
                report.setProperty("WSNormT",BTrek.getRBString("WSNormT"));
                report.setProperty("WSOverT",BTrek.getRBString("WSOverT"));
                report.setProperty("TotalValue", BTrek.getRBString("TotalValue"));
                report.setProperty("ProdAmtProd",BTrek.getRBString("ProdAmtProd"));
                report.setProperty("ProdTime",BTrek.getRBString("ProdTime"));
                report.setProperty("ProdWage",BTrek.getRBString("ProdWage"));
                report.setProperty("PRLBonus",BTrek.getRBString("PRLBonus"));
                report.setProperty("ProdTotalWageL",BTrek.getRBString("ProdTotalWageL"));
                report.setProperty("AvgEffNWagePerHr", Payroll.getEmpPayroll().getAvgEffNWagePerHr());
                // report titleData
                report.setProperty("DATA_NormAmt",Payroll.getEmpPayroll().getNormAmt());
                report.setProperty("DATA_OTAmt",Payroll.getEmpPayroll().getOTAmt());
                report.setProperty("DATA_GrandAmt",Payroll.getEmpPayroll().getGrandAmt());
                report.setProperty("DATA_NormTime",Payroll.getEmpPayroll().getNormTime());
                report.setProperty("DATA_OTTime",Payroll.getEmpPayroll().getOTTime());
                report.setProperty("DATA_GrandTime",Payroll.getEmpPayroll().getGrandTime());
                report.setProperty("DATA_NormWage",Payroll.getEmpPayroll().getNormWage());
                report.setProperty("DATA_OTWage",Payroll.getEmpPayroll().getOTWage());
                report.setProperty("DATA_GrandWage",Payroll.getEmpPayroll().getGrandWage());
                report.setProperty("DATA_Bonus",Payroll.getEmpPayroll().getBonus());
                // report field
                report.setProperty("TCPRLWkDate", BTrek.getRBString("TCPRLWkDate"));
                report.setProperty("TCShiftS", BTrek.getRBString("TCShiftS"));
                report.setProperty("TCEDEOTS", BTrek.getRBString("TCEDEOTS"));
                report.setProperty("TCELStn", BTrek.getRBString("TCELStn"));
                report.setProperty("TCMONo", BTrek.getRBString("TCMONo"));
                report.setProperty("TCMODesign", BTrek.getRBString("TCMODesign"));
                report.setProperty("TCCSDBColor", BTrek.getRBString("TCCSDBColor"));
                report.setProperty("TCCSDBSize", BTrek.getRBString("TCCSDBSize"));
                //report.setProperty("TArticleSize", BTrek.getRBString("TArticleSize"));//8
                //report.setProperty("SDBCodeShort", BTrek.getRBString("SDBCodeShort"));//8
                //report.setProperty("SsizeDBCodeShort", BTrek.getRBString("SsizeDBCodeShort"));//8
                           
                report.setProperty("TCODBOpCode", BTrek.getRBString("TCODBOpCode"));
                report.setProperty("TCEDEAmt", BTrek.getRBString("TCEDEAmt"));
                report.setProperty("TCBundleCntS", BTrek.getRBString("TCBundleCntS"));
                report.setProperty("TCProdTime", BTrek.getRBString("TCProdTime"));
                report.setProperty("TCPDBPcsRate", BTrek.getRBString("TCPDBPcsRate"));
                report.setProperty("TCPDBTimeRate", BTrek.getRBString("TCPDBTimeRate"));
                report.setProperty("TCPDBSklRate", BTrek.getRBString("TCPDBSklRate"));
                report.setProperty("TCPDBPayRate", BTrek.getRBString("TCPDBPayRate"));
                report.setProperty("TCProdUnitHr", BTrek.getRBString("TCProdUnitHr"));
                report.setProperty("TCAvgEffS", BTrek.getRBString("TCAvgEffS"));
                report.setProperty("TCProdWage", BTrek.getRBString("TCProdWage"));
                report.setProperty("TCPRLBonus", BTrek.getRBString("TCPRLBonus"));
                report.setProperty("TCEDEEditFlag", BTrek.getRBString("TCEDEEditFlag"));
                //put the report into the previewpane
                send2Print("EmpPayroll", report, PageFormat.LANDSCAPE);
            }
            else{
                System.out.println("No data to print");
            }
        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }

    public static void printAllEmpPayroll(PrinterJob curPrtJob){
        try{
            String fileName = resrcRootDir+"EmpPayroll.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            JFreeReport report = generator.parseReport(inFile);
            //reset the colName to allow XML colname matching to allow multi-language
            Vector colName = new Vector();
            colName.add("DATA_TCPRLWkDate");//0
            colName.add("DATA_TCShiftS");//1
            colName.add("DATA_TCEDEOTS");//2
            colName.add("DATA_TCELStn");//3
            colName.add("DATA_TCMONo");//4
            colName.add("DATA_TCMODesign");//5
            colName.add("DATA_TCCSDBColor");//6
           colName.add("DATA_TCCSDBSize");//7
// colName.add("DATA_TArticleSize");//7
           // colName.add("DATA_SDBCodeShort");//7
           // colName.add("DATA_SsizeDBCodeShort");//7
            colName.add("DATA_TCODBOpCode");//8
            colName.add("DATA_TCEDEAmt");//9
            colName.add("DATA_TCBundleCntS");//10
            colName.add("DATA_TCProdTime");//11
            colName.add("DATA_TCPDBPcsRate");//14
            colName.add("DATA_TCPDBTimeRate");//15
            colName.add("DATA_TCPDBSklRate");//16
            colName.add("DATA_TCPDBPayRate");//17
            colName.add("DATA_TCProdUnitHr");//18
            colName.add("DATA_TCAvgEffS");//19
            colName.add("DATA_TCProdWage");//20
            colName.add("DATA_TCPRLBonus");//21
            colName.add("DATA_TCEDEEditFlag");//22
            for(int i=0; i < BTrek.getPayroll().getTableRowCount(); i++){
                // going through each employee data one by one
                // refresh the internal data
                BTrek.getPayroll().setEmpPayrollData(i);
                Vector data_row = Payroll.getEmpPayroll().getTableData();
                Vector print_Vec = new Vector();
                   for(int j=0; j < data_row.size(); j++)
                    {
                        Vector curRow = (Vector)data_row.elementAt(j);
                        Vector table_vec = new Vector();
                        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
                        java.util.Date curDateValue = new java.util.Date(0);
                        curDateValue = (java.util.Date)(simpleDateFormat.parse(curRow.elementAt(0).toString()));
                        table_vec.add(curDateValue);
                        for(int loop_curRow=1;loop_curRow < curRow.size(); loop_curRow++)
                                table_vec.add(curRow.elementAt(loop_curRow).toString());
                        print_Vec.add(table_vec);
                    }
                TableModel data = new MyTableModel(print_Vec, colName);
		        if(data != null){
		            //set the corresponding data to the report format
		            //and print
		            report.setData(data);
		            // header and footer
		            report.setProperty("FactoryName",
		            BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
		            report.setProperty("ProdLine",
		            BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
		            // report title
		            report.setProperty("PRLFrameTitle", BTrek.getRBString("PRLFrameTitle"));
		            report.setProperty("TotalDayNShift", Payroll.getEmpPayroll().getTotalDateNShift());
		            report.setProperty("EmpNameNSkill", Payroll.getEmpPayroll().getEmpNameNSkill());
		            report.setProperty("WSNormT",BTrek.getRBString("WSNormT"));
		            report.setProperty("WSOverT",BTrek.getRBString("WSOverT"));
		            report.setProperty("TotalValue", BTrek.getRBString("TotalValue"));
		            report.setProperty("ProdAmtProd",BTrek.getRBString("ProdAmtProd"));
		            report.setProperty("ProdTime",BTrek.getRBString("ProdTime"));
		            report.setProperty("ProdWage",BTrek.getRBString("ProdWage"));
		            report.setProperty("PRLBonus",BTrek.getRBString("PRLBonus"));
		            report.setProperty("ProdTotalWageL",BTrek.getRBString("ProdTotalWageL"));
		            report.setProperty("AvgEffNWagePerHr", Payroll.getEmpPayroll().getAvgEffNWagePerHr());
		            // report titleData
		            report.setProperty("DATA_NormAmt",Payroll.getEmpPayroll().getNormAmt());
		            report.setProperty("DATA_OTAmt",Payroll.getEmpPayroll().getOTAmt());
		            report.setProperty("DATA_GrandAmt",Payroll.getEmpPayroll().getGrandAmt());
		            report.setProperty("DATA_NormTime",Payroll.getEmpPayroll().getNormTime());
		            report.setProperty("DATA_OTTime",Payroll.getEmpPayroll().getOTTime());
		            report.setProperty("DATA_GrandTime",Payroll.getEmpPayroll().getGrandTime());
		            report.setProperty("DATA_NormWage",Payroll.getEmpPayroll().getNormWage());
		            report.setProperty("DATA_OTWage",Payroll.getEmpPayroll().getOTWage());
		            report.setProperty("DATA_GrandWage",Payroll.getEmpPayroll().getGrandWage());
		            report.setProperty("DATA_Bonus",Payroll.getEmpPayroll().getBonus());
		            // report field
                            report.setProperty("TCPRLWkDate", BTrek.getRBString("TCPRLWkDate"));
                            report.setProperty("TCShiftS", BTrek.getRBString("TCShiftS"));
                            report.setProperty("TCEDEOTS", BTrek.getRBString("TCEDEOTS"));
                            report.setProperty("TCELStn", BTrek.getRBString("TCELStn"));//4
                            report.setProperty("TCMONo", BTrek.getRBString("TCMONo"));
                            report.setProperty("TCMODesign", BTrek.getRBString("TCMODesign"));
                            report.setProperty("TCCSDBColor", BTrek.getRBString("TCCSDBColor"));
                             report.setProperty("TCCSDBSize", BTrek.getRBString("TCCSDBSize"));
                             //report.setProperty("TArticleSize", BTrek.getRBString("TArticleSize"));//8
                            //report.setProperty("SDBCodeShort", BTrek.getRBString("SDBCodeShort"));//8
                            //report.setProperty("SsizeDBCodeShort", BTrek.getRBString("SsizeDBCodeShort"));//8
                            report.setProperty("TCODBOpCode", BTrek.getRBString("TCODBOpCode"));
                            report.setProperty("TCEDEAmt", BTrek.getRBString("TCEDEAmt"));
                            report.setProperty("TCBundleCntS", BTrek.getRBString("TCBundleCntS"));
                            report.setProperty("TCProdTime", BTrek.getRBString("TCProdTime"));//12
                            report.setProperty("TCPDBPcsRate", BTrek.getRBString("TCPDBPcsRate"));
                            report.setProperty("TCPDBTimeRate", BTrek.getRBString("TCPDBTimeRate"));//16
                            report.setProperty("TCPDBSklRate", BTrek.getRBString("TCPDBSklRate"));
                            report.setProperty("TCPDBPayRate", BTrek.getRBString("TCPDBPayRate"));
                            report.setProperty("TCProdUnitHr", BTrek.getRBString("TCProdUnitHr"));
                            report.setProperty("TCAvgEffS", BTrek.getRBString("TCAvgEffS"));//20
                            report.setProperty("TCProdWage", BTrek.getRBString("TCProdWage"));
                            report.setProperty("TCPRLBonus", BTrek.getRBString("TCPRLBonus"));
                            report.setProperty("TCEDEEditFlag", BTrek.getRBString("TCEDEEditFlag"));
		            //put the report into the previewpane
		            send2PrintSilent("EmpPayroll"+String.valueOf(i), report, curPrtJob, PageFormat.LANDSCAPE);
		        }
		        else{
		            System.out.println("No data to print");
		        }
			}
        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }

     public static void printMOProdReportPage(){
	try{
            
            //reset the colName to allow XML colname matching to allow multi-language
            Vector colName = new Vector();
            colName.add("DATA_Table");
            Vector colName1 = new Vector();
            colName1.add("DATA_Table1");
            Vector colName2 = new Vector();
            colName2.add("DATA_Table2");
          //  TableModel data = new MyTableModel(BTrek.getMOProdReport().getTableData(), colName);
	    
            TableModel data1 = new MyTableModel(BTrek.getMOProdReport().getTableDataorder(), colName);
            TableModel data2 = new MyTableModel(BTrek.getMOProdReport().getTableDataproduction(), colName1);
            TableModel data3 = new MyTableModel(BTrek.getMOProdReport().getTableDataBal(), colName2);
            Vector MOInfoVec = BTrek.getMOProdReport().MOProdRptInfo();
            String strxml="MOProdReport1.xml";
            if(data1.getRowCount()==2)
                strxml="MOProdReport2.xml";
            else if(data1.getRowCount()==3)
                strxml="MOProdReport3.xml";
            else if(data1.getRowCount()==4)
                strxml="MOProdReport4.xml";
            else if(data1.getRowCount()==5)
                strxml="MOProdReport5.xml";
            else if(data1.getRowCount()==6)
                strxml="MOProdReport6.xml";
            else if(data1.getRowCount()==7)
                strxml="MOProdReport7.xml";
            else if(data1.getRowCount()==8)
                strxml="MOProdReport8.xml";
            else if(data1.getRowCount()==9)
               strxml="MOProdReport9.xml";
            else if(data1.getRowCount()>=10)
               strxml="MOProdReport10.xml";
          //  String fileName = resrcRootDir+"MOProdReport.xml";
            String fileName = resrcRootDir+strxml;
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            JFreeReport report = generator.parseReport(inFile);
            
            if(data1 != null){
                //report.setData(data1);
                report.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report.setProperty("MDBMOProdRpt", BTrek.getRBString("MPRFrameTitle"));
                report.setProperty("MONo", MOInfoVec.elementAt(0).toString());
               // report.setProperty("design", MOInfoVec.elementAt(1).toString());
                report.setProperty("Opcode", MOInfoVec.elementAt(2).toString());
                report.setProperty("MOProdComp", MOInfoVec.elementAt(3).toString());
                
                report.setProperty("orderTable_sizeTitle", MOInfoVec.elementAt(4).toString());
                report.setProperty("ordertableHeader1", MOInfoVec.elementAt(5).toString());
                report.setProperty("ordertableHeader2", MOInfoVec.elementAt(6).toString());
                report.setProperty("DATA_Table0",data1.getValueAt(0, 0).toString());
                if(data1.getRowCount()>1)
                    report.setProperty("DATA_Table1",data1.getValueAt(1, 0).toString());
                if(data1.getRowCount()>2)
                    report.setProperty("DATA_Table2",data1.getValueAt(2, 0).toString());
                if(data1.getRowCount()>3)
                    report.setProperty("DATA_Table3",data1.getValueAt(3, 0).toString());
                if(data1.getRowCount()>4)
                    report.setProperty("DATA_Table4",data1.getValueAt(4, 0).toString());
                if(data1.getRowCount()>5)
                    report.setProperty("DATA_Table5",data1.getValueAt(5, 0).toString());
                if(data1.getRowCount()>6)
                    report.setProperty("DATA_Table6",data1.getValueAt(6, 0).toString());
                if(data1.getRowCount()>7)
                    report.setProperty("DATA_Table7",data1.getValueAt(7, 0).toString());
                if(data1.getRowCount()>8)
                    report.setProperty("DATA_Table8",data1.getValueAt(8, 0).toString());
                if(data1.getRowCount()>9)
                    report.setProperty("DATA_Table9",data1.getValueAt(9, 0).toString());
                report.setProperty("ordertableSummary", MOInfoVec.elementAt(7).toString());
                
//                report.setProperty("orderTable_sizeTitle", data.getValueAt(0, 0).toString());
//                report.setProperty("ordertableHeader1", data.getValueAt(0, 1).toString());
//                report.setProperty("ordertableHeader2", data.getValueAt(0, 2).toString());
//                report.setProperty("ordertableSummary", data.getValueAt(0, 3).toString());
                                
                report.setProperty("prodTableTitle", MOInfoVec.elementAt(8).toString());
                report.setProperty("tableHeader1", MOInfoVec.elementAt(9).toString());
                report.setProperty("tableHeader2", MOInfoVec.elementAt(10).toString());
                //report.setProperty("DATA_Table1",data2);
                report.setProperty("DATA_Table10",data2.getValueAt(0, 0).toString());
                if(data2.getRowCount()>1)
                    report.setProperty("DATA_Table11",data2.getValueAt(1, 0).toString());
                if(data2.getRowCount()>2)
                    report.setProperty("DATA_Table12",data2.getValueAt(2, 0).toString());
                if(data2.getRowCount()>3)
                    report.setProperty("DATA_Table13",data2.getValueAt(3, 0).toString());
                if(data2.getRowCount()>4)
                    report.setProperty("DATA_Table14",data2.getValueAt(4, 0).toString());
                if(data2.getRowCount()>5)
                    report.setProperty("DATA_Table15",data2.getValueAt(5, 0).toString());
                if(data2.getRowCount()>6)
                    report.setProperty("DATA_Table16",data2.getValueAt(6, 0).toString());
                if(data2.getRowCount()>7)
                    report.setProperty("DATA_Table17",data2.getValueAt(7, 0).toString());
                if(data2.getRowCount()>8)
                    report.setProperty("DATA_Table18",data2.getValueAt(8, 0).toString());
                if(data2.getRowCount()>9)
                    report.setProperty("DATA_Table19",data2.getValueAt(9, 0).toString());
                report.setProperty("tableSummary", MOInfoVec.elementAt(11).toString());
                
                report.setProperty("balTable_sizeTitle", MOInfoVec.elementAt(12).toString());
                report.setProperty("BaltableHeader1", MOInfoVec.elementAt(13).toString());
                report.setProperty("BaltableHeader2", MOInfoVec.elementAt(14).toString());
                report.setProperty("DATA_Table20",data3.getValueAt(0, 0).toString());
                if(data3.getRowCount()>1)
                    report.setProperty("DATA_Table21",data3.getValueAt(1, 0).toString());
                if(data3.getRowCount()>2)
                    report.setProperty("DATA_Table22",data3.getValueAt(2, 0).toString());
                if(data3.getRowCount()>3)
                    report.setProperty("DATA_Table23",data3.getValueAt(3, 0).toString());
                if(data3.getRowCount()>4)
                    report.setProperty("DATA_Table24",data3.getValueAt(4, 0).toString());
                if(data3.getRowCount()>5)
                    report.setProperty("DATA_Table25",data3.getValueAt(5, 0).toString());
                if(data3.getRowCount()>6)
                    report.setProperty("DATA_Table26",data3.getValueAt(6, 0).toString());
                if(data3.getRowCount()>7)
                    report.setProperty("DATA_Table27",data3.getValueAt(7, 0).toString());
                if(data3.getRowCount()>8)
                    report.setProperty("DATA_Table28",data3.getValueAt(8, 0).toString());
                if(data3.getRowCount()>9)
                    report.setProperty("DATA_Table29",data3.getValueAt(9, 0).toString());
                report.setProperty("BaltableSummary", MOInfoVec.elementAt(15).toString());
               // System.out.print(report);
                send2Print("MOProdReport", report, PageFormat.LANDSCAPE);
            }
            else{
                System.out.println("No data to print");
            }
        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }

    public static void printRejectMatEW(){
       	JFreeReport [] report = new JFreeReport[2];
        TableModel [] dataLocal = new TableModel[2];
        String [] repname = new String[2];
        repname[0] = "Material";
        repname[1] = "Work";
        try{
            dataLocal[0] = null;
            String fileName = resrcRootDir+"RejectMat.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            report[0] = generator.parseReport(inFile);
            //reset the colName to allow XML colname matching to allow multi-language
            Vector colMatName = new Vector();
            colMatName.add("DATA_QCDBMat");
            colMatName.add("DATA_QCDBMatDesc");

            dataLocal[0] = new MyTableModel(BTrek.getQCRejectDb().getTableData(1), colMatName);

            if(dataLocal[0] != null){
                report[0].setData(dataLocal[0]);
                report[0].setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report[0].setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report[0].setProperty("QCDBMat", BTrek.getRBString("QCDBMat"));
                report[0].setProperty("TCQCDBMat", BTrek.getRBString("TCQCDBMat"));
                report[0].setProperty("TCQCDBMatDesc", BTrek.getRBString("TCQCDBMatDesc"));
            }
            else{
                System.out.println("No data to print");
            }
            //reset the colName to allow XML colname matching to allow multi-language
            dataLocal[1] = null;
            String fileName2 = resrcRootDir+"RejectWork.xml";
            File inFile2 = new File(fileName2);
            System.out.println("parsing xml file: "+fileName2);

            report[1] = generator.parseReport(inFile2);

            Vector colEwName = new Vector();
            colEwName.add("DATA_TCQCDBEw");
            colEwName.add("DATA_TCQCDBEwDesc");

            dataLocal[1] = new MyTableModel(BTrek.getQCRejectDb().getTableData(2), colEwName);
            if(dataLocal[1] != null){
                report[1].setData(dataLocal[1]);
                report[1].setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report[1].setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report[1].setProperty("QCDBEw", BTrek.getRBString("QCDBEw"));
                report[1].setProperty("TCQCDBEw", BTrek.getRBString("TCQCDBEw"));
                report[1].setProperty("TCQCDBEwDesc", BTrek.getRBString("TCQCDBEwDesc"));
            }
            else{
                System.out.println("No data to print");
            }

        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
        send2Print(repname, report);
    }
    public static void printSkillByOP(){
    	try{
            String fileName = resrcRootDir+"SkillByOperationCode.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            JFreeReport report = generator.parseReport(inFile);
            //reset the colName to allow XML colname matching to allow multi-language
            Vector colName = new Vector();
            
            colName.add("DATA_TCELEmpID");
            colName.add("DATA_TCELEmpNameS");
	    colName.add("DATA_TCSklAvgEff");
            colName.add("DATA_TCSklStartDate");
            colName.add("DATA_TCSklLastDate");
            colName.add("DATA_TCSklTotalPcsCnt");
            colName.add("DATA_TCSklTotalWkDur");
            TableModel data = new MyTableModel(BTrek.getOperationSkill().getTableData(), colName);

            if(data != null){
                report.setData(data);
                report.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report.setProperty("SklOpFrameTitle", BTrek.getRBString("SklOpFrameTitle"));
               
                report.setProperty("SkillbyOPinfo", BTrek.getOperationSkill().SkillbyOPinfo());
                
                report.setProperty("TCELEmpID", BTrek.getRBString("TCELEmpID"));
                report.setProperty("TCELEmpNameS", BTrek.getRBString("TCELEmpNameS"));
                report.setProperty("TCSklAvgEff", BTrek.getRBString("TCSklAvgEff"));
                report.setProperty("TCSklStartDate", BTrek.getRBString("TCSklStartDate"));
                report.setProperty("TCSklLastDate", BTrek.getRBString("TCSklLastDate"));
                report.setProperty("TCSklTotalPcsCnt", BTrek.getRBString("TCSklTotalPcsCnt"));
                report.setProperty("TCSklTotalWkDur", BTrek.getRBString("TCSklTotalWkDur"));
                send2Print("SkillByOPReport", report);
               // send2Print("SkillByOPReport", report, PageFormat.PORTRAIT);
            }
            else{
                System.out.println("No data to print");
            }
        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
    public static void printSkillByEmp(){
    	try{
            String fileName = resrcRootDir+"SkillByEmpCode.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            JFreeReport report = generator.parseReport(inFile);
            //reset the colName to allow XML colname matching to allow multi-language
            Vector colName = new Vector();
            
            colName.add("DATA_TCODBOpCode");
            colName.add("DATA_TCODBDesc");
	    colName.add("DATA_TCSklAvgEff");
            colName.add("DATA_TCSklStartDate");
            colName.add("DATA_TCSklLastDate");
            colName.add("DATA_TCSklTotalPcsCnt");
            colName.add("DATA_TCSklTotalWkDur");
            TableModel data = new MyTableModel(BTrek.getEmployeeSkill().getTableData(), colName);

            if(data != null){
                report.setData(data);
                report.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report.setProperty("SklEmpFrameTitle", BTrek.getRBString("SklOpFrameTitle"));
               
                report.setProperty("SkillbyEMPinfo", BTrek.getEmployeeSkill().SkillbyEMPinfo());
                
                report.setProperty("TCODBOpCode", BTrek.getRBString("TCODBOpCode"));
                report.setProperty("TCODBDesc", BTrek.getRBString("TCODBDesc"));
                report.setProperty("TCSklAvgEff", BTrek.getRBString("TCSklAvgEff"));
                report.setProperty("TCSklStartDate", BTrek.getRBString("TCSklStartDate"));
                report.setProperty("TCSklLastDate", BTrek.getRBString("TCSklLastDate"));
                report.setProperty("TCSklTotalPcsCnt", BTrek.getRBString("TCSklTotalPcsCnt"));
                report.setProperty("TCSklTotalWkDur", BTrek.getRBString("TCSklTotalWkDur"));
                send2Print("SkillByEmpReport", report);
               // send2Print("SkillByOPReport", report, PageFormat.PORTRAIT);
            }
            else{
                System.out.println("No data to print");
            }
        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
    public static void printQCMORepairReport(){
    	try{
            String fileName = resrcRootDir+"QCMORepairReport.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            JFreeReport report = generator.parseReport(inFile);
            //reset the colName to allow XML colname matching to allow multi-language
            Vector colName = new Vector();
            
            colName.add("DATA_TCODBOpCode");
            colName.add("DATA_TCODBDesc");
	    colName.add("DATA_TCELEmpID");
            colName.add("DATA_TCELEmpNameS");
            colName.add("DATA_TCProdAmtProd");
            colName.add("DATA_Qty");
            colName.add("DATA_TC%");
            TableModel data = new MyTableModel(BTrek.getQCReport().getMORepairTableData(), colName);

            if(data != null){
                report.setData(data);
                report.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report.setProperty("QCRPTFrameTitle", BTrek.getRBString("QCRPTFrameTitle"));
                report.setProperty("QCMORepairInfo", BTrek.getQCReport().QCMORepairInfo());
                report.setProperty("TCODBOpCode", BTrek.getRBString("TCODBOpCode"));
                report.setProperty("TCODBDesc", BTrek.getRBString("TCODBDesc"));
                report.setProperty("TCELEmpID", BTrek.getRBString("TCELEmpID"));
                report.setProperty("TCELEmpNameS", BTrek.getRBString("TCELEmpNameS"));
                report.setProperty("TCProdAmtProd", BTrek.getRBString("TCProdAmtProd"));
                report.setProperty("Qty", BTrek.getRBString("Qty"));
                report.setProperty("TC%", BTrek.getRBString("TC%"));

                send2Print("QCMORepairReport", report, PageFormat.LANDSCAPE);
            }
            else{
                System.out.println("No data to print");
            }
        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
    
    public static void printQCMORjMatReport(){
    	try{
            String fileName = resrcRootDir+"QCMORjMatReport.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            JFreeReport report = generator.parseReport(inFile);
            //reset the colName to allow XML colname matching to allow multi-language
            Vector colName = new Vector();       
            colName.add("DATA_TCQCDBMat");
            colName.add("DATA_TCQCDBMatDesc");
            colName.add("PQCSTN");
            colName.add("TCELEmpID");
            colName.add("DATA_Qty");
            colName.add("DATA_TC%");

            TableModel data = new MyTableModel(BTrek.getQCReport().getMORjMatTableData(), colName);

            if(data != null){
                report.setData(data);
                report.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report.setProperty("QCRPTFrameTitle", BTrek.getRBString("QCRPTFrameTitle"));
                report.setProperty("QCMORjMatInfo", BTrek.getQCReport().QCMORjMatInfo());
                report.setProperty("TCQCDBMat", BTrek.getRBString("TCQCDBMat"));
                report.setProperty("TCQCDBMatDesc", BTrek.getRBString("TCQCDBMatDesc"));
                report.setProperty("QCStn", BTrek.getRBString("QCStn"));
                report.setProperty("QCSupervisor",BTrek.getRBString("QCSupervisor"));
                report.setProperty("Qty", BTrek.getRBString("Qty"));
                report.setProperty("TC%", BTrek.getRBString("TC%"));

                send2Print("QCMORjMatReport", report, PageFormat.LANDSCAPE);
            }
            else{
                System.out.println("No data to print");
            }
        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
    
    public static void printQCMORjEwReport(){
    	try{
            String fileName = resrcRootDir+"QCMORjEwReport.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            JFreeReport report = generator.parseReport(inFile);
            //reset the colName to allow XML colname matching to allow multi-language
            Vector colName = new Vector();
            colName.add("DATA_TCELEmpID");
            colName.add("DATA_TCELEmpNameS");
	    colName.add("DATA_TCQCDBEw");
            colName.add("DATA_TCQCDBEwDesc");
            colName.add("DATA_TCODBOpCode");
            colName.add("DATA_TCODBDesc");
            colName.add("PQCSTN");
            colName.add("TCELEmpID");
            colName.add("DATA_Qty");
            colName.add("DATA_TC%");

            TableModel data = new MyTableModel(BTrek.getQCReport().getMORjEwTableData(), colName);

            if(data != null){
                report.setData(data);
                report.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report.setProperty("QCRPTFrameTitle", BTrek.getRBString("QCRPTFrameTitle"));
                report.setProperty("QCMORjEwInfo", BTrek.getQCReport().QCMORjEwInfo());
                report.setProperty("ELEmpID", BTrek.getRBString("ELEmpID"));
                report.setProperty("TCELEmpNameS", BTrek.getRBString("TCELEmpNameS"));
                report.setProperty("TCQCDBEw", BTrek.getRBString("TCQCDBEw"));
                report.setProperty("TCQCDBEwDesc", BTrek.getRBString("TCQCDBEwDesc"));
                report.setProperty("TCODBOpCode", BTrek.getRBString("TCODBOpCode"));
                report.setProperty("TCODBDesc", BTrek.getRBString("TCODBDesc"));
                report.setProperty("QCStn", BTrek.getRBString("QCStn"));
                report.setProperty("QCSupervisor",BTrek.getRBString("QCSupervisor"));
                report.setProperty("Qty", BTrek.getRBString("Qty"));
                report.setProperty("TC%", BTrek.getRBString("TC%"));

                send2Print("QCMORjEwReport", report, PageFormat.LANDSCAPE);
            }
            else{
                System.out.println("No data to print");
            }
        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }

    public static void printQCMORjEwWorkRejReport(){
    	try{
            String fileName = resrcRootDir+"QCMORjEwWorkRejReport.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            JFreeReport report = generator.parseReport(inFile);
            //reset the colName to allow XML colname matching to allow multi-language
            Vector colName = new Vector();
            colName.add("DATA_TCELEmpID");
            colName.add("DATA_TCELEmpNameS");
	    colName.add("DATA_TCQCDBEw");
            colName.add("DATA_TCQCDBEwDesc");
            colName.add("PQCSTN");
            colName.add("TCELEmpID");
            colName.add("DATA_Qty");
            colName.add("DATA_TC%");

            TableModel data = new MyTableModel(BTrek.getQCReport().getMORjEwTableData(), colName);

            if(data != null){
                report.setData(data);
                report.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report.setProperty("QCRPTFrameTitle", BTrek.getRBString("QCRPTFrameTitle"));
                report.setProperty("QCMORjEwInfo", BTrek.getQCReport().QCMORjEwInfo());
                report.setProperty("ELEmpID", BTrek.getRBString("ELEmpID"));
                report.setProperty("TCELEmpNameS", BTrek.getRBString("TCELEmpNameS"));
                report.setProperty("TCQCDBEw", BTrek.getRBString("TCQCDBEw"));
                report.setProperty("TCQCDBEwDesc", BTrek.getRBString("TCQCDBEwDesc"));
                report.setProperty("QCStn", BTrek.getRBString("QCStn"));
                report.setProperty("QCSupervisor",BTrek.getRBString("QCSupervisor"));
                report.setProperty("Qty", BTrek.getRBString("Qty"));
                report.setProperty("TC%", BTrek.getRBString("TC%"));

                send2Print("QCMORjEwWorkRejReport", report, PageFormat.LANDSCAPE);
            }
            else{
                System.out.println("No data to print");
            }
        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
    
    public static void printQCEmpRepairReport(){
    	try{
            String fileName1 = resrcRootDir+"QCEmpRepairReport.xml";
            File inFile1 = new File(fileName1);
            System.out.println("parsing xml file: "+fileName1);
            JFreeReport report1 = generator.parseReport(inFile1);
            //reset the colName to allow XML colname matching to allow multi-language
            Vector colName = new Vector();
            colName.add("DATA_MONo");
            colName.add("DATA_MODesign");
//	    colName.add("DATA_CSDBColor");
//            colName.add("DATA_CSDBSize");
             colName.add("DATA_TDsnColor");
            colName.add("DATA_TArticleSize");//7
            colName.add("DATA_SDBCodeShort");//7
            colName.add("DATA_SsizeDBCodeShort");//7
            
            colName.add("DATA_TCODBOpCode");
            colName.add("DATA_TCODBDesc");
	   // colName.add("DATA_TCEmpInsBundleNo");
            colName.add("DATA_TCELStation");
            colName.add("DATA_Qty");
            colName.add("DATA_TC%");

            TableModel data = new MyTableModel(BTrek.getQCEmpReport().getRepairTableData(), colName);

            if(data != null){
                report1.setData(data);
                report1.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report1.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report1.setProperty("QCEmpRPTFrameTitle", BTrek.getRBString("QCEmpRPTFrameTitle"));
                report1.setProperty("QCEmpRepairInfo", BTrek.getQCEmpReport().QCEmpRepairInfo());
                //report field table
                report1.setProperty("MONo", BTrek.getRBString("MONo"));
                report1.setProperty("MODesign", BTrek.getRBString("MODesign"));
//                report1.setProperty("CSDBColor", BTrek.getRBString("CSDBColor"));
//                report1.setProperty("CSDBSize", BTrek.getRBString("CSDBSize"));
                report1.setProperty("TDsnColor", BTrek.getRBString("TDsnColor"));
                report1.setProperty("TArticleSize", BTrek.getRBString("TArticleSize"));//8
                report1.setProperty("SDBCodeShort", BTrek.getRBString("SDBCodeShort"));//8
                report1.setProperty("SsizeDBCodeShort", BTrek.getRBString("SsizeDBCodeShort"));//8
                
                
                report1.setProperty("TCODBOpCode", BTrek.getRBString("TCODBOpCode"));
                report1.setProperty("TCODBDesc", BTrek.getRBString("TCODBDesc"));
              //  report1.setProperty("TCEmpInsBundleNo", BTrek.getRBString("TCEmpInsBundleNo"));
                report1.setProperty("TCELStation", BTrek.getRBString("TCELStation"));
                report1.setProperty("Qty", BTrek.getRBString("Qty"));
                report1.setProperty("TC%", BTrek.getRBString("TC%"));
                send2Print("QCEmpRepairReport", report1, PageFormat.LANDSCAPE);
            }
            else{
                System.out.println("No data to print");
            }
        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
    
    public static void printQCEmpRepairByOpReport(){
    	try{
            String fileName1 = resrcRootDir+"QCEmpRepairbyOpReport.xml";
            File inFile1 = new File(fileName1);
            System.out.println("parsing xml file: "+fileName1);
            JFreeReport report1 = generator.parseReport(inFile1);
            //reset the colName to allow XML colname matching to allow multi-language
            Vector colName = new Vector();
            colName.add("DATA_MONo");
            colName.add("DATA_MODesign");
//	    colName.add("DATA_CSDBColor");
//            colName.add("DATA_CSDBSize");
            colName.add("DATA_TDsnColor");
            colName.add("DATA_TArticleSize");//7
            colName.add("DATA_SDBCodeShort");//7
            colName.add("DATA_SsizeDBCodeShort");//7
            colName.add("DATA_TCODBOpCode");
            colName.add("DATA_TCODBDesc");
	    colName.add("DATA_Qty");
            colName.add("DATA_TC%");

            TableModel data = new MyTableModel(BTrek.getQCEmpReport().getRepairTableData(), colName);

            if(data != null){
                report1.setData(data);
                report1.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report1.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report1.setProperty("QCEmpRPTFrameTitle", BTrek.getRBString("QCEmpRPTFrameTitle"));
                report1.setProperty("QCEmpRepairInfo", BTrek.getQCEmpReport().QCEmpRepairInfo());
                //report field table
                report1.setProperty("MONo", BTrek.getRBString("MONo"));
                report1.setProperty("MODesign", BTrek.getRBString("MODesign"));
//                report1.setProperty("CSDBColor", BTrek.getRBString("CSDBColor"));
//                report1.setProperty("CSDBSize", BTrek.getRBString("CSDBSize"));
                report1.setProperty("TDsnColor", BTrek.getRBString("TDsnColor"));
                report1.setProperty("TArticleSize", BTrek.getRBString("TArticleSize"));//8
                report1.setProperty("SDBCodeShort", BTrek.getRBString("SDBCodeShort"));//8
                report1.setProperty("SsizeDBCodeShort", BTrek.getRBString("SsizeDBCodeShort"));//8
                
                report1.setProperty("TCODBOpCode", BTrek.getRBString("TCODBOpCode"));
                report1.setProperty("TCODBDesc", BTrek.getRBString("TCODBDesc"));
                report1.setProperty("Qty", BTrek.getRBString("Qty"));
                report1.setProperty("TC%", BTrek.getRBString("TC%"));

                send2Print("QCEmpRepairbyOpReport", report1, PageFormat.LANDSCAPE);
            }
            else{
                System.out.println("No data to print");
            }
        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
    
     public static void printQCEmpRejectReport(){
    	try{
            //Print QCEmpReport for Reject
            String fileName = resrcRootDir+"QCEmpRejectReport.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            JFreeReport report = generator.parseReport(inFile);
            //reset the colName to allow XML colname matching to allow multi-language
            Vector colName = new Vector();
            colName.add("DATA_MONo");
            colName.add("DATA_MODesign");
	    
            //colName.add("DATA_CSDBSize");
            colName.add("DATA_TDsnColor");
            colName.add("DATA_TArticleSize");//7
            colName.add("DATA_SDBCodeShort");//7
            colName.add("DATA_SsizeDBCodeShort");//7
            colName.add("DATA_TCQCDBEw");
            colName.add("DATA_TCQCDBEwDesc");
            colName.add("DATA_TCODBOpCode");
            colName.add("DATA_TCODBDesc");
            colName.add("PQCSTN");
            colName.add("TCELEmpID");
            colName.add("DATA_Qty");
            colName.add("DATA_TC%");

            TableModel data = new MyTableModel(BTrek.getQCEmpReport().getRejectTableData(), colName);

            if(data != null){
                report.setData(data);
                report.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report.setProperty("QCEmpRPTFrameTitle", BTrek.getRBString("QCEmpRPTFrameTitle"));
                report.setProperty("QCEmpRejectInfo", BTrek.getQCEmpReport().QCEmpRejectInfo());
                //report field table
                report.setProperty("MONo", BTrek.getRBString("MONo"));
                report.setProperty("MODesign", BTrek.getRBString("MODesign"));
                //report.setProperty("CSDBColor", BTrek.getRBString("CSDBColor"));
                report.setProperty("TDsnColor", BTrek.getRBString("TDsnColor"));
                report.setProperty("TArticleSize", BTrek.getRBString("TArticleSize"));//8
                report.setProperty("SDBCodeShort", BTrek.getRBString("SDBCodeShort"));//8
                report.setProperty("SsizeDBCodeShort", BTrek.getRBString("SsizeDBCodeShort"));//8
                
                report.setProperty("TCQCDBEw", BTrek.getRBString("TCQCDBEw"));
                report.setProperty("TCQCDBEwDesc", BTrek.getRBString("TCQCDBEwDesc"));
                report.setProperty("TCODBOpCode", BTrek.getRBString("TCODBOpCode"));
                report.setProperty("TCODBDesc", BTrek.getRBString("TCODBDesc"));
                report.setProperty("QCStn", BTrek.getRBString("QCStn"));
                report.setProperty("QCSupervisor",BTrek.getRBString("QCSupervisor"));
                report.setProperty("Qty", BTrek.getRBString("Qty"));
                report.setProperty("TC%", BTrek.getRBString("TC%"));

                send2Print("QCEmpRejectReport", report, PageFormat.LANDSCAPE);
            }
            else{
                System.out.println("No data to print");
            }
        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
     
   public static void printQCEmpRejectByWorkRejReport(){
    	try{
            //Print QCEmpReport for Reject
            String fileName = resrcRootDir+"QCEmpRejectByWorkRejReport.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            JFreeReport report = generator.parseReport(inFile);
            //reset the colName to allow XML colname matching to allow multi-language
            Vector colName = new Vector();
            colName.add("DATA_MONo");
            colName.add("DATA_MODesign");
//	    colName.add("DATA_CSDBColor");
//            colName.add("DATA_CSDBSize");
             colName.add("DATA_TDsnColor");
            colName.add("DATA_TArticleSize");//7
            colName.add("DATA_SDBCodeShort");//7
            colName.add("DATA_SsizeDBCodeShort");//7
            colName.add("DATA_TCQCDBEw");
            colName.add("DATA_TCQCDBEwDesc");
            colName.add("PQCSTN");
            colName.add("TCELEmpID");
            colName.add("DATA_Qty");
            colName.add("DATA_TC%");

            TableModel data = new MyTableModel(BTrek.getQCEmpReport().getRejectTableData(), colName);

            if(data != null){
                report.setData(data);
                report.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report.setProperty("QCEmpRPTFrameTitle", BTrek.getRBString("QCEmpRPTFrameTitle"));
                report.setProperty("QCEmpRejectInfo", BTrek.getQCEmpReport().QCEmpRejectInfo());
                //report field table
                report.setProperty("MONo", BTrek.getRBString("MONo"));
                report.setProperty("MODesign", BTrek.getRBString("MODesign"));
//                report.setProperty("CSDBColor", BTrek.getRBString("CSDBColor"));
//                report.setProperty("CSDBSize", BTrek.getRBString("CSDBSize"));
                report.setProperty("TDsnColor", BTrek.getRBString("TDsnColor"));
                report.setProperty("TArticleSize", BTrek.getRBString("TArticleSize"));//8
                report.setProperty("SDBCodeShort", BTrek.getRBString("SDBCodeShort"));//8
                report.setProperty("SsizeDBCodeShort", BTrek.getRBString("SsizeDBCodeShort"));//8
                
                report.setProperty("TCQCDBEw", BTrek.getRBString("TCQCDBEw"));
                report.setProperty("TCQCDBEwDesc", BTrek.getRBString("TCQCDBEwDesc"));
                report.setProperty("QCStn", BTrek.getRBString("QCStn"));
                report.setProperty("QCSupervisor",BTrek.getRBString("QCSupervisor"));
                report.setProperty("Qty", BTrek.getRBString("Qty"));
                report.setProperty("TC%", BTrek.getRBString("TC%"));

                send2Print("QCEmpRejectByWorkRejReport", report, PageFormat.LANDSCAPE);
            }
            else{
                System.out.println("No data to print");
            }
        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }  
     
    public static void printProdPlannerReport(){
    	try{
            String fileName = resrcRootDir+"ProdPlannerReport.xml";
            File inFile = new File(fileName);
            System.out.println("parsing xml file: "+fileName);
            JFreeReport report = generator.parseReport(inFile);
            //reset the colName to allow XML colname matching to allow multi-language
            Vector colName = new Vector();
            colName.add("DATA_TCDSDBSeq");
            colName.add("DATA_TCODBOpCode");
            colName.add("DATA_TCODBDesc");
	    colName.add("DATA_TCODBSAM");
            colName.add("DATA_PPOperator");
            colName.add("DATA_SubMMachCode");
            colName.add("DATA_PPStationUnit");

            TableModel data = new MyTableModel(BTrek.getProdPlanner().getProdPlannerTableData(), colName);
          
            if(data != null){
                report.setData(data);
                report.setProperty("FactoryName", BTrek.getRBString("GSFacName")+"\n"+BTrek.getFacName());
                report.setProperty("ProdLine", BTrek.getRBString("GSProdLnNo")+"\n"+BTrek.getProductionLine());
                report.setProperty("PPRPTFrameTitle ", BTrek.getRBString("PPRPTFrameTitle"));
                report.setProperty("ProdPlannerInfo", BTrek.getProdPlanner().ProdPlannerInfo());
                report.setProperty("ProdPlannerInfo2", BTrek.getProdPlanner().ProdPlannerInfo2());    
                report.setProperty("TCDSDBSeq", BTrek.getRBString("TCDSDBSeq"));
                report.setProperty("TCODBOpCode", BTrek.getRBString("TCODBOpCode"));
                report.setProperty("TCODBDesc", BTrek.getRBString("TCODBDesc"));
                report.setProperty("TCODBSAM", BTrek.getRBString("TCODBSAM"));
                report.setProperty("PPOperator", BTrek.getRBString("PPOperator"));
                report.setProperty("SubMMachCode", BTrek.getRBString("SubMMachCode"));
                report.setProperty("PPStationUnit", BTrek.getRBString("PPStationUnit"));

                send2Print("ProdPlannerReport", report, PageFormat.LANDSCAPE);
            }
            else{
                System.out.println("No data to print");
            }
        } catch(Exception ex){
            JOptionPane.showMessageDialog(null, ex, BTrek.getRBString("Message"), 1);
        }
    }
    /******************************  Send2Printer module ********************************/
    /**********
     * single job printing
     *
     * with PageFormat.PORTRAIT as the default orientation
     **********/
    private static void send2Print(String jobName, JFreeReport report){
        send2Print(jobName, report, PageFormat.PORTRAIT);
    }
    /******
     * single job printing
     *
     * you can select the orientation of the paper to be portrait or landscape
     * by specify in the "orientation" parameter:
     *
     * PageFormat.PORTRAIT, PageFormat.LANDSCAPE , PageFormat.REVERSE_LANDSCAPE
     **********/
    private static void send2Print(String jobName, JFreeReport report, int orientation){
        try{
            //set orietation in the report generation
            PageFormat fmt = report.getPageDefinition().getPageFormat(0);
            fmt.setOrientation(orientation);
            report.setPageDefinition(new SimplePageDefinition(fmt));

            ReportPane _reportPane = new ReportPane (report);
            Book book = new Book();
            PrinterJob printerJob = PrinterJob.getPrinterJob();
            printerJob.setJobName(jobName);
            //set paper orientation in the printer
            PageFormat pageFormat = printerJob.defaultPage();
            
                PageFormat pf1 =(PageFormat) pageFormat.clone();
                Paper p= pageFormat.getPaper();
                p.setImageableArea(0, 0, pageFormat.getWidth(), pageFormat.getHeight());
                pf1.setPaper(p);
                PageFormat pf2 = printerJob.validatePage(pf1);
                
            pf2.setOrientation(orientation);
            for (int i = 0; i < _reportPane.getNumberOfPages(); i++){
               // book.append( _reportPane.getPrintable( i ), pageFormat );
                book.append( _reportPane.getPrintable( i ), pf2 );
            }

            if (printerJob.printDialog()) {
                try{
                    printerJob.setPageable(book);
                    printerJob.print();
                } catch (PrinterException exception){
                    System.err.println("sent2Print Printing Error: "+exception);
                }
            }
        } catch (Exception ex){
            System.err.println("sent2Print[] Error: "+ex);
        }
    }
    /**********SubMPayrollReport
     * printing with array of jobs
     *
     * with PageFormat.PORTRAIT as the default orientation
     **********/
    private static void send2Print(String[] jobName, JFreeReport[] report){
        send2Print(jobName, report, PageFormat.PORTRAIT);
    }
    /******
     * printing with array of jobs
     *
     * you can select the orientation of the paper to be portrait or landscape
     * by specify in the "orientation" parameter:
     *
     * PageFormat.PORTRAIT, PageFormat.LANDSCAPE , PageFormat.REVERSE_LANDSCAPE
     **********/
    private static void send2Print(String[] jobName, JFreeReport[] report, int orientation){
        PrinterJob printerJob = PrinterJob.getPrinterJob();
        //set paper orientation in the printer
        PageFormat pageFormat = printerJob.defaultPage();
        
            PageFormat pf1 =(PageFormat) pageFormat.clone();
            Paper p= pageFormat.getPaper();
            p.setImageableArea(0, 0, pageFormat.getWidth(), pageFormat.getHeight());
            pf1.setPaper(p);
            PageFormat pf2 = printerJob.validatePage(pf1);
            pf2.setOrientation(orientation);
        //pageFormat.setOrientation(orientation);

        if (printerJob.printDialog()) {
            PrintService service = printerJob.getPrintService();
            try{
                int jobCount = report.length;
                for(int k=0; k < jobCount; k++){
                    //set orietation in the report generation
                    PageFormat fmt = report[k].getPageDefinition().getPageFormat(0);
                    fmt.setOrientation(orientation);
                    report[k].setPageDefinition(new SimplePageDefinition(fmt));
                    ReportPane _reportPane = new ReportPane (report[k]);
                    Book book = new Book();
                    for (int i = 0; i < _reportPane.getNumberOfPages(); i++){
                       // book.append( _reportPane.getPrintable( i ), pageFormat );
                         book.append( _reportPane.getPrintable( i ), pf2 );
                    }
                    printerJob.setJobName(jobName[k]);
                    printerJob.setPageable(book);
                    printerJob.print();
                }
            } catch (PrinterException exception){
                System.err.println("sent2Print[] Printing Error: "+exception);
            } catch (Exception ex){
                System.err.println("sent2Print[] Error: "+ex);
            }
        }
    }
    /******
     * single job printing - returning the printerJob setting for the next print job
     *
     * with PageFormat.PORTRAIT as the default orientation
     *
     * if the printJob is cancelled from the dialog,
     * printerJob is set to null to indicate cancellation
     *
     **********/

    private static PrinterJob send2Print_RtnPtrJob(String jobName, JFreeReport report){
        return send2Print_RtnPtrJob(jobName, report, PageFormat.PORTRAIT);
    }
    /******
     * single job printing - returning the printerJob setting for the next print job
     *
     * you can select the orientation of the paper to be portrait or landscape
     * by specify in the "orientation" parameter:
     *
     * PageFormat.PORTRAIT, PageFormat.LANDSCAPE , PageFormat.REVERSE_LANDSCAPE
     *
     * if the printJob is cancelled from the dialog,
     * printerJob is set to null to indicate cancellation
     *
     **********/

    private static PrinterJob send2Print_RtnPtrJob(String jobName, JFreeReport report, int orientation){
        PrinterJob printerJob = PrinterJob.getPrinterJob();
        try{
            //set orietation in the report generation
            PageFormat fmt = report.getPageDefinition().getPageFormat(0);
            fmt.setOrientation(orientation);
            report.setPageDefinition(new SimplePageDefinition(fmt));
            ReportPane _reportPane = new ReportPane (report);
            Book book = new Book();
            printerJob.setJobName(jobName);
            //set orietation in the printer
            PageFormat pageFormat = printerJob.defaultPage();
            
                PageFormat pf1 =(PageFormat) pageFormat.clone();
                Paper p= pageFormat.getPaper();
                p.setImageableArea(0, 0, pageFormat.getWidth(), pageFormat.getHeight());
                pf1.setPaper(p);
                PageFormat pf2 = printerJob.validatePage(pf1);
                pf2.setOrientation(orientation);
//            pageFormat.setOrientation(orientation);
            for (int i = 0; i < _reportPane.getNumberOfPages(); i++){
//                book.append( _reportPane.getPrintable( i ), pageFormat );
                book.append( _reportPane.getPrintable( i ), pf2 );
            }
            if (printerJob.printDialog()) {
                try{
                    printerJob.setPageable(book);
                    printerJob.print();
                } catch (PrinterException exception){
                    System.err.println("send2Print_RtnPtrJob Printing Error: "+exception);
                }
            }
            else{
                printerJob = null;
            }
        } catch (Exception ex){
            System.err.println("send2Print_RtnPtrJob Error: "+ex);
        }
        return printerJob;
    }

    /******
     * single job silent printing using the specified printerJob setting - no print dialog
     *
     * with PageFormat.PORTRAIT as the default orientation
     *
     **********/
    private static void send2PrintSilent(String jobName, JFreeReport report, PrinterJob printerJob){
        send2PrintSilent(jobName, report, printerJob, PageFormat.PORTRAIT);
    }
    /******
     * single job silent printing using the specified printerJob setting - no print dialog
     *
     * you can select the orientation of the paper to be portrait or landscape
     * by specify in the "orientation" parameter:
     *
     * PageFormat.PORTRAIT, PageFormat.LANDSCAPE , PageFormat.REVERSE_LANDSCAPE
     *
     **********/
    private static void send2PrintSilent(String jobName, JFreeReport report, PrinterJob printerJob, int orientation){
        if(printerJob == null){
            //quit silent printing if printerJob is null
            return;
        }
        try{
            //set orietation in the report generation
            PageFormat fmt = report.getPageDefinition().getPageFormat(0);
            fmt.setOrientation(orientation);
            report.setPageDefinition(new SimplePageDefinition(fmt));
            ReportPane _reportPane = new ReportPane (report);
            Book book = new Book();
            printerJob.setJobName(jobName);
            //set orietation in the printer
            PageFormat pageFormat = printerJob.defaultPage();
                PageFormat pf1 =(PageFormat) pageFormat.clone();
                Paper p= pageFormat.getPaper();
                p.setImageableArea(0, 0, pageFormat.getWidth(), pageFormat.getHeight());
                pf1.setPaper(p);
                PageFormat pf2 = printerJob.validatePage(pf1);
                pf2.setOrientation(orientation);
////            pageFormat.setOrientation(orientation);
            for (int i = 0; i < _reportPane.getNumberOfPages(); i++){
               // book.append( _reportPane.getPrintable( i ), pageFormat );
                book.append( _reportPane.getPrintable( i ), pf2 );
            }
            printerJob.setPageable(book);
            printerJob.print();
        } catch (PrinterException exception){
            System.err.println("sent2PrintSilent Printing Error: "+exception);
        } catch (Exception ex){
            System.err.println("sent2PrintSilent Error: "+ex);
        }
    }
}
