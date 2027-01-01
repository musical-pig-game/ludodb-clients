using System.Text.Json.Nodes;

namespace LudoDb.Sdk;

/// <summary>A JSON array of documented objects. Non-objects in the array are skipped.</summary>
public sealed class DocList<T> where T : JsonDoc
{
    private readonly List<T> items;

    private DocList(JsonNode? raw, List<T> items)
    {
        Raw = raw ?? new JsonArray();
        this.items = items;
    }

    /// <summary>The JSON value this list was built from.</summary>
    public JsonNode Raw { get; }

    /// <summary>Documented objects. Non-objects in the array are skipped.</summary>
    public IReadOnlyList<T> Items => items;

    /// <summary>How many documented objects were kept.</summary>
    public int Size => items.Count;

    /// <summary>The documented object at index.</summary>
    public T this[int index] => items[index];

    /// <summary>Wrap a JSON array. A non-array becomes an empty list and keeps the original value on <see cref="Raw"/>.</summary>
    public static DocList<T> Of(JsonNode? raw, Func<JsonNode, T> map)
    {
        var items = new List<T>();
        if (raw is JsonArray array)
        {
            foreach (var item in array)
            {
                if (item is JsonObject obj) items.Add(map(obj));
            }
        }
        return new DocList<T>(raw, items);
    }
}
