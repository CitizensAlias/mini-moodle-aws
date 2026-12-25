namespace minimoodle.Services;

using minimoodle.Dtos;
using minimoodle.Enums;

public interface IAdminManager
{
    Task<Result<IEnumerable<UserDto>>> GetUsers(CancellationToken cancellationToken = default);
    Task<Result<UserDto>> GetUser(string userId, CancellationToken cancellationToken = default);
    Task<Result<UserDto>> CreateUser(string username, string temporaryPassword, CancellationToken cancellationToken = default);
    Task<Result> DeleteUser(string userId, CancellationToken cancellationToken = default);
    Task<Result> ChangePassword(string userId, string newPassword, CancellationToken cancellationToken = default);
    Task<Result<IEnumerable<MaterialDto>>> GetMaterials(CancellationToken cancellationToken = default);
    Task<Result<MaterialDto>> CreateMaterial(MaterialType materialType, string displayName, string description, string content, CancellationToken cancellationToken = default);
    Task<Result<MaterialDto>> UpdateMaterial(string materialId, MaterialType materialType, string displayName, string description, string content, CancellationToken cancellationToken = default);
    Task<Result> DeleteMaterial(string materialId, CancellationToken cancellationToken = default);
    Task<Result<IEnumerable<UserDto>>> GetMaterialAccess(string materialId, CancellationToken cancellationToken = default);
    Task<Result> AddMaterialAccess(string materialId, string userId, CancellationToken cancellationToken = default);
    Task<Result> RemoveMaterialAccess(string materialId, string userId, CancellationToken cancellationToken = default);
}
