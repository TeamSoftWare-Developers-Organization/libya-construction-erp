"""Cost prediction module (XGBoost + LightGBM + TensorFlow/Keras)."""

from dataclasses import dataclass


@dataclass
class CostPredictionResult:
    estimated_cost_lyd: float
    confidence_lower: float
    confidence_upper: float
    model_version: str = "0.1.0-stub"


def predict_project_cost(total_area_sqm: float, base_rate_lyd: float = 1500.0) -> CostPredictionResult:
    """Estimate construction project cost in LYD (placeholder until trained weights are loaded)."""
    estimate = total_area_sqm * base_rate_lyd
    return CostPredictionResult(
        estimated_cost_lyd=estimate,
        confidence_lower=estimate * 0.9,
        confidence_upper=estimate * 1.1,
    )
