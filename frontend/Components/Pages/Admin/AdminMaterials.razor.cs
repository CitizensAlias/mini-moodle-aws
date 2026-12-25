using System.ComponentModel.DataAnnotations;
using Microsoft.AspNetCore.Components;
using minimoodle.Dtos;
using minimoodle.Enums;

namespace minimoodle.Components.Pages.Admin
{
    public partial class AdminMaterials
    {
        [SupplyParameterFromForm(FormName = "admin-create-material")]
        private CreateMaterialInput? CreateInput { get; set; }

        private List<MaterialDto> _materials = [];
        private string? _loadError;
        private string? _errorMessage;
        private string? _successMessage;

        protected override async Task OnInitializedAsync()
        {
            CreateInput ??= new();
            await LoadMaterialsAsync();
        }

        private async Task HandleCreateMaterial()
        {
            _errorMessage = null;
            _successMessage = null;
            if (CreateInput is null)
            {
                return;
            }

            var result = await AdminManager.CreateMaterial(
                CreateInput.MaterialType,
                CreateInput.DisplayName.Trim(),
                CreateInput.Description?.Trim() ?? string.Empty,
                CreateInput.Content);

            if (result.IsSuccess)
            {
                _successMessage = $"Material \"{result.Content.DisplayName}\" created successfully.";
                CreateInput = new();
                await LoadMaterialsAsync();
                return;
            }

            _errorMessage = result.ResultError switch
            {
                ResultError.BadRequest => "Invalid material details. Please check your input.",
                ResultError.Unauthorized => "Your session has expired. Please sign in again.",
                ResultError.Forbidden => "You do not have permission to create materials.",
                ResultError.ServerError => "Could not reach the server to create the material. Please try again later.",
                _ => result.ErrorMessage ?? "Could not create material."
            };
            await LoadMaterialsAsync();
        }

        private async Task LoadMaterialsAsync()
        {
            _loadError = null;

            var result = await AdminManager.GetMaterials();
            if (result.IsSuccess && result.Content is not null)
            {
                _materials = result.Content.OrderByDescending(m => m.CreatedAt).ToList();
            }
            else
            {
                _loadError = result.ResultError switch
                {
                    ResultError.Unauthorized => "Your session has expired. Please sign in again.",
                    ResultError.Forbidden => "You do not have permission to view materials.",
                    ResultError.ServerError => "Could not reach the server to load materials. Please try again later.",
                    _ => result.ErrorMessage ?? "Could not load materials."
                };
            }
        }

        public sealed class CreateMaterialInput
        {
            public string Description { get; set; } = string.Empty;

            public MaterialType MaterialType { get; set; } = MaterialType.Text;

            [Required(ErrorMessage = "Display name is required.")]
            public string DisplayName { get; set; } = string.Empty;

            [Required(ErrorMessage = "Content is required.")]
            public string Content { get; set; } = string.Empty;
        }
    }
}
