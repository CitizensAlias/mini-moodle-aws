using System.ComponentModel.DataAnnotations;
using Microsoft.AspNetCore.Components;
using minimoodle.Dtos;
using minimoodle.Enums;

namespace minimoodle.Components.Pages.Admin
{
    public partial class AdminUserDetail
    {
        [Parameter]
        public string UserId { get; set; } = string.Empty;

        [SupplyParameterFromForm(FormName = "admin-reset-password")]
        private ResetPasswordInput? PasswordInput { get; set; }

        [SupplyParameterFromForm(FormName = "admin-delete-user")]
        private DeleteUserInput? DeleteInput { get; set; }

        private UserDto? _user;
        private string? _loadError;
        private string? _errorMessage;
        private string? _successMessage;

        protected override async Task OnParametersSetAsync()
        {
            PasswordInput ??= new();
            DeleteInput ??= new();
            await LoadUserAsync();
        }

        private async Task LoadUserAsync()
        {
            _loadError = null;

            var result = await AdminManager.GetUser(UserId);
            if (result.IsSuccess)
            {
                _user = result.Content;
            }
            else
            {
                _user = null;
                _loadError = result.ResultError switch
                {
                    ResultError.BadRequest => "Invalid user ID.",
                    ResultError.NotFound => "User not found.",
                    ResultError.Unauthorized => "Your session has expired. Please sign in again.",
                    ResultError.Forbidden => "You do not have permission to view this user.",
                    ResultError.ServerError => "Could not reach the server to load the user. Please try again later.",
                    _ => result.ErrorMessage ?? "Could not load user."
                };
            }
        }

        private async Task HandleResetPassword()
        {
            _errorMessage = null;
            _successMessage = null;
            if (PasswordInput is null)
            {
                return;
            }

            var result = await AdminManager.ChangePassword(UserId, PasswordInput.NewPassword);
            if (result.IsSuccess)
            {
                _successMessage = "User password updated successfully.";
                PasswordInput = new();
                return;
            }

            _errorMessage = result.ResultError switch
            {
                ResultError.BadRequest => "The new password is invalid or does not meet the requirements.",
                ResultError.NotFound => "User not found.",
                ResultError.Unauthorized => "Your session has expired. Please sign in again.",
                ResultError.Forbidden => "You do not have permission to reset passwords.",
                ResultError.ServerError => "Could not reach the server to update the password. Please try again later.",
                _ => result.ErrorMessage ?? "Could not update user password."
            };
        }

        private async Task HandleDeleteUser()
        {
            _errorMessage = null;
            _successMessage = null;

            if ((DeleteInput?.ConfirmDelete == true) == false)
            {
                _errorMessage = "Please check the confirmation box before deleting this user.";
                return;
            }

            var result = await AdminManager.DeleteUser(UserId);
            if (result.IsSuccess)
            {
                NavigationManager.NavigateTo("/admin/users", forceLoad: true);
                return;
            }

            _errorMessage = result.ResultError switch
            {
                ResultError.BadRequest => "Invalid user ID.",
                ResultError.NotFound => "User not found.",
                ResultError.Unauthorized => "Your session has expired. Please sign in again.",
                ResultError.Forbidden => "You do not have permission to delete users.",
                ResultError.ServerError => "Could not reach the server to delete the user. Please try again later.",
                _ => result.ErrorMessage ?? "Could not delete user."
            };
        }

        public sealed class ResetPasswordInput
        {
            [Required(ErrorMessage = "New password is required.")]
            public string NewPassword { get; set; } = string.Empty;

            [Required(ErrorMessage = "Please confirm the new password.")]
            [Compare(nameof(NewPassword), ErrorMessage = "Passwords do not match.")]
            public string ConfirmPassword { get; set; } = string.Empty;
        }

        public sealed class DeleteUserInput
        {
            public bool ConfirmDelete { get; set; }
        }
    }
}
