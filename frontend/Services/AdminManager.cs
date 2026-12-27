namespace minimoodle.Services;

using minimoodle.Dtos;
using minimoodle.Enums;

public class AdminManager : IAdminManager
{
    private readonly HttpClient _httpClient;
    private readonly ILogger<AdminManager> _logger;

    public AdminManager(HttpClient httpClient, ILogger<AdminManager> logger)
    {
        _httpClient = httpClient;
        _logger = logger;
    }

    public Task<Result<IEnumerable<UserDto>>> GetUsers(CancellationToken cancellationToken = default) =>
        ServiceExecutor.ExecuteAsync(async () =>
        {
            using var response = await _httpClient.GetAsync("/api/users", cancellationToken);
            if (response.IsSuccessStatusCode == false)
            {
                return await ApiErrorMatcher.MatchError<IEnumerable<UserDto>>(response, cancellationToken);
            }

            var userList = await response.Content.ReadFromJsonAsync<UserListResponse>(cancellationToken: cancellationToken);
            if (userList?.Users == null)
            {
                return Result<IEnumerable<UserDto>>.Failure(ResultError.ServerError, "Failed to retrieve users.");
            }

            return Result<IEnumerable<UserDto>>.Success(userList.Users);
        }, _logger, cancellationToken);

    public Task<Result<UserDto>> GetUser(string userId, CancellationToken cancellationToken = default) =>
        ServiceExecutor.ExecuteAsync(async () =>
        {
            using var response = await _httpClient.GetAsync($"/api/users/{userId}", cancellationToken);
            if (response.IsSuccessStatusCode == false)
            {
                return await ApiErrorMatcher.MatchError<UserDto>(response, cancellationToken);
            }

            var user = await response.Content.ReadFromJsonAsync<UserDto>(cancellationToken: cancellationToken);
            return Result<UserDto>.Success(user);
        }, _logger, cancellationToken);

    public Task<Result<UserDto>> CreateUser(string username, string temporaryPassword, CancellationToken cancellationToken = default) =>
        ServiceExecutor.ExecuteAsync(async () =>
        {
            var createUserRequest = new { Username = username, TemporaryPassword = temporaryPassword };
            using var response = await _httpClient.PostAsJsonAsync("/api/users", createUserRequest, cancellationToken);

            if (response.IsSuccessStatusCode == false)
            {
                return await ApiErrorMatcher.MatchError<UserDto>(response, cancellationToken);
            }

            var createdUser = await response.Content.ReadFromJsonAsync<UserDto>(cancellationToken: cancellationToken);
            return Result<UserDto>.Success(createdUser);
        }, _logger, cancellationToken);

    public Task<Result> DeleteUser(string userId, CancellationToken cancellationToken = default) =>
        ServiceExecutor.ExecuteAsync(async () =>
        {
            using var response = await _httpClient.DeleteAsync($"/api/users/{userId}", cancellationToken);
            if (response.IsSuccessStatusCode == false)
            {
                return await ApiErrorMatcher.MatchError(response, cancellationToken);
            }

            return Result.Success();
        }, _logger, cancellationToken);

    public Task<Result> ChangePassword(string userId, string newPassword, CancellationToken cancellationToken = default) =>
        ServiceExecutor.ExecuteAsync(async () =>
        {
            var changePasswordRequest = new { NewPassword = newPassword };
            using var response = await _httpClient.PutAsJsonAsync($"/api/users/{userId}/password", changePasswordRequest, cancellationToken);

            if (response.IsSuccessStatusCode == false)
            {
                return await ApiErrorMatcher.MatchError(response, cancellationToken);
            }

            return Result.Success();
        }, _logger, cancellationToken);

    public Task<Result<IEnumerable<MaterialDto>>> GetMaterials(CancellationToken cancellationToken = default) =>
        ServiceExecutor.ExecuteAsync(async () =>
        {
            using var response = await _httpClient.GetAsync("/api/materials", cancellationToken);
            if (response.IsSuccessStatusCode == false)
            {
                return await ApiErrorMatcher.MatchError<IEnumerable<MaterialDto>>(response, cancellationToken);
            }

            var materialList = await response.Content.ReadFromJsonAsync<MaterialListResponse>(cancellationToken: cancellationToken);
            if (materialList?.Materials == null)
            {
                return Result<IEnumerable<MaterialDto>>.Failure(ResultError.ServerError, "Failed to retrieve materials.");
            }

            return Result<IEnumerable<MaterialDto>>.Success(materialList.Materials);
        }, _logger, cancellationToken);

