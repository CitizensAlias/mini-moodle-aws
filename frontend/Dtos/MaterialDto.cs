namespace minimoodle.Dtos;

using minimoodle.Enums;

public record struct MaterialDto(
    string MaterialId,
    MaterialType MaterialType,
    string DisplayName,
    string Content,
    DateTime CreatedAt
);
