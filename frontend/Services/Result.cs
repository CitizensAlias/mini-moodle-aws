namespace minimoodle.Services;

using minimoodle.Enums;

public sealed class Result
{
    public bool IsSuccess { get; }
    public ResultError? ResultError { get; }
    public string? ErrorMessage { get; }

    private Result(bool isSuccess, ResultError? resultError, string? errorMessage)
    {
        IsSuccess = isSuccess;
        ResultError = resultError;
        ErrorMessage = errorMessage;
    }

    public static Result Success()
    {
        return new Result(true, null, null);
    }

    public static Result Failure(ResultError resultError, string errorMessage)
    {
        return new Result(false, resultError, errorMessage);
    }
}

public sealed class Result<T>
{
    public bool IsSuccess { get; }
    public T? Content { get; }
    public ResultError? ResultError { get; }
    public string? ErrorMessage { get; }
    
    private Result(bool isSuccess, T? content, ResultError? resultError, string? errorMessage)
    {
        IsSuccess = isSuccess;
        Content = content;
        ResultError = resultError;
        ErrorMessage = errorMessage;
    }

    public static Result<T> Success(T content)
    {
        return new Result<T>(true, content, null, null);
    }

    public static Result<T> Failure(ResultError resultError, string errorMessage)
    {
        return new Result<T>(false, default, resultError, errorMessage);
    }
}
