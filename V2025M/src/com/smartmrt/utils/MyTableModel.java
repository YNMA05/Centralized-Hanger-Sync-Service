//$Id: MyTableModel.java,v 1.4 2006/01/19 00:56:08 Singapore Machinery Exp $

/***
 * created by Singapore Machinery Phipatanasuphorn
 ***/
package com.smartmrt.utils;

import java.lang.Boolean;
import java.util.Vector;
import javax.swing.*;
import javax.swing.table.*;
import javax.swing.event.*;
import java.awt.Color;
import java.awt.Font;

public class MyTableModel extends AbstractTableModel {

    Vector columnNames;
    Vector data;

    Vector dataEditable;

    boolean DEFAULT_EDITABLE_VALUE = false;

    public MyTableModel(Vector dataValue, Vector colNames){
        data = dataValue;
        columnNames = colNames;

        //-- set cellEditable value to its default value
        if (data != null){
            dataEditable = new Vector();
            for(int i=0; i < data.size(); i++){
                Vector newRow = new Vector();
                for(int j=0; j < columnNames.size(); j++){
                    //set default to be false
                    newRow.add(new Boolean(DEFAULT_EDITABLE_VALUE));
                }
                dataEditable.add(newRow);
            }
        }
    }

    public MyTableModel(Vector dataValue, Vector colNames, boolean editable){
        data = dataValue;
        columnNames = colNames;

        //-- set cellEditable according to editable value
        if(data != null){
            dataEditable = new Vector();
            for(int i=0; i < data.size(); i++){
                Vector newRow = new Vector();
                for(int j=0; j < columnNames.size(); j++){
                    //set default to be false
                    newRow.add(new Boolean(editable));
                }
                dataEditable.add(newRow);
            }
        }
    }

    public int getColumnCount() {
        if(columnNames == null)
            return 0;
        return columnNames.size();
    }

    public int getRowCount() {
        if(data == null)
            return 0;
        return data.size();
    }

    public String getColumnName(int col) {
        return (String)columnNames.elementAt(col);
    }

    //return entire column Name vector
    public Vector getColumnNames(){
        return columnNames;
    }

    public Object getValueAt(int row, int col) {
        return ((Vector)data.elementAt(row)).elementAt(col);
    }

    /*
     * JTable uses this method to determine the default renderer/
     * editor for each cell.  If we didn't implement this method,
     * then the last column would contain text ("true"/"false"),
     * rather than a check box.
     */
    public Class getColumnClass(int c) {
        return getValueAt(0, c).getClass();
    }

    /*
     * Don't need to implement this method unless your table's
     * editable.
     */

    public boolean isCellEditable(int row, int col) {
        //Note that the data/cell address is constant,
        //no matter where the cell appears onscreen.

        Vector rowVec = (Vector)dataEditable.elementAt(row);
        Boolean cellEditableValue = (Boolean)rowVec.elementAt(col);
        return cellEditableValue.booleanValue();
    }

    public void setValueAt(Object value, int row, int col) {
        ((Vector)data.elementAt(row)).setElementAt(value, col);
        fireTableCellUpdated(row, col);
    }


    public void setEditableDefault(boolean editable){
        DEFAULT_EDITABLE_VALUE = editable;
    }

    /***
     * set column editable from col till the end of the col in the table
     *****/
    public void setStartEditColumn(int col){
        if(col < 0 || col > columnNames.size()){
            System.out.println("MyTableModel: setStartEditColumn: out of bound!");
            return;
        }

        for(int i=0; i < data.size(); i++){
            for(int j=col; j < columnNames.size(); j++){
                ((Vector)dataEditable.elementAt(i)).setElementAt(new Boolean(true), j);
            }
        }
    }

    /***
     * set column editable from col till the end of the col in the table
     *****/
    public void setStartEditColumn(int col, boolean editable){
        if(col < 0 || col > columnNames.size()){
            System.out.println("MyTableModel: setStartEditColumn: out of bound!");
            return;
        }

        for(int i=0; i < data.size(); i++){
            for(int j=col; j < columnNames.size(); j++){
                ((Vector)dataEditable.elementAt(i)).setElementAt(new Boolean(editable), j);
            }
        }
    }

