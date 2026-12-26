using System.ComponentModel.DataAnnotations;
using Microsoft.AspNetCore.Components;
using minimoodle.Dtos;
using minimoodle.Enums;

namespace minimoodle.Components.Pages.Admin
{
    public partial class AdminUsers
    {
        [SupplyParameterFromForm(FormName = "admin-create-user")]
        private CreateUserInput? CreateInput { get; set; }

        private List<UserDto> _users = [];
        private string? _loadError;
        private string? _errorMessage;
        private string? _successMessage;

        protected override async Task OnInitializedAsync()
        {
            CreateInput ??= new();
            await LoadUsersAsync();
        }

        private async Task HandleCreateUser()
        {
            _errorMessage = null;
            _successMessage = null;
            if (CreateInput is null)
            {
                return;
            }

            var result = await AdminManager.CreateUser(CreateInput.Username.Trim(), CreateInput.TemporaryPassword);
            if (result.IsSuccess)
            {
                _successMessage = $"User created successfully (ID: {result.Content.UserId}).";
                CreateInput = new();
                await LoadUsersAsync();
                return;
            }

            _errorMessage = result.ResultError switch
            {
                ResultError.BadRequest => "Invalid username or temporary password.",
                ResultError.Conflict => "A user with this username already exists.",
                ResultError.Unauthorized => "Your session has expired. Please sign in again.",
                ResultError.Forbidden => "You do not have permission to create users.",
                ResultError.ServerError => "Could not reach the server to create the user. Please try again later.",
                _ => result.ErrorMessage ?? "Could not create user."
            };
            await LoadUsersAsync();
        }

        private async Task LoadUsersAsync()
        {
            _loadError = null;

            var result = await AdminManager.GetUsers();
            if (result.IsSuccess && result.Content is not null)
            {
                _users = result.Content.OrderByDescending(u => u.CreatedAt).ToList();
            }
            else
            {
                _loadError = result.ResultError switch
                {
                    ResultError.Unauthorized => "Your session has expired. Please sign in again.",
                    ResultError.Forbidden => "You do not have permission to view users.",
                    ResultError.ServerError => "Could not reach the server to load users. Please try again later.",
                    _ => result.ErrorMessage ?? "Could not load users."
                };
            }
        }

        public sealed class CreateUserInput
        {
            [Required(ErrorMessage = "Username is required.")]
            public string Username { get; set; } = string.Empty;

            [Required(ErrorMessage = "Temporary password is required.")]
            public string TemporaryPassword { get; set; } = string.Empty;
        }
    }
}
