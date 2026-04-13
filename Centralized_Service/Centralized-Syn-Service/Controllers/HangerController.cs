using Microsoft.AspNetCore.Http;
using Microsoft.AspNetCore.Mvc;

namespace Centralized_Syn_Service.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class HangerController : ControllerBase
    {
        [HttpPost("sync")]
        public IActionResult Sync([FromBody] List<object> data)
        {
            return Ok("Received " + data.Count + " records");
        }
    }
}
