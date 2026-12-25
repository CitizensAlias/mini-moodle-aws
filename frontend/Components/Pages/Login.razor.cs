using System.ComponentModel.DataAnnotations;
using Microsoft.AspNetCore.Components;
using Microsoft.AspNetCore.Components.Authorization;
using minimoodle.Enums;

namespace minimoodle.Components.Pages
{
    public partial class Login
    {
        [SupplyParameterFromForm(FormName = "login-form")]
        private LoginInputModel? Input { get; set; }

        [SupplyParameterFromQuery]
        private string? ReturnUrl { get; set; }

        [CascadingParameter]
        private Task<AuthenticationState>? AuthStateTask { get; set; }

        private string? _errorMessage;

        protected override async Task OnInitializedAsync()
        {
            Input ??= new();
            if (AuthStateTask is not null && string.Equals(HttpMethod.Post.Method, GetRequestMethod(), StringComparison.OrdinalIgnoreCase) == false)
            {
                var state = await AuthStateTask;
                if (state.User.Identity?.IsAuthenticated == true)
                {
                    NavigationManager.NavigateTo(GetSafeReturnUrl());
                }
            }
        }

        [CascadingParameter]
        private HttpContext? HttpContext { get; set; }

        private string? GetRequestMethod() => HttpContext?.Request.Method;

        private async Task HandleLogin()
        {
            _errorMessage = null;
            if (Input is null)
            {
                return;
            }

            var result = await AuthService.Login(Input.Username.Trim(), Input.Password);
            if (result.IsSuccess)
            {
                NavigationManager.NavigateTo(GetSafeReturnUrl(), forceLoad: true);
                return;
            }

            _errorMessage = result.ResultError switch
            {
                ResultError.BadRequest => "Please enter a valid username and password.",
                ResultError.Unauthorized or ResultError.Forbidden => "Invalid username or password.",
                ResultError.ServerError => "Could not reach the server. Please try again later.",
                _ => result.ErrorMessage ?? "Sign in failed."
            };
        }

        private string GetSafeReturnUrl()
        {
            if (string.IsNullOrWhiteSpace(ReturnUrl) == false
                && ReturnUrl.StartsWith('/')
                && ReturnUrl.StartsWith("//") == false
                && ReturnUrl.StartsWith("/\\") == false)
            {
                return ReturnUrl;
            }

            return "/";
        }

        public sealed class LoginInputModel
        {
            [Required(ErrorMessage = "Username is required.")]
            public string Username { get; set; } = string.Empty;

            [Required(ErrorMessage = "Password is required.")]
            public string Password { get; set; } = string.Empty;
        }
    }
}
