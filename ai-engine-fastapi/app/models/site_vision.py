"""Construction site computer vision module (YOLOv11 + OpenCV)."""


def analyze_site_photo(image_path: str) -> dict[str, object]:
    """Analyze site progress and PPE compliance from a field photograph."""
    return {
        "image_path": image_path,
        "detections": [],
        "status": "stub",
    }
