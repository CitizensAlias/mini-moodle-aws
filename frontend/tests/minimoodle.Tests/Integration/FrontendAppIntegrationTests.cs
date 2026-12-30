namespace minimoodle.Tests.Integration;

using System.Net;
using System.Text;
using Microsoft.AspNetCore.Mvc.Testing;
using Microsoft.Extensions.Logging.Abstractions;
using minimoodle.Enums;
using minimoodle.Services;
using Xunit;

[Trait("Category", "Integration")]
public class FrontendAppIntegrationTests : IClassFixture<FrontendWebApplicationFactory>
{
    private readonly FrontendWebApplicationFactory _factory;

    public FrontendAppIntegrationTests(FrontendWebApplicationFactory factory)
    {
        _factory = factory;
    }

    [Fact]
    public async Task GetLoginPage_ReturnsOkAndRendersSignInForm()
    {
        using var client = _factory.CreateClient();

        using var response = await client.GetAsync("/login");
        var html = await response.Content.ReadAsStringAsync();

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        Assert.Contains("Input.Username", html);
        Assert.Contains("Input.Password", html);
    }

    [Theory]
    [InlineData("/materials")]
    [InlineData("/admin/users")]
    public async Task GetProtectedPages_WhenUnauthenticated_RedirectsToLogin(string path)
    {
        using var client = _factory.CreateClient(new WebApplicationFactoryClientOptions
        {
            AllowAutoRedirect = false
        });

        using var response = await client.GetAsync(path);

        Assert.Equal(HttpStatusCode.Redirect, response.StatusCode);
        Assert.NotNull(response.Headers.Location);
        Assert.Contains("/login", response.Headers.Location!.ToString(), StringComparison.OrdinalIgnoreCase);
    }

    [Fact]
    public async Task PostLogout_WithoutAntiforgeryToken_ReturnsBadRequest()
    {
        using var client = _factory.CreateClient(new WebApplicationFactoryClientOptions
        {
            AllowAutoRedirect = false
        });

        using var response = await client.PostAsync("/logout", content: null);

        Assert.Equal(HttpStatusCode.BadRequest, response.StatusCode);
    }
}
