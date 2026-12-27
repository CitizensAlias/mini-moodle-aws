using System.ComponentModel.DataAnnotations;
using Microsoft.AspNetCore.Components;
using minimoodle.Dtos;
using minimoodle.Enums;
using minimoodle.Services;
using MudBlazor;

namespace minimoodle.Components.Pages.Admin
{
    public partial class AdminMaterialDetail
    {
        [CascadingParameter]
        private HttpContext? HttpContext { get; set; }

        [Parameter]
        public string MaterialId { get; set; } = string.Empty;

        [SupplyParameterFromForm(FormName = "admin-update-material")]
        private UpdateMaterialInput? UpdateInput { get; set; }

        [SupplyParameterFromForm(FormName = "admin-delete-material")]
        private DeleteMaterialInput? DeleteInput { get; set; }

        [SupplyParameterFromForm(FormName = "admin-add-access")]
        private AccessUserInput? AddAccessInput { get; set; }

        [SupplyParameterFromForm(FormName = "admin-remove-access")]
        private AccessUserInput? RemoveAccessInput { get; set; }

        private List<UserDto> _allUsers = [];
        private List<UserDto> _accessUsers = [];
        private List<UserDto> _availableUsers = [];
        private string? _materialLoadError;
        private string? _accessLoadError;
        private string? _errorMessage;
        private string? _successMessage;

        private CancellationToken GetCancellationToken() => HttpContext?.RequestAborted ?? CancellationToken.None;

        protected override async Task OnParametersSetAsync()
        {
            var shouldLoadMaterial = UpdateInput is null;

            UpdateInput ??= new();
            DeleteInput ??= new();
            AddAccessInput ??= new();
            RemoveAccessInput ??= new();

            if (shouldLoadMaterial)
            {
                await LoadMaterialForEditAsync();
            }

            await LoadAccessAndUsersAsync();
        }

        private async Task LoadMaterialForEditAsync()
        {
            _materialLoadError = null;

            var allResult = await AdminManager.GetMaterials(GetCancellationToken());
            if (allResult.IsSuccess && allResult.Content is not null)
            {
                var found = allResult.Content.FirstOrDefault(m => string.Equals(m.MaterialId, MaterialId, StringComparison.OrdinalIgnoreCase));
                if (string.IsNullOrEmpty(found.MaterialId) == false)
                {
                    UpdateInput = new UpdateMaterialInput
                    {
                        MaterialType = found.MaterialType,
                        DisplayName = found.DisplayName,
                        Description = found.Description ?? string.Empty,
                        Content = found.MaterialType == MaterialType.Text ? found.Content : string.Empty,
                        ExistingImageContent = found.MaterialType == MaterialType.Image ? found.Content : string.Empty
                    };
                    return;
                }
            }

            var singleResult = await UserManager.GetMaterial(MaterialId, GetCancellationToken());
            if (singleResult.IsSuccess)
            {
                UpdateInput = new UpdateMaterialInput
                {
                    MaterialType = singleResult.Content.MaterialType,
                    DisplayName = singleResult.Content.DisplayName,
                    Description = singleResult.Content.Description ?? string.Empty,
                    Content = singleResult.Content.MaterialType == MaterialType.Text ? singleResult.Content.Content : string.Empty,
                    ExistingImageContent = singleResult.Content.MaterialType == MaterialType.Image ? singleResult.Content.Content : string.Empty
                };
            }
            else
            {
                _materialLoadError = singleResult.ResultError switch
                {
                    ResultError.BadRequest => "Invalid material ID.",
                    ResultError.NotFound => "Material not found.",
                    ResultError.Unauthorized or ResultError.Forbidden => "Could not pre-fill material details due to permissions. You can still update or manage access below.",
                    ResultError.ServerError => "Could not reach the server to load material details. Please try again later.",
                    _ => singleResult.ErrorMessage ?? "Could not pre-fill material details. You can still update or manage access below."
                };
            }
        }

