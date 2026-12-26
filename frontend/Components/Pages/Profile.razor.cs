using minimoodle.Dtos;
using minimoodle.Enums;

namespace minimoodle.Components.Pages
{
    public partial class Profile
    {
        private UserDto? _user;
        private string? _errorMessage;

        protected override async Task OnInitializedAsync()
        {
            var result = await AuthService.GetCurrentUser();
            if (result.IsSuccess)
            {
                _user = result.Content;
            }
            else
            {
                _errorMessage = result.ResultError switch
                {
                    ResultError.Unauthorized => "Your session has expired. Please sign in again.",
                    ResultError.ServerError => "Could not reach the server to load your profile. Please try again later.",
                    _ => result.ErrorMessage ?? "Could not load your profile."
                };
            }
        }
    }
}
