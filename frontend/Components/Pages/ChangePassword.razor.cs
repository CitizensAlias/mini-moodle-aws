using System.ComponentModel.DataAnnotations;
using Microsoft.AspNetCore.Components;
using minimoodle.Enums;

namespace minimoodle.Components.Pages
{
    public partial class ChangePassword
    {
        [SupplyParameterFromForm(FormName = "change-password-form")]
        private ChangePasswordInput? Input { get; set; }

        private string? _errorMessage;
        private string? _successMessage;

        protected override void OnInitialized()
        {
            Input ??= new();   
        }

        private async Task HandleChangePassword()
        {
            _errorMessage = null;
            _successMessage = null;
            if (Input is null)
            {
                return;
            }

            var result = await UserManager.ChangePassword(Input.NewPassword);
            if (result.IsSuccess)
            {
                _successMessage = "Your password has been updated successfully.";
                Input = new();
                return;
            }

            _errorMessage = result.ResultError switch
            {
                ResultError.BadRequest => "The new password does not meet the requirements.",
                ResultError.Unauthorized => "Your session has expired. Please sign in again.",
                ResultError.ServerError => "Could not reach the server to update your password. Please try again later.",
                _ => result.ErrorMessage ?? "Could not change your password."
            };
        }

        public sealed class ChangePasswordInput
        {
            [Required(ErrorMessage = "New password is required.")]
            public string NewPassword { get; set; } = string.Empty;

            [Required(ErrorMessage = "Please confirm your new password.")]
            [Compare(nameof(NewPassword), ErrorMessage = "Passwords do not match.")]
            public string ConfirmPassword { get; set; } = string.Empty;
        }
    }
}
