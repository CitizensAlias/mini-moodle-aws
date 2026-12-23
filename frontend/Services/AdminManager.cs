namespace minimoodle.Services;

using minimoodle.Dtos;
using minimoodle.Enums;

public class AdminManager : IAdminManager
{
    private readonly HttpClient _httpClient;

    public AdminManager(HttpClient httpClient)
    {
        _httpClient = httpClient;
    }

    public async Task<Result<IEnumerable<UserDto>>> GetUsers(CancellationToken cancellationToken = default)
    {
        var response = await _httpClient.GetAsync("/api/users", cancellationToken);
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
    }

    public async Task<Result<UserDto>> GetUser(string userId, CancellationToken cancellationToken = default)
    {
        var response = await _httpClient.GetAsync($"/api/users/{userId}", cancellationToken);
        if (response.IsSuccessStatusCode == false)
        {
            return await ApiErrorMatcher.MatchError<UserDto>(response, cancellationToken);
        }

        var user = await response.Content.ReadFromJsonAsync<UserDto>(cancellationToken: cancellationToken);
        return Result<UserDto>.Success(user);
    }

    public async Task<Result<UserDto>> CreateUser(string username, string temporaryPassword, CancellationToken cancellationToken = default)
    {
        var createUserRequest = new { Username = username, TemporaryPassword = temporaryPassword };
        var response = await _httpClient.PostAsJsonAsync("/api/users", createUserRequest, cancellationToken);

        if (response.IsSuccessStatusCode == false)
        {
            return await ApiErrorMatcher.MatchError<UserDto>(response, cancellationToken);
        }

        var createdUser = await response.Content.ReadFromJsonAsync<UserDto>(cancellationToken: cancellationToken);
        return Result<UserDto>.Success(createdUser);
    }

    public async Task<Result> DeleteUser(string userId, CancellationToken cancellationToken = default)
    {
        var response = await _httpClient.DeleteAsync($"/api/users/{userId}", cancellationToken);
        if (response.IsSuccessStatusCode == false)
        {
            return await ApiErrorMatcher.MatchError(response, cancellationToken);
        }

        return Result.Success();
    }

    public async Task<Result> ChangePassword(string userId, string newPassword, CancellationToken cancellationToken = default)
    {
        var changePasswordRequest = new { NewPassword = newPassword };
        var response = await _httpClient.PutAsJsonAsync($"/api/users/{userId}/password", changePasswordRequest, cancellationToken);

        if (response.IsSuccessStatusCode == false)
        {
            return await ApiErrorMatcher.MatchError(response, cancellationToken);
        }

        return Result.Success();
    }

    public async Task<Result<MaterialDto>> CreateMaterial(string materialId, MaterialType materialType, string displayName, string content, CancellationToken cancellationToken = default)
    {
        var createMaterialRequest = new { MaterialId = materialId, MaterialType = materialType, DisplayName = displayName, Content = content };
        var response = await _httpClient.PostAsJsonAsync("/api/materials", createMaterialRequest, cancellationToken);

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
        var response = await _httpClient.PutAsJsonAsync($"/api/materials/{materialId}", updateMaterialRequest, cancellationToken);

        if (response.IsSuccessStatusCode == false)
        {
            return await ApiErrorMatcher.MatchError<MaterialDto>(response, cancellationToken);
        }

        var updatedMaterial = await response.Content.ReadFromJsonAsync<MaterialDto>(cancellationToken: cancellationToken);
        return Result<MaterialDto>.Success(updatedMaterial);
    }

    public async Task<Result> DeleteMaterial(string materialId, CancellationToken cancellationToken = default)
    {
        var response = await _httpClient.DeleteAsync($"/api/materials/{materialId}", cancellationToken);
        if (response.IsSuccessStatusCode == false)
        {
            return await ApiErrorMatcher.MatchError(response, cancellationToken);
        }

        return Result.Success();
    }

    public async Task<Result<IEnumerable<UserDto>>> GetMaterialAccess(string materialId, CancellationToken cancellationToken = default)
    {
        var response = await _httpClient.GetAsync($"/api/materials/{materialId}/access", cancellationToken);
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

    public async Task<Result> AddMaterialAccess(string materialId, string userId, CancellationToken cancellationToken = default)
    {
        var addAccessRequest = new { UserId = userId, MaterialId = materialId };
        var response = await _httpClient.PostAsJsonAsync("/api/materials/access", addAccessRequest, cancellationToken);
        if (response.IsSuccessStatusCode == false)
        {
            return await ApiErrorMatcher.MatchError(response, cancellationToken);
        }

        return Result.Success();
    }

    public async Task<Result> RemoveMaterialAccess(string materialId, string userId, CancellationToken cancellationToken = default)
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
    }

    private sealed record UserListResponse(IEnumerable<UserDto>? Users);
}