    /***
     * set column editable between col_1 and col_2 (inclusive)
     *****/
    public void setEditableColumnInterval(int col_1, int col_2, boolean editable){
        if(col_1 < 0 || col_1 >= columnNames.size()){
            System.out.println("MyTableModel: setEditableColumnInterval: column 1 - out of bound!");
            return;
        }
        if(col_2 < 0 || col_2 >= columnNames.size()){
            System.out.println("MyTableModel: setEditableColumnInterval: column 2 - out of bound!");
            return;
        }
        if(col_1 > col_2){
            System.out.println("MyTableModel: setEditableColumnInterval: col 1 cannot be > col2 !!");
            return;
        }

        for(int i=0; i < data.size(); i++){
            for(int j=col_1; j <= col_2; j++){
                //System.out.println("setting editable for col:"+j+" at row: "+i);
                ((Vector)dataEditable.elementAt(i)).setElementAt(new Boolean(editable), j);
            }
        }
    }

    /***
     * set row editable between row_1 and row_2 (inclusive) 
     *****/
    public void setEditableRowInterval(int row_1, int row_2, boolean editable){

        //System.out.println("row 1:"+row_1+", row 2:"+row_2+", rowCount:"+getRowCount());

        if(row_1 < 0 || row_1 >= getRowCount()){
            System.out.println("MyTableModel: setEditableRowInterval: row 1 - out of bound!");
            return;
        }
        if(row_2 < 0 || row_2 >= getRowCount()){
            System.out.println("MyTableModel: setEditableRowInterval: row 2 - out of bound!");
            return;
        }
        if(row_1 > row_2){
            System.out.println("MyTableModel: setEditableRowInterval: row 1 cannot be > row2 !!");
            return;
        }

        for(int i=row_1; i <= row_2; i++){
            for(int j=0; j < getColumnCount(); j++){
                //System.out.println("setting editable for col:"+j+" at row: "+i);
                ((Vector)dataEditable.elementAt(i)).setElementAt(new Boolean(editable), j);
            }
        }
    }

    /*****
     * set individual cell editable/ not editable
     ******/

    public void setCellEditable(int row, int col, boolean editable){
        if(row < 0 || row >= getRowCount()){
            System.out.println("MyTableModel: setCellEditable: row - out of bound!");
            return;
        }
        if(col < 0 || col >= getColumnCount()){
            System.out.println("MyTableModel: setCellEditable: column - out of bound!");
            return;
        }

        ((Vector)dataEditable.elementAt(row)).setElementAt(new Boolean(editable), col);
    }

    /*****
     * insert multiple row of data at the given index, where rowData is 2 vector array
     ******/
    public void addRows(int rowIndex, Vector rowData){
        //check if the row length is the same as the rest of the table
        if(rowData.size() < 0)
            return;

        for(int i = 0; i < rowData.size(); i++){
            addRow(rowIndex + i, (Vector)rowData.elementAt(i));
        }
    }

    /*****
     * insert multiple row of data at the end, where rowData is 2 vector array
     ******/
    public void addRows(Vector rowData){
        if(rowData.size() < 0)
            return;

        for(int i = 0; i < rowData.size(); i++){
            addRow((Vector)rowData.elementAt(i));
        }
    }

    /****
     * insert a row in the table at the given index
     *****/
    public void addRow(int rowIndex, Vector rowData){
        //check if the row length is the same as the rest of the table
        if(rowData.size() != getColumnCount()){
            System.out.println("The data size does not match with the table column size!");
        }
        else if( (getRowCount() != 0) &&
                 (rowIndex < 0 || rowIndex >= getRowCount()) ){
            System.out.println("The row index, "+rowIndex+", does not exist in the table");
        }
        else {
            data.add(rowIndex, rowData);
            Vector newRowEditable = new Vector();

            if(rowIndex == 0){
                //add default editable setting for the new row
                for(int j=0; j < columnNames.size(); j++){
                    //set default to be false
                    newRowEditable.add(new Boolean(DEFAULT_EDITABLE_VALUE));
                }
            }
            else{
                Vector prevDataEdit = (Vector)dataEditable.elementAt(rowIndex-1);

                //add previous editable setting for the new row
                for(int j=0; j < columnNames.size(); j++){
                    newRowEditable.add(prevDataEdit.elementAt(j));
                }
            }

            dataEditable.add(rowIndex, newRowEditable);
            fireTableRowsInserted(rowIndex, rowIndex);
            //printDebugData();
        }
    }


