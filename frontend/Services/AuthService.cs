namespace minimoodle.Services;

using System.Net.Http.Headers;
using System.Security.Claims;
using Microsoft.AspNetCore.Authentication;
using Microsoft.AspNetCore.Authentication.Cookies;
using minimoodle.Dtos;
using minimoodle.Enums;

public class AuthService : IAuthService
{
    private readonly HttpClient _httpClient;
    private readonly IHttpContextAccessor _httpContextAccessor;
    private readonly ILogger<AuthService> _logger;

    public AuthService(
        HttpClient httpClient,
        IHttpContextAccessor httpContextAccessor,
        ILogger<AuthService> logger)
    {
        _httpClient = httpClient;
        _httpContextAccessor = httpContextAccessor;
        _logger = logger;
    }

    public Task<Result> Login(string username, string password, CancellationToken cancellationToken = default) =>
        ServiceExecutor.ExecuteAsync(async () =>
        {
            var httpContext = GetHttpContext();
            var loginRequest = new { Username = username, Password = password };
            using var loginResponse = await _httpClient.PostAsJsonAsync("/api/auth/login", loginRequest, cancellationToken);

            if (loginResponse.IsSuccessStatusCode == false)
            {
                return await ApiErrorMatcher.MatchError(loginResponse, cancellationToken);
            }

            var login = await loginResponse.Content.ReadFromJsonAsync<LoginResponse>(cancellationToken: cancellationToken);
            if (string.IsNullOrWhiteSpace(login.Token))
            {
                return Result.Failure(ResultError.ServerError, "The login response did not contain a token.");
            }

            using var currentUserRequest = new HttpRequestMessage(HttpMethod.Get, "/api/auth/me");
            currentUserRequest.Headers.Authorization = new AuthenticationHeaderValue("Bearer", login.Token);

            using var currentUserResponse = await _httpClient.SendAsync(currentUserRequest, cancellationToken);
            if (currentUserResponse.IsSuccessStatusCode == false)
            {
                return await ApiErrorMatcher.MatchError(currentUserResponse, cancellationToken);
            }

            var user = await currentUserResponse.Content.ReadFromJsonAsync<UserDto>(cancellationToken: cancellationToken);
            if (string.IsNullOrWhiteSpace(user.UserId))
            {
                return Result.Failure(ResultError.ServerError, "The current-user response was empty.");
            }

            var claims = new[]
            {
                new Claim(ClaimTypes.NameIdentifier, user.UserId),
                new Claim(ClaimTypes.Name, user.Username),
                new Claim(ClaimTypes.Role, user.IsAdmin ? "ADMIN" : "USER")
            };
            var principal = new ClaimsPrincipal(new ClaimsIdentity(
                claims,
                CookieAuthenticationDefaults.AuthenticationScheme));

            var properties = new AuthenticationProperties
            {
                IsPersistent = false,
                ExpiresUtc = DateTimeOffset.UtcNow.AddMinutes(15)
            };
            properties.StoreTokens(
            [
                new AuthenticationToken { Name = "access_token", Value = login.Token }
            ]);

            await httpContext.SignInAsync(
                CookieAuthenticationDefaults.AuthenticationScheme,
                principal,
                properties);

            return Result.Success();
        }, _logger, cancellationToken);

    public async Task<Result> Logout(CancellationToken cancellationToken = default)
    {
        var httpContext = GetHttpContext();
        await httpContext.SignOutAsync(CookieAuthenticationDefaults.AuthenticationScheme);
        return Result.Success();
    }

    public Task<Result<UserDto>> GetCurrentUser(CancellationToken cancellationToken = default) =>
        ServiceExecutor.ExecuteAsync(async () =>
        {
            using var response = await _httpClient.GetAsync("/api/auth/me", cancellationToken);

            if (response.IsSuccessStatusCode == false)
            {
                return await ApiErrorMatcher.MatchError<UserDto>(response, cancellationToken);
            }

            var user = await response.Content.ReadFromJsonAsync<UserDto>(cancellationToken: cancellationToken);
            if (string.IsNullOrWhiteSpace(user.UserId))
            {
                return Result<UserDto>.Failure(ResultError.ServerError, "The current-user response was empty.");
            }

            return Result<UserDto>.Success(user);
        }, _logger, cancellationToken);

    private HttpContext GetHttpContext()
    {
        return _httpContextAccessor.HttpContext ?? throw new InvalidOperationException("Authentication requires an active HTTP request.");
    }

    private record struct LoginResponse(string Token);
}
