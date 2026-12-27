FROM mcr.microsoft.com/dotnet/sdk:10.0 AS build
WORKDIR /src

COPY minimoodle.csproj ./
RUN dotnet restore minimoodle.csproj

COPY . .
RUN dotnet publish minimoodle.csproj -c Release -o /app/publish --no-restore

FROM mcr.microsoft.com/dotnet/aspnet:10.0 AS final
WORKDIR /app

ENV ASPNETCORE_HTTP_PORTS=5000
EXPOSE 5000

COPY --from=build /app/publish .
USER $APP_UID

ENTRYPOINT ["dotnet", "minimoodle.dll"]
