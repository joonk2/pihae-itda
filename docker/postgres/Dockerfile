# PostgreSQL 17과 pgvector가 포함된 이미지 사용
FROM pgvector/pgvector:pg17

# PostGIS 설치
RUN apt-get update \
    && apt-get install -y --no-install-recommends \
       postgresql-17-postgis-3 \
    && rm -rf /var/lib/apt/lists/*