        private async Task LoadAccessAndUsersAsync()
        {
            _accessLoadError = null;

            var accessResult = await AdminManager.GetMaterialAccess(MaterialId, GetCancellationToken());
            if (accessResult.IsSuccess && accessResult.Content is not null)
            {
                _accessUsers = accessResult.Content.ToList();
            }
            else
            {
                _accessLoadError = accessResult.ResultError switch
                {
                    ResultError.BadRequest => "Invalid material ID.",
                    ResultError.NotFound => "Material not found.",
                    ResultError.Unauthorized => "Your session has expired. Please sign in again.",
                    ResultError.Forbidden => "You do not have permission to view material access grants.",
                    ResultError.ServerError => "Could not reach the server to load access grants. Please try again later.",
                    _ => accessResult.ErrorMessage ?? "Could not load material access grants."
                };
            }

            var usersResult = await AdminManager.GetUsers(GetCancellationToken());
            if (usersResult.IsSuccess && usersResult.Content is not null)
            {
                _allUsers = usersResult.Content.ToList();
                var grantedIds = _accessUsers.Select(u => u.UserId).ToHashSet(StringComparer.OrdinalIgnoreCase);
                _availableUsers = _allUsers.Where(u => grantedIds.Contains(u.UserId) == false).ToList();
            }
        }

        private async Task HandleUpdateMaterial()
        {
            _errorMessage = null;
            _successMessage = null;
            if (UpdateInput is null)
            {
                return;
            }

            string contentToSend;
            if (UpdateInput.MaterialType == MaterialType.Image)
            {
                var uploadedFile = HttpContext?.Request.HasFormContentType == true
                    ? HttpContext.Request.Form.Files.GetFile("UpdateImageFile")
                    : null;

                if (uploadedFile is not null && uploadedFile.Length > 0)
                {
                    var conversion = await ImageUploadHelper.ConvertToBase64Async(uploadedFile, GetCancellationToken());
                    if (conversion.IsSuccess == false || string.IsNullOrEmpty(conversion.Base64Content))
                    {
                        _errorMessage = conversion.ErrorMessage ?? "Could not process the selected image file.";
                        return;
                    }

                    contentToSend = conversion.Base64Content;
                }
                else if (string.IsNullOrWhiteSpace(UpdateInput.ExistingImageContent) == false)
                {
                    contentToSend = UpdateInput.ExistingImageContent;
                }
                else
                {
                    _errorMessage = "Please select a JPEG or PNG image file.";
                    return;
                }
            }
            else
            {
                if (string.IsNullOrWhiteSpace(UpdateInput.Content))
                {
                    _errorMessage = "Content is required for text materials.";
                    return;
                }

                contentToSend = UpdateInput.Content;
            }

            var result = await AdminManager.UpdateMaterial(
                MaterialId,
                UpdateInput.MaterialType,
                UpdateInput.DisplayName.Trim(),
                UpdateInput.Description?.Trim() ?? string.Empty,
                contentToSend,
                GetCancellationToken());

            if (result.IsSuccess)
            {
                if (UpdateInput.MaterialType == MaterialType.Image)
                {
                    UpdateInput.ExistingImageContent = contentToSend;
                }
                _successMessage = "Material updated successfully.";
                return;
            }

            _errorMessage = result.ResultError switch
            {
                ResultError.BadRequest => "Invalid material details. Please check your input.",
                ResultError.NotFound => "Material not found.",
                ResultError.Unauthorized => "Your session has expired. Please sign in again.",
                ResultError.Forbidden => "You do not have permission to update materials.",
                ResultError.ServerError => "Could not reach the server to update the material. Please try again later.",
                _ => result.ErrorMessage ?? "Could not update material."
            };
        }

