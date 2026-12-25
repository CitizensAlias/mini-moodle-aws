namespace minimoodle.Dtos;

public record struct UserDto(
    string UserId, 
    string Username,
    bool IsAdmin,
    DateTime CreatedAt
);