    public Task<Result<MaterialDto>> CreateMaterial(MaterialType materialType, string displayName, string description, string content, CancellationToken cancellationToken = default) =>
        ServiceExecutor.ExecuteAsync(async () =>
        {
            var createMaterialRequest = new { MaterialType = materialType, DisplayName = displayName, Description = description, Content = content };
            using var response = await _httpClient.PostAsJsonAsync("/api/materials", createMaterialRequest, cancellationToken);

            if (response.IsSuccessStatusCode == false)
            {
                return await ApiErrorMatcher.MatchError<MaterialDto>(response, cancellationToken);
            }

            var createdMaterial = await response.Content.ReadFromJsonAsync<MaterialDto>(cancellationToken: cancellationToken);
            return Result<MaterialDto>.Success(createdMaterial);
        }, _logger, cancellationToken);

    public Task<Result<MaterialDto>> UpdateMaterial(string materialId, MaterialType materialType, string displayName, string description, string content, CancellationToken cancellationToken = default) =>
        ServiceExecutor.ExecuteAsync(async () =>
        {
            var updateMaterialRequest = new { MaterialType = materialType, DisplayName = displayName, Description = description, Content = content };
            using var response = await _httpClient.PutAsJsonAsync($"/api/materials/{materialId}", updateMaterialRequest, cancellationToken);

            if (response.IsSuccessStatusCode == false)
            {
                return await ApiErrorMatcher.MatchError<MaterialDto>(response, cancellationToken);
            }

            var updatedMaterial = await response.Content.ReadFromJsonAsync<MaterialDto>(cancellationToken: cancellationToken);
            return Result<MaterialDto>.Success(updatedMaterial);
        }, _logger, cancellationToken);

    public Task<Result> DeleteMaterial(string materialId, CancellationToken cancellationToken = default) =>
        ServiceExecutor.ExecuteAsync(async () =>
        {
            using var response = await _httpClient.DeleteAsync($"/api/materials/{materialId}", cancellationToken);
            if (response.IsSuccessStatusCode == false)
            {
                return await ApiErrorMatcher.MatchError(response, cancellationToken);
            }

            return Result.Success();
        }, _logger, cancellationToken);

    public Task<Result<IEnumerable<UserDto>>> GetMaterialAccess(string materialId, CancellationToken cancellationToken = default) =>
        ServiceExecutor.ExecuteAsync(async () =>
        {
            using var response = await _httpClient.GetAsync($"/api/materials/{materialId}/access", cancellationToken);
            if (response.IsSuccessStatusCode == false)
            {
                return await ApiErrorMatcher.MatchError<IEnumerable<UserDto>>(response, cancellationToken);
            }

            var usersWithAccess = await response.Content.ReadFromJsonAsync<UserListResponse>(cancellationToken: cancellationToken);
            if (usersWithAccess?.Users == null)
            {
                return Result<IEnumerable<UserDto>>.Failure(ResultError.ServerError, "Failed to retrieve material access.");
            }

            return Result<IEnumerable<UserDto>>.Success(usersWithAccess.Users);
        }, _logger, cancellationToken);

    public Task<Result> AddMaterialAccess(string materialId, string userId, CancellationToken cancellationToken = default) =>
        ServiceExecutor.ExecuteAsync(async () =>
        {
            var addAccessRequest = new { UserId = userId, MaterialId = materialId };
            using var response = await _httpClient.PostAsJsonAsync("/api/materials/access", addAccessRequest, cancellationToken);
            if (response.IsSuccessStatusCode == false)
            {
                return await ApiErrorMatcher.MatchError(response, cancellationToken);
            }

            return Result.Success();
        }, _logger, cancellationToken);

    public Task<Result> RemoveMaterialAccess(string materialId, string userId, CancellationToken cancellationToken = default) =>
        ServiceExecutor.ExecuteAsync(async () =>
        {
            using var request = new HttpRequestMessage(HttpMethod.Delete, "/api/materials/access")
            {
                Content = JsonContent.Create(new { UserId = userId, MaterialId = materialId })
            };
            using var response = await _httpClient.SendAsync(request, cancellationToken);
            if (response.IsSuccessStatusCode == false)
            {
                return await ApiErrorMatcher.MatchError(response, cancellationToken);
            }

            return Result.Success();
        }, _logger, cancellationToken);

    private sealed record UserListResponse(IEnumerable<UserDto>? Users);
    private sealed record MaterialListResponse(IEnumerable<MaterialDto>? Materials);
}
