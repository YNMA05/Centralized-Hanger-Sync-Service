/*var builder = WebApplication.CreateBuilder(args);

builder.Host.UseWindowsService();

// Add services to the container.
builder.Services.AddHostedService<SyncWorker>();
builder.Services.AddControllers();
// Learn more about configuring Swagger/OpenAPI at https://aka.ms/aspnetcore/swashbuckle
builder.Services.AddEndpointsApiExplorer();
builder.Services.AddSwaggerGen();


var app = builder.Build();

// Configure the HTTP request pipeline.
if (app.Environment.IsDevelopment())
{
    app.UseSwagger();
    app.UseSwaggerUI();
}

app.UseHttpsRedirection();

app.UseAuthorization();

app.MapControllers();

app.Run();*/
using Microsoft.Extensions.Hosting;

var builder = Host.CreateApplicationBuilder(args);

// 🔥 Windows Service mode
builder.Services.AddWindowsService();

// Your worker
builder.Services.AddHostedService<SyncWorker>();

var host = builder.Build();
host.Run();
