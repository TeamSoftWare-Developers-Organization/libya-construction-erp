"""gRPC server exposing real-time AI inference endpoints to Spring Boot."""

from concurrent import futures
import os
import grpc


def serve() -> None:
    """Start the gRPC server on GRPC_PORT (default 50051)."""
    port = os.getenv("GRPC_PORT", "50051")
    server = grpc.server(futures.ThreadPoolExecutor(max_workers=8))
    # TODO: Register generated AiEngineServiceServicer from contracts/proto/ai_engine.proto
    server.add_insecure_port(f"[::]:{port}")
    server.start()
    server.wait_for_termination()


if __name__ == "__main__":
    serve()
