namespace minimoodle.Services;

using System.Net.Http.Headers;
using Microsoft.AspNetCore.Authentication;

public sealed class JwtAuthorizationHandler : DelegatingHandler
{
    private readonly IHttpContextAccessor _httpContextAccessor;

    public JwtAuthorizationHandler(IHttpContextAccessor httpContextAccessor)
    {
        _httpContextAccessor = httpContextAccessor;
    }

    protected override async Task<HttpResponseMessage> SendAsync(HttpRequestMessage request, CancellationToken cancellationToken)
    {
        if (request.Headers.Authorization is null && _httpContextAccessor.HttpContext is { } httpContext)
        {
            var token = await httpContext.GetTokenAsync("access_token");
            if (string.IsNullOrWhiteSpace(token) == false)
            {
                request.Headers.Authorization = new AuthenticationHeaderValue("Bearer", token);
            }
        }

        return await base.SendAsync(request, cancellationToken);
    }
}
