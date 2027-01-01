"""Errors from the LudoDB API or from this client before a request is sent."""


class LudoDbError(Exception):
    def __init__(self, message, status, code, path, body=None):
        super().__init__(message)
        self.status = status
        self.code = code
        self.path = path
        self.body = body


class LudoDbRateLimitError(LudoDbError):
    """HTTP 429. Further requests are refused for 10 seconds."""

    def __init__(self, message, path, body=None):
        super().__init__(message, 429, "rate_limit", path, body)


class LudoDbBusyError(LudoDbError):
    """HTTP 202, or a coalesce poll that did not finish."""

    def __init__(self, message, path, ticket, poll, status=202, body=None):
        super().__init__(message, status, "busy", path, body)
        self.ticket = ticket
        self.poll = poll


class LudoDbValidationError(LudoDbError):
    """The call was rejected locally. Nothing was sent."""

    def __init__(self, message):
        super().__init__(message, 0, "validation", "")
