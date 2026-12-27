using Microsoft.AspNetCore.Components;
using minimoodle.Dtos;
using minimoodle.Enums;

namespace minimoodle.Components.Pages
{
    public partial class MaterialDetail
    {
        [Parameter]
        public string MaterialId { get; set; } = string.Empty;

        private MaterialDto? _material;
        private string? _errorMessage;

        protected override async Task OnParametersSetAsync()
        {
            _material = null;
            _errorMessage = null;

            var result = await UserManager.GetMaterial(MaterialId);
            if (result.IsSuccess)
            {
                _material = result.Content;
            }
            else
            {
                _errorMessage = result.ResultError switch
                {
                    ResultError.BadRequest => "Invalid material ID.",
                    ResultError.Unauthorized or ResultError.Forbidden => "You do not have permission to view this material, or your session has expired.",
                    ResultError.NotFound => "This material could not be found.",
                    ResultError.ServerError => "Could not reach the server to load this material. Please try again later.",
                    _ => result.ErrorMessage ?? "Could not load the requested material."
                };
            }
        }

        private static string GetDownloadFileName(MaterialDto material)
        {
            var extension = material.Content.StartsWith("data:image/png;base64,", StringComparison.OrdinalIgnoreCase)
                ? ".png"
                : ".jpg";

            var safeName = string.IsNullOrWhiteSpace(material.DisplayName)
                ? "image"
                : string.Concat(material.DisplayName.Trim().Select(ch => char.IsLetterOrDigit(ch) || ch == '-' || ch == '_' ? ch : '_'));

            return $"{safeName}{extension}";
        }
    }
}
