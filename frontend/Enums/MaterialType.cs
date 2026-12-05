using System.Text.Json.Serialization;

namespace minimoodle.Enums;

[JsonConverter(typeof(JsonStringEnumConverter))]
public enum MaterialType
{
    Image,
    Text,
}
