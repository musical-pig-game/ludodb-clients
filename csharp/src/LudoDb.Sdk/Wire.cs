// SPDX-License-Identifier: Apache-2.0
//
// Copyright 2027 Musical Pig LLC
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//     http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

using System.Net.Http.Headers;
using System.Text;
using System.Text.Json;
using System.Text.Json.Nodes;
using System.Text.RegularExpressions;

namespace LudoDb.Sdk;

static class Wire
{
    private static readonly Regex TicketPattern = new("^[A-Za-z0-9_-]{1,128}$", RegexOptions.CultureInvariant);

    internal sealed class Response
    {
        internal readonly int Status;
        internal readonly IReadOnlyDictionary<string, string> Headers;
        internal readonly string Text;

        internal Response(int status, IReadOnlyDictionary<string, string> headers, string text)
        {
            Status = status;
            Headers = headers;
            Text = text;
        }
    }

    internal interface ITransport
    {
        Response Send(string method, string url, IReadOnlyDictionary<string, string> headers, string? body);
    }

    internal sealed class HttpTransport : ITransport
    {
        private readonly HttpClient http;

        internal HttpTransport()
            : this(new HttpClient { Timeout = TimeSpan.FromSeconds(60) })
        {
        }

        internal HttpTransport(HttpClient http)
        {
            this.http = http;
        }

        public Response Send(string method, string url, IReadOnlyDictionary<string, string> headers, string? body)
        {
            using var request = new HttpRequestMessage(new HttpMethod(method), url);
            foreach (var pair in headers) request.Headers.TryAddWithoutValidation(pair.Key, pair.Value);
            if (body != null)
            {
                request.Content = new StringContent(body, Encoding.UTF8, "application/json");
            }
            using var response = http.Send(request);
            var text = Read(response.Content);
            var collected = new Dictionary<string, string>(StringComparer.OrdinalIgnoreCase);
            Collect(response.Headers, collected);
            Collect(response.Content.Headers, collected);
            return new Response((int)response.StatusCode, collected, text);
        }

        private static string Read(HttpContent content)
        {
            using var stream = content.ReadAsStream();
            using var reader = new StreamReader(stream, Encoding.UTF8);
            return reader.ReadToEnd();
        }

        private static void Collect(HttpHeaders headers, Dictionary<string, string> collected)
        {
            foreach (var pair in headers)
            {
                collected[pair.Key.ToLowerInvariant()] = string.Join(", ", pair.Value);
            }
        }
    }

    internal static JsonNode Parse(string text, int status, string path)
    {
        try
        {
            var node = JsonNode.Parse(text);
            if (node == null) throw new JsonException("null");
            return node;
        }
        catch (JsonException)
        {
            throw new LudoDbException("Response was not JSON", status, "invalid_json", path, text);
        }
    }

    internal static bool Pending(int status, string text)
    {
        if (status != 200) return false;
        try
        {
            var value = JsonNode.Parse(text);
            if (value is not JsonObject obj) return false;
            var statusNode = obj["status"];
            if (statusNode is not JsonValue typed) return false;
            if (typed.GetValueKind() != JsonValueKind.String) return false;
            return typed.GetValue<string>() == "pending";
        }
        catch (JsonException)
        {
            return false;
        }
    }

    internal static (string Ticket, string Poll) ReadTicket(string text)
    {
        var ticket = "";
        var poll = "";
        try
        {
            var value = JsonNode.Parse(text);
            if (value is JsonObject obj)
            {
                if (obj["ticket"] is JsonValue ticketValue && ticketValue.GetValueKind() == JsonValueKind.String)
                    ticket = ticketValue.GetValue<string>();
                if (obj["poll"] is JsonValue pollValue && pollValue.GetValueKind() == JsonValueKind.String)
                    poll = pollValue.GetValue<string>();
            }
        }
        catch (JsonException)
        {
            ticket = "";
        }
        if (!TicketPattern.IsMatch(ticket)) return ("", poll);
        if (poll.Length == 0) poll = "/api/v1/coalesce/" + ticket;
        return (ticket, poll);
    }

    internal static LudoDbException HttpError(int status, string? text, string path)
    {
        var fallback = "HTTP " + status.ToString(System.Globalization.CultureInfo.InvariantCulture);
        var message = fallback;
        var trimmed = text == null ? "" : text.Trim();
        try
        {
            var value = JsonNode.Parse(text == null || text.Length == 0 ? "null" : text);
            if (value is JsonObject obj)
            {
                var error = obj["error"];
                if (error is JsonValue typed && typed.GetValueKind() == JsonValueKind.String && typed.GetValue<string>().Length > 0)
                    message = typed.GetValue<string>();
            }
        }
        catch (JsonException)
        {
            if (trimmed.Length > 0) message = Slice(trimmed);
        }
        if (message == fallback && trimmed.Length > 0) message = Slice(trimmed);
        if (status == 429) return new LudoDbRateLimitException(message, path, text);
        var code = message == fallback ? "http_error" : message;
        return new LudoDbException(message, status, code, path, text);
    }

    internal static LudoDbBusyException Busy(int status, string text, string path)
    {
        var ticket = ReadTicket(text);
        return new LudoDbBusyException("The server is busy. Poll the ticket.", path, ticket.Ticket, ticket.Poll, status, text);
    }

    internal static string Write(object value)
    {
        try
        {
            return JsonSerializer.Serialize(value);
        }
        catch (Exception)
        {
            throw new LudoDbValidationException("could not encode JSON");
        }
    }

    private static string Slice(string text)
    {
        return text.Length > 500 ? text[..500] : text;
    }
}
