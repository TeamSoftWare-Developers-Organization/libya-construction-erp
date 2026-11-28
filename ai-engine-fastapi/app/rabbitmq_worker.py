"""Asynchronous RabbitMQ consumer for invoice OCR and site vision jobs."""

import os
import pika


def start_worker() -> None:
    """Connect to RabbitMQ and consume async AI processing queues."""
    host = os.getenv("RABBITMQ_HOST", "localhost")
    connection = pika.BlockingConnection(pika.ConnectionParameters(host=host))
    channel = connection.channel()
    channel.queue_declare(queue="erp.ai.jobs", durable=True)

    def _on_message(ch, method, _properties, body: bytes) -> None:
        # TODO: Dispatch invoice OCR / site vision jobs based on payload type
        _ = body
        ch.basic_ack(delivery_tag=method.delivery_tag)

    channel.basic_qos(prefetch_count=1)
    channel.basic_consume(queue="erp.ai.jobs", on_message_callback=_on_message)
    channel.start_consuming()


if __name__ == "__main__":
    start_worker()
