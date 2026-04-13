/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.smartmrt.production;

import java.io.File;  // Import the File class
import java.io.FileWriter;
import java.io.IOException; 
/**
 *
 * @author User
 */
public class createFile {
    public static void main(String[] args) {
    try {
      File myObj = new File("D:\\temp\\test\\Filename.txt");
      if (myObj.createNewFile()) {
        System.out.println("File created: " + myObj.getName());
      } else {
        System.out.println("File already exists.");
      }
    } catch (IOException e) {
      System.out.println("An error occurred.");
      e.printStackTrace();
    }
  }
}
