namespace minimoodle.Tests.Unit;

using System.Net;
using System.Text;
using minimoodle.Enums;
using minimoodle.Services;
using Xunit;

[Trait("Category", "Unit")]
public class ApiErrorMatcherTests
{
    [Theory]
    [InlineData(HttpStatusCode.BadRequest, ResultError.BadRequest, "Invalid input")]
    [InlineData(HttpStatusCode.Unauthorized, ResultError.Unauthorized, "Invalid credentials")]
    [InlineData(HttpStatusCode.Forbidden, ResultError.Forbidden, "Admin access required")]
    [InlineData(HttpStatusCode.NotFound, ResultError.NotFound, "Material not found")]
    [InlineData(HttpStatusCode.Conflict, ResultError.Conflict, "Username already exists")]
    [InlineData(HttpStatusCode.InternalServerError, ResultError.GeneralError, "Unexpected failure")]
    public async Task MatchError_JsonErrorResponse_MapsStatusAndMessage(
        HttpStatusCode statusCode,
        ResultError expectedError,
        string expectedMessage)
    {
        using var response = new HttpResponseMessage(statusCode)
        {
            Content = new StringContent(
                $$"""{"error":"{{expectedMessage}}"}""",
                Encoding.UTF8,
                "application/json")
        };

        var result = await ApiErrorMatcher.MatchError(response, CancellationToken.None);

        Assert.False(result.IsSuccess);
        Assert.Equal(expectedError, result.ResultError);
        Assert.Equal(expectedMessage, result.ErrorMessage);
    }

    [Fact]
    public async Task MatchError_NonJsonBody_FallsBackToErrorEnumName()
    {
        using var response = new HttpResponseMessage(HttpStatusCode.NotFound)
        {
            Content = new StringContent("Not Found", Encoding.UTF8, "text/plain")
        };

        var result = await ApiErrorMatcher.MatchError<string>(response, CancellationToken.None);

        Assert.False(result.IsSuccess);
        Assert.Equal(ResultError.NotFound, result.ResultError);
        Assert.Equal(nameof(ResultError.NotFound), result.ErrorMessage);
    }
}
