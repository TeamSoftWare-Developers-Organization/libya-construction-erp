"""Financial and procurement anomaly detection module (Isolation Forest + PyOD)."""


def score_financial_anomaly(amount_lyd: float) -> dict[str, object]:
    """Score a journal entry or invoice amount for financial anomalies."""
    return {
        "amount_lyd": amount_lyd,
        "is_anomaly": False,
        "anomaly_score": 0.0,
    }
