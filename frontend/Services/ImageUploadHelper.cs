namespace minimoodle.Services;

using Microsoft.AspNetCore.Http;

public static class ImageUploadHelper
{
    public const long MaxImageFileSizeBytes = 10 * 1024 * 1024;

    private static readonly HashSet<string> AllowedExtensions = new(StringComparer.OrdinalIgnoreCase)
    {
        ".jpg",
        ".jpeg",
        ".png"
    };

    private static readonly HashSet<string> AllowedContentTypes = new(StringComparer.OrdinalIgnoreCase)
    {
        "image/jpeg",
        "image/png"
    };

    public static async Task<(bool IsSuccess, string? Base64Content, string? ErrorMessage)> ConvertToBase64Async(
        IFormFile file,
        CancellationToken cancellationToken = default)
    {
        if (file.Length == 0)
        {
            return (false, null, "The selected image file is empty.");
        }

        if (file.Length > MaxImageFileSizeBytes)
        {
            return (false, null, "The image file is too large. Maximum allowed size is 10 MB.");
        }

        var extension = Path.GetExtension(file.FileName);
        if (string.IsNullOrEmpty(extension) || AllowedExtensions.Contains(extension) == false)
        {
            return (false, null, "Only JPEG (.jpg, .jpeg) and PNG (.png) files are supported.");
        }

        if (string.IsNullOrEmpty(file.ContentType) || AllowedContentTypes.Contains(file.ContentType) == false)
        {
            return (false, null, "Only JPEG and PNG image files are supported.");
        }

        using var memoryStream = new MemoryStream((int)file.Length);
        await file.CopyToAsync(memoryStream, cancellationToken);
        var bytes = memoryStream.ToArray();

        var dataUri = $"data:{file.ContentType};base64,{Convert.ToBase64String(bytes)}";
        return (true, dataUri, null);
    }

    public static bool IsHttpUrl(string? value) =>
        string.IsNullOrWhiteSpace(value) == false
        && Uri.TryCreate(value, UriKind.Absolute, out var uri)
        && (uri.Scheme == Uri.UriSchemeHttp || uri.Scheme == Uri.UriSchemeHttps);

    public static bool IsImageDataUri(string? value)
    {
        if (string.IsNullOrWhiteSpace(value))
        {
            return false;
        }

        const string jpegPrefix = "data:image/jpeg;base64,";
        const string pngPrefix = "data:image/png;base64,";

        if (value.StartsWith(jpegPrefix, StringComparison.OrdinalIgnoreCase))
        {
            return value.Length > jpegPrefix.Length;
        }

        if (value.StartsWith(pngPrefix, StringComparison.OrdinalIgnoreCase))
        {
            return value.Length > pngPrefix.Length;
        }

        return false;
    }

    public static bool IsDisplayableImageSource(string? value) =>
        IsHttpUrl(value) || IsImageDataUri(value);
}
