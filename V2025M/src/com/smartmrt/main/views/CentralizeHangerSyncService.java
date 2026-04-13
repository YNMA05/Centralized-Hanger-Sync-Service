package com.smartmrt.main.views;

import com.smartmrt.AppLogger;
import com.smartmrt.BTrek;
import java.sql.*;
import java.util.Vector;
import java.sql.Timestamp;
import java.time.LocalDate;

public class CentralizeHangerSyncService {

 public static void syncLocalToCentral(String sourceIP) {

    PreparedStatement psGetLastSync = null;
    PreparedStatement psSelectLocal = null;
    PreparedStatement psInsertCentral = null;
    PreparedStatement psUpsertSyncLog = null;
        AppLogger.log(
        CentralizeHangerSyncService.class.getSimpleName() +
        " | Centralize sync START for SOURCE_IP=" + sourceIP
    );

            long start = System.currentTimeMillis();

    try {
        //Timestamp lastSync = Timestamp.valueOf("2000-01-01 00:00:00");
        LocalDate today = LocalDate.now();
        Timestamp lastSync = Timestamp.valueOf(today.atStartOfDay());

        // 1?? Get last sync time
        psGetLastSync = BTrek.getMasterDB().getPreStat(
            "SELECT LAST_SUCCESS_SYNC FROM CENTRALIZE_SYNC_LOG WHERE SOURCE_IP=?"
        );
        psGetLastSync.setString(1, sourceIP);
        Vector v = BTrek.getMasterDB().preQueryToVector(psGetLastSync);
        if (v.size() > 0 && v.elementAt(0) != null) {
            lastSync = (Timestamp) v.elementAt(0);
        }

        // 2?? Read LOCAL data (LIMIT 1000)
        psSelectLocal = BTrek.getDB().getPreStat(
            "SELECT TOP 1000 HANGERNO,EMPID,CUTTINGLOT,DESIGNCODE,DESIGNCOLOR,DESIGNSIZE,MONO," +
            "OPCODE,CURWKDATE,HANGERLOGIN,PPH,STATIONID,PRODUCTIONLINE,SHIFT,REWORKHANGER,STATUS " +
            "FROM HANGERRECORD WHERE HANGERLOGIN > ? ORDER BY HANGERLOGIN"
        );
        psSelectLocal.setTimestamp(1, lastSync);

        Vector rows = BTrek.getDB().preQueryToVector(psSelectLocal);
        AppLogger.log("Rows fetched=" + rows.size());
        if (rows.size() == 0) {
            return; // nothing to sync
        }

        Timestamp maxSync = lastSync;

        // 3?? Prepare MASTER insert
        psInsertCentral = BTrek.getMasterDB().getPreStat(
            "IF NOT EXISTS (" +
            " SELECT 1 FROM CENTRALIZE_HANGER " +
            " WHERE HANGERLOGIN=? AND PRODUCTIONLINE=? AND HANGERNO=? AND EMPID=? AND STATIONID=? " +
            ") INSERT INTO CENTRALIZE_HANGER " +
            "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"
        );

        int batchCount = 0;

        for (Object obj : rows) {
            Vector row = (Vector) obj;

            // duplicate check params
            psInsertCentral.setObject(1, row.elementAt(9));  // HANGERLOGIN
            psInsertCentral.setObject(2, row.elementAt(12)); // PRODUCTIONLINE
            psInsertCentral.setObject(3, row.elementAt(0));  // HANGERNO
            psInsertCentral.setObject(4, row.elementAt(1));  // EMPID
            psInsertCentral.setObject(5, row.elementAt(11)); // STATIONID

            // insert values
            for (int i = 0; i < 16; i++) {
                psInsertCentral.setObject(i + 6, row.elementAt(i));
            }

            psInsertCentral.addBatch();
            batchCount++;

            if (batchCount % 500 == 0) {
                psInsertCentral.executeBatch();
            }

            Timestamp t = (Timestamp) row.elementAt(9);
            if (t.after(maxSync)) maxSync = t;
	//AppLogger.log(
          //      CentralizeHangerSyncService.class.getSimpleName() +
          //      " | SOURCE_IP=" + sourceIP +
          //      " | Records to sync=" + (rows.size() / 16)
         //   );
        }

        // Execute remaining batch
        if (batchCount % 500 != 0) {
            psInsertCentral.executeBatch();
            //updateEmployeeDaySummary(lastSync,maxSync);
        }
        updateEmployeeDaySummary(lastSync, maxSync);

        // 4?? Update sync log
        psUpsertSyncLog = BTrek.getMasterDB().getPreStat(
            "MERGE CENTRALIZE_SYNC_LOG AS T " +
            "USING (SELECT ? AS SOURCE_IP) AS S " +
            "ON T.SOURCE_IP=S.SOURCE_IP " +
            "WHEN MATCHED THEN " +
            " UPDATE SET LAST_SUCCESS_SYNC=?, LAST_ATTEMPT_SYNC=GETDATE(), STATUS='SUCCESS' " +
            "WHEN NOT MATCHED THEN " +
            " INSERT (SOURCE_IP,LAST_SUCCESS_SYNC,LAST_ATTEMPT_SYNC,STATUS) " +
            " VALUES (?, ?, GETDATE(),'SUCCESS');"
        );

        psUpsertSyncLog.setString(1, sourceIP);
        psUpsertSyncLog.setTimestamp(2, maxSync);
        psUpsertSyncLog.setString(3, sourceIP);
        psUpsertSyncLog.setTimestamp(4, maxSync);

        BTrek.getMasterDB().preQueryToUpdateDB(psUpsertSyncLog);
            AppLogger.log(
                CentralizeHangerSyncService.class.getSimpleName() +
                " | Centralize sync SUCCESS" +
                " | SOURCE_IP=" + sourceIP +
                " | LastSync=" + maxSync
            );

    } catch (Exception ex) {

                AppLogger.log(
                    CentralizeHangerSyncService.class.getSimpleName() +
                    " | Centralize sync FAILED" +
                    " | SOURCE_IP=" + sourceIP +
                    " | ERROR=" + ex.getMessage()
                );

                ex.printStackTrace();
            }
    long end = System.currentTimeMillis();
        AppLogger.log(
    CentralizeHangerSyncService.class.getSimpleName() +
    " | SOURCE_IP=" + sourceIP +
    " | Sync duration(ms)=" + (end - start)
);
    }

