namespace minimoodle.Dtos;

public record struct UserDto(
    string UserId, 
    bool IsAdmin,
    DateTime CreatedAt
);
