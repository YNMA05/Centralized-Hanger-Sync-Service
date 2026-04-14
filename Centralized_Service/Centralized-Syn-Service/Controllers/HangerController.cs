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
        string localConn = _config.GetConnectionString("LocalDB");
        string globalConn = _config.GetConnectionString("GlobalDB");

        while (!stoppingToken.IsCancellationRequested)
        {
            try
            {
                Console.WriteLine("Worker started...");
                await SyncData(localConn, globalConn);
            }
            catch (Exception ex)
            {
                Console.WriteLine("Sync error: " + ex.Message);
            }

            await Task.Delay(3000, stoppingToken); // every 3 seconds
        }
    }

    private async Task SyncData(string localConn, string globalConn)
    {
        DataTable table = new DataTable();
        table.Columns.Add("HANGERNO", typeof(int));
        table.Columns.Add("EMPID", typeof(string));
        table.Columns.Add("MONO", typeof(string));
        table.Columns.Add("DESIGNCOLOR", typeof(string));
        table.Columns.Add("DESIGNSIZE", typeof(string));
        table.Columns.Add("OPCODE", typeof(string));
        table.Columns.Add("HANGERLOGIN", typeof(DateTime));
        table.Columns.Add("PPH", typeof(int));
        table.Columns.Add("STATIONID", typeof(int));
        table.Columns.Add("PRODUCTIONLINE", typeof(int));
        table.Columns.Add("SHIFT", typeof(int));

        // 🔥 1. READ LOCAL DB
        using (SqlConnection connLocal = new SqlConnection(localConn))
        {
            await connLocal.OpenAsync();

            string sql = @"
                SELECT TOP 1000
                    HANGERNO,
                    EMPID,
                    MONO,
                    DESIGNCOLOR,
                    DESIGNSIZE,
                    OPCODE,
                    HANGERLOGIN,
                    PPH,
                    STATIONID,
                    PRODUCTIONLINE,
                    SHIFT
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
                    row["MONO"] = reader["MONO"]?.ToString();
                    row["DESIGNCOLOR"] = reader["DESIGNCOLOR"]?.ToString();
                    row["DESIGNSIZE"] = reader["DESIGNSIZE"]?.ToString();
                    row["OPCODE"] = reader["OPCODE"]?.ToString();
                    row["HANGERLOGIN"] = Convert.ToDateTime(reader["HANGERLOGIN"]);
                    row["PPH"] = reader["PPH"];
                    row["STATIONID"] = reader["STATIONID"];
                    row["PRODUCTIONLINE"] = reader["PRODUCTIONLINE"];
                    row["SHIFT"] = reader["SHIFT"];

                    table.Rows.Add(row);
                }
            }
        }

        if (table.Rows.Count == 0)
            return;

        // 🔥 2. WRITE TO GLOBAL
        using (SqlConnection connGlobal = new SqlConnection(globalConn))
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
                bulk.ColumnMappings.Add("MONO", "MONO");
                bulk.ColumnMappings.Add("DESIGNCOLOR", "DESIGNCOLOR");
                bulk.ColumnMappings.Add("DESIGNSIZE", "DESIGNSIZE");
                bulk.ColumnMappings.Add("OPCODE", "OPCODE");
                bulk.ColumnMappings.Add("HANGERLOGIN", "HANGERLOGIN");
                bulk.ColumnMappings.Add("PPH", "PPH");
                bulk.ColumnMappings.Add("STATIONID", "STATIONID");
                bulk.ColumnMappings.Add("PRODUCTIONLINE", "PRODUCTIONLINE");
                bulk.ColumnMappings.Add("SHIFT", "SHIFT");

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
            USING (SELECT 'LOCAL' AS SOURCE_IP) AS S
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
                    'LOCAL',
                    GETDATE(),
                    GETDATE(),
                    'SUCCESS',
                    NULL,
                    GETDATE()
                );
            ", connGlobal))
                        {
                            await cmd.ExecuteNonQueryAsync();
                        }
        }
    }
}