        private async Task HandleDeleteMaterial()
        {
            _errorMessage = null;
            _successMessage = null;

            if ((DeleteInput?.ConfirmDelete == true) == false)
            {
                _errorMessage = "Please check the confirmation box before deleting this material.";
                return;
            }

            var result = await AdminManager.DeleteMaterial(MaterialId, GetCancellationToken());
            if (result.IsSuccess)
            {
                NavigationManager.NavigateTo("/admin/materials", forceLoad: true);
                return;
            }

            _errorMessage = result.ResultError switch
            {
                ResultError.BadRequest => "Invalid material ID.",
                ResultError.NotFound => "Material not found.",
                ResultError.Unauthorized => "Your session has expired. Please sign in again.",
                ResultError.Forbidden => "You do not have permission to delete materials.",
                ResultError.ServerError => "Could not reach the server to delete the material. Please try again later.",
                _ => result.ErrorMessage ?? "Could not delete material."
            };
        }

        private async Task HandleAddAccess()
        {
            _errorMessage = null;
            _successMessage = null;
            if (AddAccessInput is null)
            {
                return;
            }

            var result = await AdminManager.AddMaterialAccess(MaterialId, AddAccessInput.UserId.Trim(), GetCancellationToken());
            if (result.IsSuccess)
            {
                _successMessage = $"Access granted to {_allUsers.FirstOrDefault(u => u.UserId == AddAccessInput.UserId).Username ?? AddAccessInput.UserId}.";
                AddAccessInput = new();
                await LoadAccessAndUsersAsync();
                return;
            }

            _errorMessage = result.ResultError switch
            {
                ResultError.BadRequest => "Invalid user or material ID.",
                ResultError.NotFound => "The selected user or material could not be found.",
                ResultError.Conflict => "This user already has access to the material.",
                ResultError.Unauthorized => "Your session has expired. Please sign in again.",
                ResultError.Forbidden => "You do not have permission to grant material access.",
                ResultError.ServerError => "Could not reach the server to grant access. Please try again later.",
                _ => result.ErrorMessage ?? "Could not grant access."
            };
            await LoadAccessAndUsersAsync();
        }

        private async Task HandleRemoveAccess()
        {
            _errorMessage = null;
            _successMessage = null;

            if (string.IsNullOrWhiteSpace(RemoveAccessInput?.UserId))
            {
                _errorMessage = "Missing user ID for access removal.";
                return;
            }

            var result = await AdminManager.RemoveMaterialAccess(MaterialId, RemoveAccessInput.UserId.Trim(), GetCancellationToken());
            if (result.IsSuccess)
            {
                _successMessage = $"Access removed for {_allUsers.FirstOrDefault(u => u.UserId == RemoveAccessInput.UserId).Username ?? RemoveAccessInput.UserId}.";
                RemoveAccessInput = new();
                await LoadAccessAndUsersAsync();
                return;
            }

            _errorMessage = result.ResultError switch
            {
                ResultError.BadRequest => "Invalid user or material ID.",
                ResultError.NotFound => "Access grant not found.",
                ResultError.Unauthorized => "Your session has expired. Please sign in again.",
                ResultError.Forbidden => "You do not have permission to remove material access.",
                ResultError.ServerError => "Could not reach the server to remove access. Please try again later.",
                _ => result.ErrorMessage ?? "Could not remove access."
            };
            await LoadAccessAndUsersAsync();
        }

        public sealed class UpdateMaterialInput
        {
            public MaterialType MaterialType { get; set; } = MaterialType.Text;

            [Required(ErrorMessage = "Display name is required.")]
            public string DisplayName { get; set; } = string.Empty;

            public string Description { get; set; } = string.Empty;

            public string Content { get; set; } = string.Empty;

            public string ExistingImageContent { get; set; } = string.Empty;
        }

        public sealed class DeleteMaterialInput
        {
            public bool ConfirmDelete { get; set; }
        }

        public sealed class AccessUserInput
        {
            [Required(ErrorMessage = "Please select or enter a user ID.")]
            public string UserId { get; set; } = string.Empty;
        }
    }
}
