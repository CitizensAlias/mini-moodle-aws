namespace minimoodle.Services;

using minimoodle.Dtos;

public class AdminManager : IAdminManager
{
    private readonly HttpClient _httpClient;

    public AdminManager(IHttpClientFactory httpClientFactory)
    {
        _httpClient = httpClientFactory.CreateClient("BackendApi");
    }

    public async Task<Result<IEnumerable<UserDto>>> GetUsers(CancellationToken cancellationToken = default)
    {
        var response = await _httpClient.GetAsync("/api/admin/users", cancellationToken);
        if (response.IsSuccessStatusCode == false)
        {
            return await ApiErrorMatcher.MatchError<IEnumerable<UserDto>>(response, cancellationToken);
        }

        var users = await response.Content.ReadFromJsonAsync<IEnumerable<UserDto>>(cancellationToken: cancellationToken);
        if (users == null)
        {
            return Result<IEnumerable<UserDto>>.Failure(ResultError.ServerError, "Failed to retrieve users.");
        }
        return Result<IEnumerable<UserDto>>.Success(users);
    }

    public async Task<Result<UserDto>> GetUser(string userId, CancellationToken cancellationToken = default)
    {
        var response = await _httpClient.GetAsync($"/api/admin/users/{userId}", cancellationToken);
        if (response.IsSuccessStatusCode == false)
        {
            return await ApiErrorMatcher.MatchError<UserDto>(response, cancellationToken);
        }

        var user = await response.Content.ReadFromJsonAsync<UserDto>(cancellationToken: cancellationToken);
        return Result<UserDto>.Success(user);
    }

    public async Task<Result<UserDto>> CreateUser(string userId, string temporaryPassword, CancellationToken cancellationToken = default)
    {
        var createUserRequest = new { UserId = userId, TemporaryPassword = temporaryPassword };
        var response = await _httpClient.PostAsJsonAsync("/api/admin/users", createUserRequest, cancellationToken);

        if (response.IsSuccessStatusCode == false)
        {
            return await ApiErrorMatcher.MatchError<UserDto>(response, cancellationToken);
        }

        var createdUser = await response.Content.ReadFromJsonAsync<UserDto>(cancellationToken: cancellationToken);
        return Result<UserDto>.Success(createdUser);
    }

    public async Task<Result> DeleteUser(string userId, CancellationToken cancellationToken = default)
    {
        var response = await _httpClient.DeleteAsync($"/api/admin/users/{userId}", cancellationToken);
        if (response.IsSuccessStatusCode == false)
        {
            return await ApiErrorMatcher.MatchError(response, cancellationToken);
        }

        return Result.Success();
    }

    public async Task<Result> ChangePassword(string userId, string newPassword, CancellationToken cancellationToken = default)
    {
        var changePasswordRequest = new { NewPassword = newPassword };
        var response = await _httpClient.PutAsJsonAsync($"/api/admin/users/{userId}/password", changePasswordRequest, cancellationToken);

        if (response.IsSuccessStatusCode == false)
        {
            return await ApiErrorMatcher.MatchError(response, cancellationToken);
        }

        return Result.Success();
    }

    public async Task<Result<MaterialDto>> CreateMaterial(string materialId, MaterialType materialType, string displayName, string content, CancellationToken cancellationToken = default)
    {
        var createMaterialRequest = new { MaterialId = materialId, MaterialType = materialType, DisplayName = displayName, Content = content };
        var response = await _httpClient.PostAsJsonAsync("/api/admin/materials", createMaterialRequest, cancellationToken);

        if (response.IsSuccessStatusCode == false)
        {
            return await ApiErrorMatcher.MatchError<MaterialDto>(response, cancellationToken);
        }

        var createdMaterial = await response.Content.ReadFromJsonAsync<MaterialDto>(cancellationToken: cancellationToken);
        return Result<MaterialDto>.Success(createdMaterial);
    }

    public async Task<Result<MaterialDto>> UpdateMaterial(string materialId, MaterialType materialType, string displayName, string content, CancellationToken cancellationToken = default)
    {
        var updateMaterialRequest = new { MaterialType = materialType, DisplayName = displayName, Content = content };
        var response = await _httpClient.PutAsJsonAsync($"/api/admin/materials/{materialId}", updateMaterialRequest, cancellationToken);

        if (response.IsSuccessStatusCode == false)
        {
            return await ApiErrorMatcher.MatchError<MaterialDto>(response, cancellationToken);
        }

        var updatedMaterial = await response.Content.ReadFromJsonAsync<MaterialDto>(cancellationToken: cancellationToken);
        return Result<MaterialDto>.Success(updatedMaterial);
    }

    public async Task<Result> DeleteMaterial(string materialId, CancellationToken cancellationToken = default)
    {
        var response = await _httpClient.DeleteAsync($"/api/admin/materials/{materialId}", cancellationToken);
        if (response.IsSuccessStatusCode == false)
        {
            return await ApiErrorMatcher.MatchError(response, cancellationToken);
        }

        return Result.Success();
    }

    public async Task<Result<IEnumerable<UserDto>>> GetMaterialAccess(string materialId, CancellationToken cancellationToken = default)
    {
        var response = await _httpClient.GetAsync($"/api/admin/materials/{materialId}/access", cancellationToken);
        if (response.IsSuccessStatusCode == false)
        {
            return await ApiErrorMatcher.MatchError<IEnumerable<UserDto>>(response, cancellationToken);
        }

        var usersWithAccess = await response.Content.ReadFromJsonAsync<IEnumerable<UserDto>>(cancellationToken: cancellationToken);
        if (usersWithAccess == null)
        {
            return Result<IEnumerable<UserDto>>.Failure(ResultError.ServerError, "Failed to retrieve material access.");
        }
        return Result<IEnumerable<UserDto>>.Success(usersWithAccess);
    }

    public async Task<Result> SetMaterialAccess(string materialId, IEnumerable<string> userIds, CancellationToken cancellationToken = default)
    {
        var setAccessRequest = new { UserIds = userIds };
        var response = await _httpClient.PutAsJsonAsync($"/api/admin/materials/{materialId}/access", setAccessRequest, cancellationToken);

        if (response.IsSuccessStatusCode == false)
        {
            return await ApiErrorMatcher.MatchError(response, cancellationToken);
        }

        return Result.Success();
    }

}
