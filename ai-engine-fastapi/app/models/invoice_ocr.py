"""Arabic/English construction invoice OCR module (PaddleOCR + LayoutLMv3)."""


def extract_invoice_fields(image_path: str) -> dict[str, object]:
    """Extract structured invoice fields from a scanned site invoice image."""
    return {
        "image_path": image_path,
        "vendor": None,
        "total_lyd": 0.0,
        "status": "stub",
    }
