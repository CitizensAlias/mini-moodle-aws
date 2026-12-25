using minimoodle.Dtos;
using minimoodle.Enums;

namespace minimoodle.Components.Pages
{
    public partial class Materials
    {
        private List<MaterialDto> _materials = [];
        private string? _errorMessage;

        protected override async Task OnInitializedAsync()
        {
            var currentUserResult = await AuthService.GetCurrentUser();
            if (currentUserResult.IsSuccess == false)
            {
                _errorMessage = currentUserResult.ResultError switch
                {
                    ResultError.Unauthorized => "Your session has expired. Please sign in again.",
                    ResultError.ServerError => "Could not reach the server to load your account. Please try again later.",
                    _ => currentUserResult.ErrorMessage ?? "Could not verify the current user."
                };
                return;
            }

            var result = currentUserResult.Content.IsAdmin
                ? await AdminManager.GetMaterials()
                : await UserManager.GetMaterials();

            if (result.IsSuccess && result.Content is not null)
            {
                _materials = result.Content.OrderByDescending(m => m.CreatedAt).ToList();
            }
            else
            {
                _errorMessage = result.ResultError switch
                {
                    ResultError.Unauthorized => "Your session has expired. Please sign in again.",
                    ResultError.ServerError => "Could not reach the server to load your materials. Please try again later.",
                    _ => result.ErrorMessage ?? "Could not load materials."
                };
            }
        }

        private static string GetPreview(string content)
        {
            if (string.IsNullOrWhiteSpace(content))
            {
                return "No preview available.";
            }

            const int maxLength = 120;
            return content.Length <= maxLength ? content : $"{content[..maxLength].TrimEnd()}...";
        }
    }
}
