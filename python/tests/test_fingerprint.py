from ludodb import build_fingerprint, player_fingerprint


def test_published_samples():
    assert player_fingerprint(730, 547351, 1788660090) == (
        "1c4d1f1226599271537c08d01d374751efeef0e2cccc114299f6e9a623b64c5d"
    )
    assert (
        build_fingerprint(730, 0, "public", 20458890, "", 1787614760)
        == "f13e80c9db67766443842cbdebd058d507558e97d915bcdb59d0f0cee16e5e8b"
    )
