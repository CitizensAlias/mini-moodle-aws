namespace minimoodle.Services;

using System.Text.Json;
using minimoodle.Enums;

public static class ServiceExecutor
{
    public static async Task<Result> ExecuteAsync(
        Func<Task<Result>> action,
        ILogger logger,
        CancellationToken cancellationToken = default)
    {
        try
        {
            return await action();
        }
        catch (HttpRequestException ex)
        {
            logger.LogError(ex, "Backend API request failed.");
            return Result.Failure(ResultError.ServerError, "Could not reach the backend API. Please try again later.");
        }
        catch (TaskCanceledException ex) when (cancellationToken.IsCancellationRequested == false)
        {
            logger.LogError(ex, "Backend API request timed out.");
            return Result.Failure(ResultError.ServerError, "The request timed out. Please try again.");
        }
        catch (JsonException ex)
        {
            logger.LogError(ex, "Failed to parse backend API response.");
            return Result.Failure(ResultError.ServerError, "Received an invalid response from the server.");
        } 
        catch (Exception ex)
        {
            logger.LogError(ex, "An unexpected error occurred during backend API request.");
            throw;
        }
    }

    public static async Task<Result<T>> ExecuteAsync<T>(
        Func<Task<Result<T>>> action,
        ILogger logger,
        CancellationToken cancellationToken = default)
    {
        try
        {
            return await action();
        }
        catch (HttpRequestException ex)
        {
            logger.LogError(ex, "Backend API request failed.");
            return Result<T>.Failure(ResultError.ServerError, "Could not reach the backend API. Please try again later.");
        }
        catch (TaskCanceledException ex) when (cancellationToken.IsCancellationRequested == false)
        {
            logger.LogError(ex, "Backend API request timed out.");
            return Result<T>.Failure(ResultError.ServerError, "The request timed out. Please try again.");
        }
        catch (JsonException ex)
        {
            logger.LogError(ex, "Failed to parse backend API response.");
            return Result<T>.Failure(ResultError.ServerError, "Received an invalid response from the server.");
        }
        catch (Exception ex)
        {
            logger.LogError(ex, "An unexpected error occurred during backend API request.");
            throw;
        }
    }
}