    // No separate push method needed
    public static void pushToMaster(String localIP, String masterIP) {
        syncLocalToCentral(localIP);
    }
    
private static void updateEmployeeDaySummary(
        Timestamp from,
        Timestamp to) throws Exception {

    long start = System.currentTimeMillis();

    try {
        AppLogger.log("Starting updateEmployeeDaySummary...");
        AppLogger.log("From: " + from + " To: " + to);
    PreparedStatement ps = BTrek.getMasterDB().getPreStat(            
 
   "BEGIN TRAN;\n" +
    "\n" +
    "-- 1?? Create temp table\n" +
    "IF OBJECT_ID('tempdb..#SOURCE_DATA') IS NOT NULL\n" +
    "    DROP TABLE #SOURCE_DATA;\n" +
    "\n" +
    "SELECT\n" +
    "    WORK_DATE,\n" +
    "    PRODUCTIONLINE,\n" +
    "    SHIFT,\n" +
    "    EMPID,\n" +
    "    PRODID,\n" +
    "    OPCODE,\n" +
    "    STNID,\n" +
    "    SUM(PPH) AS PCS_COUNT,\n" +
    "    MIN(HANGERLOGIN) AS FIRST_SCAN,\n" +
    "    MAX(HANGERLOGIN) AS LAST_SCAN,\n" +
    "    COUNT(*) AS TXN_COUNT,\n" +
    "    SUM(ACTIVE_SECONDS) AS TOTAL_SECONDS\n" +
    "INTO #SOURCE_DATA\n" +
    "FROM\n" +
    "(\n" +
    "    SELECT\n" +
    "        CAST(HANGERLOGIN AS date) AS WORK_DATE,\n" +
    "        PRODUCTIONLINE,\n" +
    "        SHIFT,\n" +
    "        EMPID,\n" +
    "        MONO + DESIGNCOLOR + DESIGNSIZE AS PRODID,\n" +
    "        OPCODE,\n" +
    "        STATIONID AS STNID,\n" +
    "        PPH,\n" +
    "        HANGERLOGIN,\n" +
    "        CASE\n" +
    "            WHEN DATEDIFF(SECOND,\n" +
    "                    HANGERLOGIN,\n" +
    "                    LEAD(HANGERLOGIN) OVER (\n" +
    "                        PARTITION BY\n" +
    "                            CAST(HANGERLOGIN AS date),\n" +
    "                            PRODUCTIONLINE,\n" +
    "                            SHIFT,\n" +
    "                            EMPID,\n" +
    "                            MONO,\n" +
    "                            DESIGNCOLOR,\n" +
    "                            DESIGNSIZE,\n" +
    "                            OPCODE,\n" +
    "                            STATIONID\n" +
    "                        ORDER BY HANGERLOGIN\n" +
    "                    )\n" +
    "                ) < 3600\n" +
    "            THEN DATEDIFF(SECOND,\n" +
    "                    HANGERLOGIN,\n" +
    "                    LEAD(HANGERLOGIN) OVER (\n" +
    "                        PARTITION BY\n" +
    "                            CAST(HANGERLOGIN AS date),\n" +
    "                            PRODUCTIONLINE,\n" +
    "                            SHIFT,\n" +
    "                            EMPID,\n" +
    "                            MONO,\n" +
    "                            DESIGNCOLOR,\n" +
    "                            DESIGNSIZE,\n" +
    "                            OPCODE,\n" +
    "                            STATIONID\n" +
    "                        ORDER BY HANGERLOGIN\n" +
    "                    )\n" +
    "                )\n" +
    "            ELSE 0\n" +
    "        END AS ACTIVE_SECONDS\n" +
    "    FROM CENTRALIZE_HANGER\n" +
    "    WHERE HANGERLOGIN > ?\n" +
    "    AND HANGERLOGIN <= ?\n" +
    ") X\n" +
    "GROUP BY\n" +
    "    WORK_DATE,\n" +
    "    PRODUCTIONLINE,\n" +
    "    SHIFT,\n" +
    "    EMPID,\n" +
    "    PRODID,\n" +
    "    OPCODE,\n" +
    "    STNID;\n" +
    "\n" +
    "\n" +
    "-- 2?? UPDATE existing rows\n" +
    "UPDATE T\n" +
    "SET\n" +
    "    T.FIRST_SCAN =\n" +
    "        CASE WHEN S.FIRST_SCAN < T.FIRST_SCAN\n" +
    "             THEN S.FIRST_SCAN ELSE T.FIRST_SCAN END,\n" +
    "\n" +
    "    T.LAST_SCAN =\n" +
    "        CASE WHEN S.LAST_SCAN > T.LAST_SCAN\n" +
    "             THEN S.LAST_SCAN ELSE T.LAST_SCAN END,\n" +
    "\n" +
    "    T.TXN_COUNT = T.TXN_COUNT + S.TXN_COUNT,\n" +
    "    T.PCS_COUNT = T.PCS_COUNT + S.PCS_COUNT,\n" +
    "    T.TOTAL_SECONDS = T.TOTAL_SECONDS + S.TOTAL_SECONDS\n" +
    "\n" +
    "FROM CENTRALIZE_EMP_DAY_SUMMARY T WITH (UPDLOCK, HOLDLOCK)\n" +
    "JOIN #SOURCE_DATA S\n" +
    "ON\n" +
    "    T.WORK_DATE = S.WORK_DATE\n" +
    "AND T.PRODUCTIONLINE = S.PRODUCTIONLINE\n" +
    "AND T.SHIFT = S.SHIFT\n" +
    "AND T.EMPID = S.EMPID\n" +
    "AND T.PRODID = S.PRODID\n" +
    "AND T.OPCODE = S.OPCODE\n" +
    "AND T.STNID = S.STNID;\n" +
    "\n" +
    "\n" +
    "-- 3?? INSERT new rows\n" +
    "INSERT INTO CENTRALIZE_EMP_DAY_SUMMARY\n" +
    "(\n" +
    "WORK_DATE,\n" +
    "PRODUCTIONLINE,\n" +
    "SHIFT,\n" +
    "EMPID,\n" +
    "PRODID,\n" +
    "OPCODE,\n" +
    "STNID,\n" +
    "TOTAL_SECONDS,\n" +
    "FIRST_SCAN,\n" +
    "LAST_SCAN,\n" +
    "PCS_COUNT,\n" +
    "TXN_COUNT\n" +
    ")\n" +
    "SELECT\n" +
    "S.WORK_DATE,\n" +
    "S.PRODUCTIONLINE,\n" +
    "S.SHIFT,\n" +
    "S.EMPID,\n" +
    "S.PRODID,\n" +
    "S.OPCODE,\n" +
    "S.STNID,\n" +
    "S.TOTAL_SECONDS,\n" +
    "S.FIRST_SCAN,\n" +
    "S.LAST_SCAN,\n" +
    "S.PCS_COUNT,\n" +
    "S.TXN_COUNT\n" +
    "FROM #SOURCE_DATA S\n" +
    "WHERE NOT EXISTS\n" +
    "(\n" +
    "    SELECT 1\n" +
    "    FROM CENTRALIZE_EMP_DAY_SUMMARY T WITH (UPDLOCK, HOLDLOCK)\n" +
    "    WHERE\n" +
    "        T.WORK_DATE = S.WORK_DATE\n" +
    "    AND T.PRODUCTIONLINE = S.PRODUCTIONLINE\n" +
    "    AND T.SHIFT = S.SHIFT\n" +
    "    AND T.EMPID = S.EMPID\n" +
    "    AND T.PRODID = S.PRODID\n" +
    "    AND T.OPCODE = S.OPCODE\n" +
    "    AND T.STNID = S.STNID\n" +
    ");\n" +
    "\n" +
    "COMMIT;"
     
     
     );

    ps.setTimestamp(1, from);
    ps.setTimestamp(2, to);
    BTrek.getMasterDB().preQueryToUpdateDB(ps);
   long end = System.currentTimeMillis();
        AppLogger.log(ps.toString());
        AppLogger.log("updateEmployeeDaySummary SUCCESS (" + (end - start) + " ms)");

    } catch (SQLException e) {

        long end = System.currentTimeMillis();

        AppLogger.log("ERROR in updateEmployeeDaySummary!");
        AppLogger.log("From: " + from + " To: " + to);
        AppLogger.log("SQL State: " + e.getSQLState());
        AppLogger.log("Error Code: " + e.getErrorCode());
        AppLogger.log("Message: " + e.getMessage());
        AppLogger.log("Failed after " + (end - start) + " ms");

        throw e; // rethrow so caller knows

    } catch (Exception e) {

        AppLogger.log("Unexpected error in updateEmployeeDaySummary!");
        AppLogger.log("Message: " + e.getMessage());

        throw e;
    }
}
}
