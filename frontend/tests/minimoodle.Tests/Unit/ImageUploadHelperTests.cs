namespace minimoodle.Tests.Unit;

using Microsoft.AspNetCore.Http;
using minimoodle.Services;
using Xunit;

[Trait("Category", "Unit")]
public class ImageUploadHelperTests
{
    [Fact]
    public async Task ConvertToBase64Async_ValidPngFile_ReturnsBase64DataUri()
    {
        byte[] contentBytes = [0x11, 0x22, 0x33, 0x44];
        using var stream = new MemoryStream(contentBytes);
        var file = new FormFile(stream, 0, contentBytes.Length, "file", "diagram.png")
        {
            Headers = new HeaderDictionary(),
            ContentType = "image/png"
        };

        var result = await ImageUploadHelper.ConvertToBase64Async(file);

        Assert.True(result.IsSuccess);
        Assert.Null(result.ErrorMessage);
        Assert.Equal($"data:image/png;base64,{Convert.ToBase64String(contentBytes)}", result.Base64Content);
    }

    [Fact]
    public async Task ConvertToBase64Async_EmptyFile_ReturnsFailure()
    {
        using var stream = new MemoryStream();
        var file = new FormFile(stream, 0, 0, "file", "empty.png")
        {
            Headers = new HeaderDictionary(),
            ContentType = "image/png"
        };

        var result = await ImageUploadHelper.ConvertToBase64Async(file);

        Assert.False(result.IsSuccess);
        Assert.Null(result.Base64Content);
    }

    [Fact]
    public async Task ConvertToBase64Async_UnsupportedExtension_ReturnsFailure()
    {
        byte[] contentBytes = [0x01, 0x02, 0x03];
        using var stream = new MemoryStream(contentBytes);
        var file = new FormFile(stream, 0, contentBytes.Length, "file", "animation.gif")
        {
            Headers = new HeaderDictionary(),
            ContentType = "image/gif"
        };

        var result = await ImageUploadHelper.ConvertToBase64Async(file);

        Assert.False(result.IsSuccess);
        Assert.Null(result.Base64Content);
    }

    [Fact]
    public async Task ConvertToBase64Async_FileExceedingMaxSize_ReturnsFailure()
    {
        using var stream = new MemoryStream();
        var file = new FormFile(stream, 0, ImageUploadHelper.MaxImageFileSizeBytes + 1, "file", "huge.jpg")
        {
            Headers = new HeaderDictionary(),
            ContentType = "image/jpeg"
        };

        var result = await ImageUploadHelper.ConvertToBase64Async(file);

        Assert.False(result.IsSuccess);
        Assert.Null(result.Base64Content);
    }

    [Theory]
    [InlineData("https://example.com/image.png")]
    [InlineData("http://localhost:8080/pic.jpg")]
    [InlineData("data:image/png;base64,iVBORw0KGgo=")]
    [InlineData("data:image/jpeg;base64,/9j/4AAQ")]
    public void IsDisplayableImageSource_ValidSources_ReturnsTrue(string source)
    {
        Assert.True(ImageUploadHelper.IsDisplayableImageSource(source));
    }

    [Theory]
    [InlineData(null)]
    [InlineData("")]
    [InlineData("   ")]
    [InlineData("javascript:alert(1)")]
    [InlineData("data:image/png;base64,")]
    [InlineData("not-a-valid-source")]
    public void IsDisplayableImageSource_InvalidSources_ReturnsFalse(string? source)
    {
        Assert.False(ImageUploadHelper.IsDisplayableImageSource(source));
    }
}
