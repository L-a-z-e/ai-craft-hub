FROM python:3.13-slim

WORKDIR /app

# 의존성 레이어 (app/ 변경 시 캐시 유지)
# TODO: uv.lock 또는 requirements.txt(pinned) 추가하여 재현 가능한 빌드 보장
COPY pyproject.toml .
RUN pip install --no-cache-dir .

COPY app/ app/

EXPOSE 8000

CMD ["uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8000"]
