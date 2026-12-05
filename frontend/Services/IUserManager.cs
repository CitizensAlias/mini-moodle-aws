namespace minimoodle.Services;

using minimoodle.Dtos;
using minimoodle.Enums;

public interface IUserManager
{
    Task<Result<IEnumerable<MaterialDto>>> GetMaterials(CancellationToken cancellationToken = default);
    Task<Result<MaterialDto>> GetMaterial(string materialId, CancellationToken cancellationToken = default);
    Task<Result> ChangePassword(string newPassword, CancellationToken cancellationToken = default);
}
