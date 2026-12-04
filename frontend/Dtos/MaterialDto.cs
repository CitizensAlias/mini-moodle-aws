namespace minimoodle.Dtos;

public record struct MaterialDto(
    string MaterialId,
    MaterialType MaterialType,
    string DisplayName,
    string Content,
    DateTime CreatedAt
);
