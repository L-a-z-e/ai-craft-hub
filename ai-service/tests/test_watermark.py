"""워터마크 삽입/추출 테스트."""

import uuid

import pytest
from httpx import AsyncClient


@pytest.fixture
def buyer_id() -> str:
    return str(uuid.uuid4())


async def test_watermark_insert_success(client: AsyncClient, buyer_id: str) -> None:
    """워터마크 삽입 성공."""
    resp = await client.post(
        "/api/v1/ai/watermark/insert",
        json={"content": "Hello world.\nThis is a test.", "buyer_id": buyer_id},
    )
    assert resp.status_code == 200
    body = resp.json()
    assert body["success"] is True
    data = body["data"]
    assert data["watermarkedContent"] != "Hello world.\nThis is a test."
    assert len(data["watermarkHash"]) == 64  # SHA-256 hex


async def test_watermark_insert_empty_content(client: AsyncClient, buyer_id: str) -> None:
    """빈 콘텐츠도 끝에 삽입."""
    resp = await client.post(
        "/api/v1/ai/watermark/insert",
        json={"content": "no punctuation", "buyer_id": buyer_id},
    )
    assert resp.status_code == 200
    data = resp.json()["data"]
    assert len(data["watermarkedContent"]) > len("no punctuation")


async def test_watermark_extract_success(client: AsyncClient, buyer_id: str) -> None:
    """삽입된 콘텐츠에서 추출 성공."""
    # 삽입
    insert_resp = await client.post(
        "/api/v1/ai/watermark/insert",
        json={"content": "Hello world.\nThis is a test.", "buyer_id": buyer_id},
    )
    watermarked = insert_resp.json()["data"]["watermarkedContent"]

    # 추출
    extract_resp = await client.post(
        "/api/v1/ai/watermark/extract",
        json={"content": watermarked},
    )
    assert extract_resp.status_code == 200
    data = extract_resp.json()["data"]
    assert data["found"] is True
    assert data["buyerId"] == buyer_id
    assert data["confidence"] == 1.0


async def test_watermark_extract_no_watermark(client: AsyncClient) -> None:
    """워터마크 없는 콘텐츠에서 추출 실패."""
    resp = await client.post(
        "/api/v1/ai/watermark/extract",
        json={"content": "Plain text without any watermark."},
    )
    assert resp.status_code == 200
    data = resp.json()["data"]
    assert data["found"] is False
    assert data["buyerId"] is None
    assert data["confidence"] == 0.0


async def test_watermark_roundtrip(client: AsyncClient) -> None:
    """삽입 → 추출 라운드트립: buyer_id 일치."""
    original_buyer = str(uuid.uuid4())

    # 삽입
    insert_resp = await client.post(
        "/api/v1/ai/watermark/insert",
        json={"content": "Test content.\nSecond line.", "buyer_id": original_buyer},
    )
    watermarked = insert_resp.json()["data"]["watermarkedContent"]
    insert_hash = insert_resp.json()["data"]["watermarkHash"]

    # 추출
    extract_resp = await client.post(
        "/api/v1/ai/watermark/extract",
        json={"content": watermarked},
    )
    data = extract_resp.json()["data"]
    assert data["found"] is True
    assert data["buyerId"] == original_buyer
    assert data["watermarkHash"] == insert_hash
    assert data["confidence"] == 1.0
