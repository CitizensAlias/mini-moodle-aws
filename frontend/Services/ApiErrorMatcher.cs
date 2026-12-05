namespace minimoodle.Services;

using minimoodle.Services.ApiDtos;
using minimoodle.Enums;
using System.Net;
using System.Net.Http.Json;

public static class ApiErrorMatcher
{
    public static async Task<Result> MatchError(HttpResponseMessage response, CancellationToken cancellationToken)
    {
        var (resultError, message) = await ParseError(response, cancellationToken);
        return Result.Failure(resultError, message);
    }

    public static async Task<Result<T>> MatchError<T>(HttpResponseMessage response, CancellationToken cancellationToken)
    {
        var (resultError, message) = await ParseError(response, cancellationToken);
        return Result<T>.Failure(resultError, message);
    }

    private static async Task<(ResultError resultError, string Message)> ParseError(HttpResponseMessage response, CancellationToken cancellationToken)
    {
        var resultError = response.StatusCode switch
        {
            HttpStatusCode.BadRequest => ResultError.BadRequest,
            HttpStatusCode.Unauthorized => ResultError.Unauthorized,
            HttpStatusCode.Forbidden => ResultError.Forbidden,
            HttpStatusCode.NotFound => ResultError.NotFound,
            HttpStatusCode.Conflict => ResultError.Conflict,
            _ => ResultError.GeneralError
        };

        ErrorResponse? errorResponse = null;
        try
        {
            errorResponse = await response.Content.ReadFromJsonAsync<ErrorResponse>(cancellationToken);
        }
        catch { }

        return (resultError, errorResponse?.Error ?? resultError.ToString());
    }
}

