"""FastAPI entrypoint for the Libya Construction ERP AI Engine."""

from fastapi import FastAPI

app = FastAPI(title="Libya Construction ERP - AI Engine", version="0.1.0")


@app.get("/health")
def health() -> dict[str, str]:
    """Return service liveness status."""
    return {"status": "ok", "service": "ai-engine-fastapi"}
