namespace minimoodle.Services;

using minimoodle.Dtos;

public class UserManager : IUserManager
{
    private readonly HttpClient _httpClient;

    public UserManager(IHttpClientFactory httpClientFactory)
    {
        _httpClient = httpClientFactory.CreateClient("BackendApi");
    }

    public async Task<Result<IEnumerable<MaterialDto>>> GetMaterials(CancellationToken cancellationToken = default)
    {
        var response = await _httpClient.GetAsync("/api/materials", cancellationToken);
        if (response.IsSuccessStatusCode == false)
        {
            return await ApiErrorMatcher.MatchError<IEnumerable<MaterialDto>>(response, cancellationToken);
        }

        var materials = await response.Content.ReadFromJsonAsync<IEnumerable<MaterialDto>>(cancellationToken: cancellationToken);
        if (materials == null)
        {
            return Result<IEnumerable<MaterialDto>>.Failure(ResultError.ServerError, "Failed to retrieve materials.");
        }
        return Result<IEnumerable<MaterialDto>>.Success(materials);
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
}
