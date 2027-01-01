"""SHA-256 fingerprints documented by the public API."""

import hashlib


def player_fingerprint(appid, players, epoch_second):
    """SHA-256 hex of the UTF-8 string ``appid:players:epochSecond``."""
    return _sha256(f"{appid}:{players}:{epoch_second}")


def build_fingerprint(appid, depot, branch, build_id, manifest, epoch_second):
    """SHA-256 hex of ``appid:depot:branch:buildId:manifest:epochSecond``.

    ``manifest`` may be empty.
    """
    return _sha256(f"{appid}:{depot}:{branch}:{build_id}:{manifest}:{epoch_second}")


def _sha256(text):
    return hashlib.sha256(text.encode("utf-8")).hexdigest()
