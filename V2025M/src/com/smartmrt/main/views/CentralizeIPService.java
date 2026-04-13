/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.smartmrt.main.views;

import com.smartmrt.BTrek;
import java.io.*;
import java.sql.*;
import java.util.*;

public class CentralizeIPService {

    public static Set<String> readCentralizeIPs(String filePath) throws IOException {

    Set<String> ips = new HashSet<>();
    boolean inNetworkSection = false;

    BufferedReader br = new BufferedReader(new FileReader(filePath));
    String line;

    while ((line = br.readLine()) != null) {
        line = line.trim();

        // detect section
        if (line.startsWith("[") && line.endsWith("]")) {
            inNetworkSection = line.equalsIgnoreCase("[Network]");
            continue;
        }

        // read only inside [Network]
        if (inNetworkSection && line.startsWith("All_lineIPAdrress=")) {
            String value = line.substring("All_lineIPAdrress=".length()).trim();

            for (String ip : value.split(",")) {
                if (!ip.trim().isEmpty()) {
                    ips.add(ip.trim());
                }
            }
            break; // only one line needed
        }
    }
    br.close();
    return ips;
}

    public static void syncFromSettingFile(String filePath) throws Exception {

    Set<String> fileIPs = readCentralizeIPs(filePath);
    if (fileIPs.isEmpty()) return;

    // 1. Read DB
    PreparedStatement psSel =
        BTrek.getDB().getPreStat(
            "SELECT IP_ADDRESS FROM [ONLINE_GLOBALDB].[dbo].[CENTRALIZEIP]"
        );

    Vector vec = BTrek.getDB().preQueryToVector(psSel);
    Set<String> dbIPs = new HashSet<>();
    for (Object o : vec) {
        dbIPs.add(o.toString());
    }

    // 2. Insert missing
    PreparedStatement psIns =
        BTrek.getDB().getPreStat(
            "INSERT INTO [ONLINE_GLOBALDB].[dbo].[CENTRALIZEIP] (IP_ADDRESS) VALUES (?)"
        );

    for (String ip : fileIPs) {
        if (!dbIPs.contains(ip)) {
            psIns.setString(1, ip);
            BTrek.getDB().preQueryToUpdateDB(psIns);
        }
    }

    // 3. Delete removed
    PreparedStatement psDel =
        BTrek.getDB().getPreStat(
            "DELETE FROM [ONLINE_GLOBALDB].[dbo].[CENTRALIZEIP] WHERE IP_ADDRESS = ?"
        );

    for (String ip : dbIPs) {
        if (!fileIPs.contains(ip)) {
            psDel.setString(1, ip);
            BTrek.getDB().preQueryToUpdateDB(psDel);
        }
    }
}

    public static void registerSelfIP(String localIP) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

}



