namespace minimoodle.Services;

using minimoodle.Dtos;
using minimoodle.Enums;

public class UserManager : IUserManager
{
    private readonly HttpClient _httpClient;

    public UserManager(HttpClient httpClient)
    {
        _httpClient = httpClient;
    }

    public async Task<Result<IEnumerable<MaterialDto>>> GetMaterials(CancellationToken cancellationToken = default)
    {
        var response = await _httpClient.GetAsync("/api/materials/me", cancellationToken);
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
    }

    public async Task<Result<MaterialDto>> GetMaterial(string materialId, CancellationToken cancellationToken = default)
    {
        var response = await _httpClient.GetAsync($"/api/materials/{materialId}", cancellationToken);
        if (response.IsSuccessStatusCode == false)
        {
            return await ApiErrorMatcher.MatchError<MaterialDto>(response, cancellationToken);
        }

        var material = await response.Content.ReadFromJsonAsync<MaterialDto>(cancellationToken: cancellationToken);
        return Result<MaterialDto>.Success(material);
    }

    public async Task<Result> ChangePassword(string newPassword, CancellationToken cancellationToken = default)
    {
        var changePasswordRequest = new { NewPassword = newPassword };
        var response = await _httpClient.PostAsJsonAsync("/api/users/me/password", changePasswordRequest, cancellationToken);

        if (response.IsSuccessStatusCode == false)
        {
            return await ApiErrorMatcher.MatchError(response, cancellationToken);
        }
        return Result.Success();
    }

    private sealed record MaterialListResponse(IEnumerable<MaterialDto>? Materials);
}
