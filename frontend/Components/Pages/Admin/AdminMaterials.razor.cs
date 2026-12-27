using System.ComponentModel.DataAnnotations;
using Microsoft.AspNetCore.Components;
using minimoodle.Dtos;
using minimoodle.Enums;
using minimoodle.Services;

namespace minimoodle.Components.Pages.Admin
{
    public partial class AdminMaterials
    {
        [CascadingParameter]
        private HttpContext? HttpContext { get; set; }

        [SupplyParameterFromForm(FormName = "admin-create-material")]
        private CreateMaterialInput? CreateInput { get; set; }

        private List<MaterialDto> _materials = [];
        private string? _loadError;
        private string? _errorMessage;
        private string? _successMessage;

        private CancellationToken GetCancellationToken() => HttpContext?.RequestAborted ?? CancellationToken.None;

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

            string contentToSend;
            if (CreateInput.MaterialType == MaterialType.Image)
            {
                var uploadedFile = HttpContext?.Request.HasFormContentType == true
                    ? HttpContext.Request.Form.Files.GetFile("CreateImageFile")
                    : null;

                if (uploadedFile is null || uploadedFile.Length == 0)
                {
                    _errorMessage = "Please select a JPEG or PNG image file.";
                    await LoadMaterialsAsync();
                    return;
                }

                var conversion = await ImageUploadHelper.ConvertToBase64Async(uploadedFile, GetCancellationToken());
                if (conversion.IsSuccess == false || string.IsNullOrEmpty(conversion.Base64Content))
                {
                    _errorMessage = conversion.ErrorMessage ?? "Could not process the selected image file.";
                    await LoadMaterialsAsync();
                    return;
                }

                contentToSend = conversion.Base64Content;
            }
            else
            {
                if (string.IsNullOrWhiteSpace(CreateInput.Content))
                {
                    _errorMessage = "Content is required for text materials.";
                    await LoadMaterialsAsync();
                    return;
                }

                contentToSend = CreateInput.Content;
            }

            var result = await AdminManager.CreateMaterial(
                CreateInput.MaterialType,
                CreateInput.DisplayName.Trim(),
                CreateInput.Description?.Trim() ?? string.Empty,
                contentToSend,
                GetCancellationToken());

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

            var result = await AdminManager.GetMaterials(GetCancellationToken());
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

            public string Content { get; set; } = string.Empty;
        }
    }
}