    /****
     * insert a row at the last row
     *****/
    public void addRow(Vector rowData){
        int lastRow = getRowCount();

        data.add(rowData); //data.addElement(rowData); ?????

        Vector newRowEditable = new Vector();

        if(lastRow == 0){
            //add default editable setting for the new row
            for(int j=0; j < columnNames.size(); j++){
                //set default to be false
                newRowEditable.add(new Boolean(DEFAULT_EDITABLE_VALUE));
            }
        }
        else{
            Vector prevDataEdit = (Vector)dataEditable.elementAt(lastRow-1);

            //add previous editable setting for the new row
            for(int j=0; j < columnNames.size(); j++){
                newRowEditable.add(prevDataEdit.elementAt(j));
            }
        }

        dataEditable.add(newRowEditable);

        fireTableRowsInserted(lastRow, lastRow);
        //printDebugData();
    }

    /*****
     * set row at the index
     *****/

    public void replaceRow(int rowIndex, Vector rowData){
        //check if the row length is the same as the rest of the table
        if(rowData.size() != getColumnCount()){
            System.out.println("The data size does not match with the table column size!");
        }
        else if(rowIndex < 0 || rowIndex >= getRowCount()){
            System.out.println("The row index, "+rowIndex+", does not exist in the table");
        }
        else {
            data.setElementAt(rowData, rowIndex);
            //printDebugData();
        }
    }

    /****
     * remove a row in the table at row index
     ****/
    public Vector removeRow(int rowIndex){
        Vector removedRow = null;
        if(rowIndex < 0 || rowIndex >= getRowCount()){
            System.out.println("The row index, "+rowIndex+", does not exist in the table");
        }
        else{
            removedRow = (Vector)data.elementAt(rowIndex);
            data.removeElementAt(rowIndex);
            dataEditable.removeElementAt(rowIndex);
            fireTableRowsDeleted(rowIndex, rowIndex);
        }
        return removedRow;
    }

    /****
     * remove a last row in the table
     ****/
    public Vector removeLastRow(){
        return removeRow(getRowCount()-1);
    }

    /****
     * remove the array of the row from the table
     *****/
    public Vector removeRows(int rowIndex[]){
        Vector removedRows = new Vector();
        for(int i=0; i < rowIndex.length ; i++){
            removedRows.add(removeRow(rowIndex[i]-i));
        }
        return removedRows;
    }

    /***
     * remove all the data row
     *****/
    public void removeAllRows(){
        data.clear(); //remove all the data
        dataEditable.clear();
    }

    /****
     * insert a row in the table at the given index
     *****/
    public void addCol(int colIndex, String columnName, Vector columnData){
        //check if the colIndex is valid
        if(colIndex < 0 || colIndex >= getColumnCount()){
            System.out.println("The column index, "+colIndex+", does not exist in the table");
        }
        else{
            //check if the columnData as the same row as the data
            if(columnData.size() == data.size()){

                //add new column name
                columnNames.add(colIndex, columnName);

                //for every row, add the data appropiately

                if(colIndex == 0){
                    for(int i=0; i < data.size(); i++){
                        Vector rowData = (Vector)data.elementAt(i);
                        Vector rowDataEditable = (Vector)dataEditable.elementAt(i);
                        rowData.add(colIndex, columnData.elementAt(i));
                        rowDataEditable.add(colIndex, new Boolean(DEFAULT_EDITABLE_VALUE)); //use default edit flag value
                    }
                }
                else{
                    for(int i=0; i < data.size(); i++){
                        Vector rowData = (Vector)data.elementAt(i);
                        Vector rowDataEditable = (Vector)dataEditable.elementAt(i);
                        rowData.add(colIndex, columnData.elementAt(i));
                        rowDataEditable.add(colIndex, rowDataEditable.elementAt(colIndex-1)); //copy the edit flag from the prev column
                    }
                }

                fireTableStructureChanged(); //inform the listener that the table structure has changed
            }
            else{
                System.out.println("The column data size ["+columnData.size()+
                                   "] doesn't match with the table data row size ["+data.size()+"]!");
            }
        }
    }

