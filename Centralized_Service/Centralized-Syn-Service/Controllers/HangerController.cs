using Microsoft.Extensions.Hosting;
using Microsoft.Extensions.Configuration;
using Microsoft.Data.SqlClient;
using System.Data;

public class SyncWorker : BackgroundService
{
    private readonly IConfiguration _config;

    public SyncWorker(IConfiguration config)
    {
        _config = config;
    }

    protected override async Task ExecuteAsync(CancellationToken stoppingToken)
    {
        File.AppendAllText("C:\\service_boot.txt", "STARTED\n");
        string localConn = _config.GetConnectionString("LocalDB");
        string globalConn = _config.GetConnectionString("GlobalDB");
        string pcGlobalConn = _config.GetConnectionString("PCGlobalDB");
        string masterIP = null;     

        while (!stoppingToken.IsCancellationRequested)
        {
            try
            {
                Log("Tick alive");
                await Task.Delay(5000, stoppingToken);
                try
                {
                    using (SqlConnection conn = new SqlConnection(pcGlobalConn))
                    {
                        await conn.OpenAsync();

                        var cmd = new SqlCommand(
                            "SELECT TOP 1 IP_ADDRESS FROM CENTRALIZEIP WHERE STATUS='MASTER'",
                            conn);

                        var result = await cmd.ExecuteScalarAsync();

                        masterIP = result?.ToString();
                    }
                }
                catch (Exception ex)
                {
                    Log("MASTER IP FETCH FAILED: " + ex.Message);
                    continue;
                }

                globalConn = BuildMasterConnection(masterIP);
                await SyncData(localConn, globalConn,masterIP);
            }
            catch (Exception ex)
            {
                Console.WriteLine("Sync error: " + ex.Message);
                Log("Sync Error" + ex.Message);

                using (SqlConnection connGlobal = new SqlConnection(globalConn))
                {
                    try
                    {
                        await connGlobal.OpenAsync();
                        var cmd = new SqlCommand(@"MERGE CENTRALIZE_SYNC_LOG AS T USING 
                            (SELECT @MASTER AS SOURCE_IP) AS S ON T.SOURCE_IP = S.SOURCE_IP
                             WHEN MATCHED THEN 
                                UPDATE SET 
                                    STATUS = 'FAILED',
                                    ERROR_MSG = @ERR,
                                    LAST_ATTEMPT_SYNC = GETDATE(),
                                    UPDATED_AT = GETDATE()
                            WHEN NOT MATCHED THEN 
                                INSERT (SOURCE_IP, STATUS, ERROR_MSG, LAST_ATTEMPT_SYNC, UPDATED_AT)
                                VALUES (@MASTER, 'FAILED', @ERR, GETDATE(), GETDATE());", connGlobal);
                        cmd.Parameters.AddWithValue("@MASTER", masterIP);
                        cmd.Parameters.AddWithValue("@ERR", ex.Message);

                        await cmd.ExecuteNonQueryAsync();
                    }
                    catch { }
                }

            }

            await Task.Delay(10000, stoppingToken); // every 3 seconds
        }
    }

    private string BuildMasterConnection(string ip)
    {
        return $"Server={ip};Database=ONLINE_GLOBALDB;User Id=sa;Password=1234;TrustServerCertificate=True;";
    }

    private async Task SyncData(string localConn, string globalConn, string MasterIP)
    {
        DataTable table = new DataTable();
        table.Columns.Add("HANGERNO", typeof(int));
        table.Columns.Add("EMPID", typeof(string));
        table.Columns.Add("CUTTINGLOT", typeof(string));
        table.Columns.Add("DESIGNCODE", typeof(string));
        table.Columns.Add("DESIGNCOLOR", typeof(string));
        table.Columns.Add("DESIGNSIZE", typeof(string));
        table.Columns.Add("MONO", typeof(string));
        table.Columns.Add("OPCODE", typeof(string));
        table.Columns.Add("CURWKDATE", typeof(DateTime));
        table.Columns.Add("HANGERLOGIN", typeof(DateTime));
        table.Columns.Add("PPH", typeof(int));
        table.Columns.Add("STATIONID", typeof(int));
        table.Columns.Add("PRODUCTIONLINE", typeof(int));
        table.Columns.Add("SHIFT", typeof(int));
        table.Columns.Add("REWORKHANGER", typeof(string));
        table.Columns.Add("STATUS", typeof(string));

        // 🔥 1. READ LOCAL DB
        using (SqlConnection connLocal = new SqlConnection(localConn))
        {
            await connLocal.OpenAsync();

            string sql = @"
                SELECT TOP 1000
                    HANGERNO,
                    EMPID,
                    CUTTINGLOT,
                    DESIGNCODE,
                    DESIGNCOLOR,
                    DESIGNSIZE,
                    MONO,
                    OPCODE,
                    CURWKDATE,
                    HANGERLOGIN,
                    PPH,
                    STATIONID,
                    PRODUCTIONLINE,
                    SHIFT,
                    REWORKHANGER,STATUS
                FROM HANGERRECORD
                WHERE HANGERLOGIN > ISNULL(
                    (SELECT LAST_SUCCESS_SYNC FROM [ONLINE_GLOBALDB].[dbo].[CENTRALIZE_SYNC_LOG] WHERE SOURCE_IP='LOCAL'),
                    '2000-01-01'
                )
                ORDER BY HANGERLOGIN
            ";

            using (SqlCommand cmd = new SqlCommand(sql, connLocal))
            using (SqlDataReader reader = await cmd.ExecuteReaderAsync())
            {
                while (await reader.ReadAsync())
                {
                    DataRow row = table.NewRow();

                    row["HANGERNO"] = reader["HANGERNO"];
                    row["EMPID"] = reader["EMPID"];
                    row["DESIGNCODE"] = reader["DESIGNCODE"]?.ToString();
                    row["DESIGNCOLOR"] = reader["DESIGNCOLOR"]?.ToString();
                    row["DESIGNSIZE"] = reader["DESIGNSIZE"]?.ToString();
                    row["MONO"] = reader["MONO"]?.ToString();
                    row["OPCODE"] = reader["OPCODE"]?.ToString();
                    row["CURWKDATE"] = Convert.ToDateTime(reader["CURWKDATE"]);
                    row["HANGERLOGIN"] = Convert.ToDateTime(reader["HANGERLOGIN"]);
                    row["PPH"] = reader["PPH"];
                    row["STATIONID"] = reader["STATIONID"];
                    row["PRODUCTIONLINE"] = reader["PRODUCTIONLINE"];
                    row["SHIFT"] = reader["SHIFT"];
                    row["REWORKHANGER"] = reader["REWORKHANGER"]?.ToString();
                    row["STATUS"] = reader["STATUS"]?.ToString();

                    table.Rows.Add(row);
                }
            }
        }

        if (table.Rows.Count == 0)
            return;
        Console.WriteLine($"Rows fetched: {table.Rows.Count}");

        // 🔥 2. WRITE TO GLOBAL
        using (SqlConnection connGlobal = new SqlConnection(BuildMasterConnection(MasterIP)))
        {
            await connGlobal.OpenAsync();

            // Bulk insert → STAGING
            /*using (SqlBulkCopy bulk = new SqlBulkCopy(connGlobal))
            {
                bulk.DestinationTableName = "CENTRALIZE_HANGER_STAGE";
                await bulk.WriteToServerAsync(table);
            }*/
            using (SqlBulkCopy bulk = new SqlBulkCopy(connGlobal))
            {
                bulk.DestinationTableName = "CENTRALIZE_HANGER_STAGE";

                bulk.ColumnMappings.Add("HANGERNO", "HANGERNO");
                bulk.ColumnMappings.Add("EMPID", "EMPID");
                bulk.ColumnMappings.Add("DESIGNCODE", "DESIGNCODE");
                bulk.ColumnMappings.Add("DESIGNCOLOR", "DESIGNCOLOR");
                bulk.ColumnMappings.Add("DESIGNSIZE", "DESIGNSIZE");
                bulk.ColumnMappings.Add("MONO", "MONO");
                bulk.ColumnMappings.Add("OPCODE", "OPCODE");
                bulk.ColumnMappings.Add("CURWKDATE", "CURWKDATE");
                bulk.ColumnMappings.Add("HANGERLOGIN", "HANGERLOGIN");
                bulk.ColumnMappings.Add("PPH", "PPH");
                bulk.ColumnMappings.Add("STATIONID", "STATIONID");
                bulk.ColumnMappings.Add("PRODUCTIONLINE", "PRODUCTIONLINE");
                bulk.ColumnMappings.Add("SHIFT", "SHIFT");
                bulk.ColumnMappings.Add("REWORKHANGER", "REWORKHANGER");
                bulk.ColumnMappings.Add("STATUS", "STATUS");

                await bulk.WriteToServerAsync(table);
            }

            // Merge
            using (SqlCommand cmd = new SqlCommand("SP_MERGE_HANGER", connGlobal))
            {
                cmd.CommandType = CommandType.StoredProcedure;
                await cmd.ExecuteNonQueryAsync();
            }

            // 🔥 3. Update sync log
            using (SqlCommand cmd = new SqlCommand(@"
            MERGE CENTRALIZE_SYNC_LOG AS T
            USING (SELECT @MASTER AS SOURCE_IP) AS S
            ON T.SOURCE_IP = S.SOURCE_IP

            WHEN MATCHED THEN
                UPDATE SET 
                    LAST_SUCCESS_SYNC = GETDATE(),
                    LAST_ATTEMPT_SYNC = GETDATE(),
                    STATUS = 'SUCCESS',
                    ERROR_MSG = NULL,
                    UPDATED_AT = GETDATE()

            WHEN NOT MATCHED THEN
                INSERT (
                    SOURCE_IP,
                    LAST_SUCCESS_SYNC,
                    LAST_ATTEMPT_SYNC,
                    STATUS,
                    ERROR_MSG,
                    UPDATED_AT
                )
                VALUES (
                    @MASTER,
                    GETDATE(),
                    GETDATE(),
                    'SUCCESS',
                    NULL,
                    GETDATE()
                );
            ", connGlobal))
               {
                cmd.Parameters.AddWithValue("@MASTER", MasterIP);
                await cmd.ExecuteNonQueryAsync();
             }
        }
    }

    void Log(string msg)
    {
        try
        {
            string path = Path.Combine(
                Environment.GetFolderPath(Environment.SpecialFolder.CommonApplicationData),
                "SmartMRT"
            );

            Directory.CreateDirectory(path);

            string file = Path.Combine(path, "sync-log.txt");

            File.AppendAllText(file, $"{DateTime.Now} - {msg}\n");
        }
        catch (Exception ex)
        {
            // last resort fallback
            File.AppendAllText("C:\\sync_fatal.txt",
                $"{DateTime.Now} LOG FAIL: {ex.Message}\n");
        }
    }
}