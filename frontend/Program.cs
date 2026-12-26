using Microsoft.AspNetCore.Antiforgery;
using Microsoft.AspNetCore.HttpOverrides;
using Microsoft.AspNetCore.Authentication.Cookies;
using MudBlazor.Services;
using minimoodle.Components;
using minimoodle.Services;

var builder = WebApplication.CreateBuilder(args);

// Add MudBlazor services
builder.Services.AddMudServices();

// Add services to the container.
builder.Services.AddRazorComponents();
builder.Services.AddCascadingAuthenticationState();
builder.Services.AddHttpContextAccessor();

builder.Services.AddAuthentication(CookieAuthenticationDefaults.AuthenticationScheme)
    .AddCookie(options =>
    {
        var isDev = builder.Environment.IsDevelopment();
        options.Cookie.Name = isDev ? "mini-moodle-dev" : "__Host-mini-moodle";
        options.Cookie.HttpOnly = true;
        options.Cookie.SecurePolicy = isDev ? CookieSecurePolicy.SameAsRequest : CookieSecurePolicy.Always;
        options.Cookie.SameSite = SameSiteMode.Lax;
        options.Cookie.Path = "/";
        options.ExpireTimeSpan = TimeSpan.FromMinutes(30);
        options.SlidingExpiration = false;
        options.LoginPath = "/login";
        options.AccessDeniedPath = "/access-denied";
    });
builder.Services.AddAuthorization();

builder.Services.AddTransient<JwtAuthorizationHandler>();

void ConfigureBackendApi(HttpClient client)
{
    var backendApiUrl = builder.Configuration["BACKEND_API_URL"];
    if (string.IsNullOrEmpty(backendApiUrl))
    {
        throw new ArgumentException("BACKEND_API_URL is not configured.");
    }
    client.BaseAddress = new Uri(backendApiUrl);
}

builder.Services.AddHttpClient<IAuthService, AuthService>(ConfigureBackendApi)
    .AddHttpMessageHandler<JwtAuthorizationHandler>();
builder.Services.AddHttpClient<IUserManager, UserManager>(ConfigureBackendApi)
    .AddHttpMessageHandler<JwtAuthorizationHandler>();
builder.Services.AddHttpClient<IAdminManager, AdminManager>(ConfigureBackendApi)
    .AddHttpMessageHandler<JwtAuthorizationHandler>();

builder.Services.Configure<ForwardedHeadersOptions>(options =>
{
    options.ForwardedHeaders = ForwardedHeaders.XForwardedFor | ForwardedHeaders.XForwardedProto;

    // ONLY for deployment inside a trusted network
    options.KnownIPNetworks.Clear();
    options.KnownProxies.Clear();
});

var app = builder.Build();

app.UseForwardedHeaders();

// Configure the HTTP request pipeline.
if (app.Environment.IsDevelopment() == false)
{
    app.UseExceptionHandler("/Error", createScopeForErrors: true);
    // The default HSTS value is 30 days. You may want to change this for production scenarios, see https://aka.ms/aspnetcore-hsts.
    app.UseHsts();
}
app.UseStatusCodePagesWithReExecute("/not-found", createScopeForStatusCodePages: true);

// commented out, because AWS ALB is responsible for HTTPS
//app.UseHttpsRedirection();

app.UseAuthentication();
app.UseAuthorization();

app.UseAntiforgery();

app.MapStaticAssets();
app.MapPost("/logout", async (HttpContext httpContext, IAntiforgery antiforgery, IAuthService authService) =>
{
    try
    {
        await antiforgery.ValidateRequestAsync(httpContext);
    }
    catch (AntiforgeryValidationException)
    {
        return Results.BadRequest("Invalid antiforgery token.");
    }

    await authService.Logout(httpContext.RequestAborted);
    return Results.Redirect("/login");
});
app.MapRazorComponents<App>();

app.Run();