    /****
     * insert a row in the table at the last index
     *****/
    public void addCol(String columnName, Vector columnData){
        if(columnData.size() == data.size()){
            int lastColIndex = columnNames.size() - 1;

            //add new column name
            columnNames.add(columnName);

            //for every row, add the data appropiately

            if(lastColIndex < 0){
                for(int i=0; i < data.size(); i++){
                    Vector rowData = (Vector)data.elementAt(i);
                    Vector rowDataEditable = (Vector)dataEditable.elementAt(i);
                    rowData.add(columnData.elementAt(i));
                    rowDataEditable.add(new Boolean(DEFAULT_EDITABLE_VALUE)); //use default edit flag value
                }
            }
            else{
                for(int i=0; i < columnData.size(); i++){
                    Vector rowData = (Vector)data.elementAt(i);
                    Vector rowDataEditable = (Vector)dataEditable.elementAt(i);
                    rowData.add(columnData.elementAt(i));
                    rowDataEditable.add(rowDataEditable.elementAt(lastColIndex)); //copy the edit flag from the prev column
                }
            }

            fireTableStructureChanged(); //inform the listener that the table structure has changed
        }
        else{
            System.out.println("The column data size ["+columnData.size()+
                               "] doesn't match with the table data row size ["+data.size()+"]!");
        }

    }

    /****
     * remove a column in the table at column index
     ****/
    public Vector removeCol(int colIndex){
        Vector removeVec = null;

        //check if the colIndex is valid
        if(colIndex < 0 || colIndex >= getColumnCount()){
            System.out.println("The column index, "+colIndex+", does not exist in the table");
        }
        else{
            removeVec = new Vector();

            //remove column name
            columnNames.removeElementAt(colIndex);

            //for every row, remove appropiate column data according to the colIndex
            for(int i=0; i < data.size(); i++){
                Vector rowData = (Vector)data.elementAt(i);
                Vector rowDataEditable = (Vector)dataEditable.elementAt(i);

                removeVec.add(rowData.remove(colIndex));
                rowDataEditable.removeElementAt(colIndex);
            }

            fireTableStructureChanged(); //inform the listener that the table structure has changed
        }

        return removeVec;
    }

    /****
     * remove a column in the table at last column
     ****/
    public Vector removeCol(){
        return removeCol(getColumnCount()-1);
    }


    /****
     * reset index number
     * 
     * danger: it assumes that the given column is correct, and it will overwrite all values
     *         in the column with the new index value.  (this is not a sorting function!)
     *         it will just help to provide commomly used function.
     ******/
    public void resetIndex(int colIndex){
        if(colIndex < 0 || colIndex >= getColumnCount()){
            System.out.println("The row index, "+colIndex+", does not exist in the table");
        }
        else if(getRowCount() == 0){
            // there is no need to reset.
            return;
        }
        else {
            for(int i = 0; i < getRowCount(); i++){
                ((Vector)data.elementAt(i)).setElementAt(new Integer(i+1), colIndex);
            }
        }
    }

    /******
     * move row of rowIndex up one position
     *******/
    public void moveRowUp(int rowIndex){
        if(rowIndex > 0 && rowIndex < getRowCount()){
            Object row = data.remove(rowIndex);
            data.add(rowIndex-1, row);
        }
    }

    /******
     * move row of rowIndex down one position
     *******/
    public void moveRowDown(int rowIndex){
        if(rowIndex >= 0 && rowIndex < (getRowCount()-1)){
            Object row = data.remove(rowIndex);
            data.add(rowIndex+1, row);
        }
    }

    /******
     * set the entire data vector
     * note: use it with precaution;
     *       assume the column size is the same as the previous data
     ******/
    public void setAllData(Vector newVector){
        data = newVector;
    }

    /******
     * return the entire data row in vector:
     * note: double vector
     *******/
    public Vector getAllData(){
        return data;
    }

    /*******
     * return the requested row data
     *******/
    public Vector getRowData(int rowIndex){
        if(rowIndex < 0 || rowIndex >= getRowCount()){
            System.out.println("The row index, "+rowIndex+", does not exist in the table");
        }
        else{
            return (Vector)data.elementAt(rowIndex);
        }
        return null;
    }

    /******
     * return the entire column name row in vector
     *******/
    public Vector getAllColName(){
        return columnNames;
    }


    /****************************
     * for debugging 
     ****************************/
    private void printDebugData() {
        int numRows = getRowCount();
        int numCols = getColumnCount();

        for (int i=0; i < numRows; i++) {
            System.out.print("    row " + i + ":");
            for (int j=0; j < numCols; j++) {
                System.out.print("  " + ((Vector)data.elementAt(i)).elementAt(j));
            }
            System.out.println();
        }
        System.out.println("--------------------------");
    }


}
