namespace minimoodle.Services;

using minimoodle.Dtos;
using minimoodle.Enums;

public class UserManager : IUserManager
{
    private readonly HttpClient _httpClient;
    private readonly ILogger<UserManager> _logger;

    public UserManager(HttpClient httpClient, ILogger<UserManager> logger)
    {
        _httpClient = httpClient;
        _logger = logger;
    }

    public Task<Result<IEnumerable<MaterialDto>>> GetMaterials(CancellationToken cancellationToken = default) =>
        ServiceExecutor.ExecuteAsync(async () =>
        {
            using var response = await _httpClient.GetAsync("/api/materials/me", cancellationToken);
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

    public Task<Result<MaterialDto>> GetMaterial(string materialId, CancellationToken cancellationToken = default) =>
        ServiceExecutor.ExecuteAsync(async () =>
        {
            using var response = await _httpClient.GetAsync($"/api/materials/{materialId}", cancellationToken);
            if (response.IsSuccessStatusCode == false)
            {
                return await ApiErrorMatcher.MatchError<MaterialDto>(response, cancellationToken);
            }

            var material = await response.Content.ReadFromJsonAsync<MaterialDto>(cancellationToken: cancellationToken);
            return Result<MaterialDto>.Success(material);
        }, _logger, cancellationToken);

    public Task<Result> ChangePassword(string newPassword, CancellationToken cancellationToken = default) =>
        ServiceExecutor.ExecuteAsync(async () =>
        {
            var changePasswordRequest = new { NewPassword = newPassword };
            using var response = await _httpClient.PostAsJsonAsync("/api/users/me/password", changePasswordRequest, cancellationToken);

            if (response.IsSuccessStatusCode == false)
            {
                return await ApiErrorMatcher.MatchError(response, cancellationToken);
            }

            return Result.Success();
        }, _logger, cancellationToken);

    private sealed record MaterialListResponse(IEnumerable<MaterialDto>? Materials);
}
