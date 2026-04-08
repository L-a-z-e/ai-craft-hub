-- ============================================================
-- V42: 모든 테이블 및 컬럼에 비즈니스 의미 주석 추가
-- 컬럼명 반복 금지 — 비즈니스 의미, 단위, 주의사항, FK 참조 명시
-- ============================================================


-- ============================================================
-- 1. Auth 도메인
-- ============================================================

-- users: 사용자 인증 핵심 정보
COMMENT ON TABLE users IS '사용자 인증 핵심 정보. 소프트 삭제 적용 — 물리 DELETE 금지. 프로필/보안/OAuth는 분리된 테이블에서 관리';
COMMENT ON COLUMN users.id IS '내부 식별자 (BIGSERIAL). 다른 테이블 FK 참조용. API에 직접 노출 금지';
COMMENT ON COLUMN users.public_id IS '외부 노출 식별자 (UUID). API 응답/경로에 사용하는 공개 ID';
COMMENT ON COLUMN users.email IS '로그인 이메일 (RFC 5321 최대 254자). OAuth 전용 사용자는 NULL 가능';
COMMENT ON COLUMN users.password_hash IS 'bcrypt 또는 argon2id 해시값. OAuth 전용 사용자는 NULL. 평문 저장 절대 금지';
COMMENT ON COLUMN users.provider IS '최초 가입 경로. EMAIL=이메일 가입, KAKAO/GOOGLE/APPLE/GITHUB=소셜 가입';
COMMENT ON COLUMN users.provider_id IS 'EMAIL 가입자는 NULL. 소셜 가입자의 제공자 측 ID (상세는 user_oauth_providers)';
COMMENT ON COLUMN users.role IS '권한 등급. USER=소비자, CREATOR=스킬 판매자, ADMIN=운영자';
COMMENT ON COLUMN users.tier IS '구독 등급. FREE=무료, PRO=월정액 구독. subscriptions 테이블과 연동';
COMMENT ON COLUMN users.status IS '계정 상태. ACTIVE=정상, DORMANT=휴면(마지막 로그인+1년), WITHDRAWN=탈퇴 처리중, DELETED=익명화 완료';
COMMENT ON COLUMN users.deactivated_at IS '휴면 전환 시각. 마지막 로그인으로부터 1년 경과 시 배치 처리. NULL이면 정상';
COMMENT ON COLUMN users.deletion_scheduled_at IS '탈퇴 신청 시 now()+30일로 설정. 30일 내 철회 가능. 도래 시 개인정보 익명화';
COMMENT ON COLUMN users.created_at IS '계정 최초 생성 시각';
COMMENT ON COLUMN users.updated_at IS '계정 정보 최종 변경 시각';

-- user_profiles: 사용자 프로필 정보
COMMENT ON TABLE user_profiles IS '사용자 표시 이름, 소개 등 프로필 정보. 변경 빈번하여 users 인증 row와 분리. users와 1:1 관계';
COMMENT ON COLUMN user_profiles.id IS '내부 식별자 (BIGSERIAL)';
COMMENT ON COLUMN user_profiles.user_id IS 'users.id 참조. 1:1 관계로 UNIQUE 제약';
COMMENT ON COLUMN user_profiles.public_id IS '프로필 외부 노출 식별자 (UUID)';
COMMENT ON COLUMN user_profiles.nickname IS '화면에 표시되는 이름. 2~20자, 전체 유니크. 변경 시 slug 동기화 필요';
COMMENT ON COLUMN user_profiles.profile_image_url IS '프로필 이미지 CDN URL. NULL이면 기본 아바타 표시';
COMMENT ON COLUMN user_profiles.bio IS '자기소개 텍스트. 최대 1000자';
COMMENT ON COLUMN user_profiles.reputation_score IS '커뮤니티 활동 기반 평판 점수. 리뷰 작성/스킬 판매/기여로 증가';
COMMENT ON COLUMN user_profiles.onboarding_completed IS '온보딩 완료 여부. FALSE이면 앱 진입 시 온보딩 화면으로 안내';
COMMENT ON COLUMN user_profiles.follower_count IS '팔로워 수 (반정규화). follows 테이블 변경 시 비동기 갱신. 정합성 보장 불완전';
COMMENT ON COLUMN user_profiles.following_count IS '팔로잉 수 (반정규화). follows 테이블 변경 시 비동기 갱신. 정합성 보장 불완전';
COMMENT ON COLUMN user_profiles.updated_at IS '프로필 최종 변경 시각';

-- user_auth_state: 보안 상태
COMMENT ON TABLE user_auth_state IS '로그인 시도/잠금 등 보안 상태. 로그인마다 UPDATE되므로 hot row 분리. users와 1:1 관계';
COMMENT ON COLUMN user_auth_state.user_id IS 'users.id 참조 (복합 PK). 1:1 관계';
COMMENT ON COLUMN user_auth_state.login_fail_count IS '연속 로그인 실패 횟수. 성공 시 0으로 리셋. 5회 초과 시 locked_until 설정하여 잠금';
COMMENT ON COLUMN user_auth_state.locked_until IS '계정 잠금 해제 시각. NULL이면 잠금 상태 아님. 현재 시각 이전이면 잠금 해제';
COMMENT ON COLUMN user_auth_state.email_verified IS '이메일 주소 인증 완료 여부. FALSE이면 일부 기능 제한 가능';
COMMENT ON COLUMN user_auth_state.updated_at IS '보안 상태 최종 변경 시각';

-- user_oauth_providers: 소셜 로그인 연결 정보
COMMENT ON TABLE user_oauth_providers IS '소셜 로그인 연결 목록. 한 사용자가 여러 소셜 계정 연결 가능 (users와 1:N)';
COMMENT ON COLUMN user_oauth_providers.id IS '내부 식별자 (BIGSERIAL)';
COMMENT ON COLUMN user_oauth_providers.user_id IS 'users.id 참조. 복수 소셜 연결 가능';
COMMENT ON COLUMN user_oauth_providers.provider IS '소셜 로그인 제공자 종류. KAKAO/GOOGLE/APPLE/GITHUB';
COMMENT ON COLUMN user_oauth_providers.provider_id IS '소셜 제공자가 부여한 사용자 고유 ID. provider와 복합 유니크';
COMMENT ON COLUMN user_oauth_providers.provider_email IS '소셜 제공자에서 받은 이메일. users.email과 다를 수 있음';
COMMENT ON COLUMN user_oauth_providers.provider_name IS '소셜 제공자에서 받은 표시 이름. 참고용';
COMMENT ON COLUMN user_oauth_providers.linked_at IS '소셜 계정 연결 시각';

-- email_verifications: 이메일 인증 토큰
COMMENT ON TABLE email_verifications IS '이메일 주소 인증용 토큰 목록. 인증 완료 후에도 이력 보존. users.email_verify_*에서 분리';
COMMENT ON COLUMN email_verifications.id IS '내부 식별자 (BIGSERIAL)';
COMMENT ON COLUMN email_verifications.user_id IS 'users.id 참조. 재발송 시 복수 행 존재 가능';
COMMENT ON COLUMN email_verifications.token IS '이메일로 전송된 인증 토큰 (64자 랜덤 문자열)';
COMMENT ON COLUMN email_verifications.expires_at IS '토큰 만료 시각. 도래 후 사용 시 재발송 필요';
COMMENT ON COLUMN email_verifications.created_at IS '인증 이메일 발송 시각';
COMMENT ON COLUMN email_verifications.verified_at IS '인증 완료 시각. NULL이면 미완료 또는 만료';

-- expertise_areas: 전문 분야 마스터
COMMENT ON TABLE expertise_areas IS '전문 분야 마스터 코드 테이블. 계층 구조 지원 (parent_id). 시드 데이터 포함';
COMMENT ON COLUMN expertise_areas.id IS '내부 식별자 (BIGSERIAL). user_expertise.area_id가 참조';
COMMENT ON COLUMN expertise_areas.name IS '표시 이름. 예: AI/ML, Software Engineering. 전체 유니크';
COMMENT ON COLUMN expertise_areas.slug IS 'URL 경로용 식별자. 소문자 하이픈 구분. 예: ai-ml';
COMMENT ON COLUMN expertise_areas.description IS '분야 설명. NULL 허용';
COMMENT ON COLUMN expertise_areas.parent_id IS '상위 분야 ID (expertise_areas.id 자기 참조). NULL이면 최상위 분야';
COMMENT ON COLUMN expertise_areas.order_index IS '같은 레벨 내 정렬 순서. 오름차순';
COMMENT ON COLUMN expertise_areas.created_at IS '마스터 데이터 등록 시각';

-- user_expertise: 사용자-전문분야 매핑
COMMENT ON TABLE user_expertise IS '사용자와 전문 분야 N:M 매핑. 복합 PK (user_id, area_id)';
COMMENT ON COLUMN user_expertise.user_id IS 'users.id 참조';
COMMENT ON COLUMN user_expertise.area_id IS 'expertise_areas.id 참조';
COMMENT ON COLUMN user_expertise.is_primary IS '주요 전문 분야 여부. TRUE가 복수일 수 있으나 앱에서 1개 권장';
COMMENT ON COLUMN user_expertise.created_at IS '전문 분야 등록 시각';

-- user_status_history: 사용자 상태 변경 이력
COMMENT ON TABLE user_status_history IS '사용자 status/role 등 상태 변경 감사 로그. 삭제 금지';
COMMENT ON COLUMN user_status_history.id IS '내부 식별자 (BIGSERIAL)';
COMMENT ON COLUMN user_status_history.user_id IS 'users.id 참조';
COMMENT ON COLUMN user_status_history.field IS '변경된 필드명. 예: status, role';
COMMENT ON COLUMN user_status_history.old_value IS '변경 전 값';
COMMENT ON COLUMN user_status_history.new_value IS '변경 후 값';
COMMENT ON COLUMN user_status_history.reason IS '변경 사유. 시스템 자동 변경(배치 등)은 사유 명시';
COMMENT ON COLUMN user_status_history.created_at IS '변경 발생 시각';

-- refresh_token_logs: JWT Refresh Token 감사 로그
COMMENT ON TABLE refresh_token_logs IS 'JWT Refresh Token 발급/교체/폐기 감사 로그. Token Rotation 보안 감사용';
COMMENT ON COLUMN refresh_token_logs.id IS '내부 식별자 (BIGSERIAL)';
COMMENT ON COLUMN refresh_token_logs.user_id IS 'users.id 참조';
COMMENT ON COLUMN refresh_token_logs.token_jti IS 'JWT ID 클레임. 토큰 고유 식별자 (UUID 형식)';
COMMENT ON COLUMN refresh_token_logs.family_id IS 'Token Family ID. 동일 로그인 세션 내 교체 체인 추적용. Rotation 탐지에 사용';
COMMENT ON COLUMN refresh_token_logs.action IS '토큰 처리 액션. ISSUED=발급, ROTATED=교체, REVOKED=폐기';
COMMENT ON COLUMN refresh_token_logs.ip_address IS '요청 출발 IP (IPv4: 최대 15자, IPv6: 최대 45자)';
COMMENT ON COLUMN refresh_token_logs.user_agent IS '요청 브라우저/앱 식별자. 기기 추적용';
COMMENT ON COLUMN refresh_token_logs.created_at IS '로그 기록 시각';


-- ============================================================
-- 2. Craft 도메인
-- ============================================================

-- categories: 스킬 분류 카테고리
COMMENT ON TABLE categories IS '스킬 분류 카테고리. 계층 구조 지원 (parent_id). 최상위 및 하위 분류 혼재';
COMMENT ON COLUMN categories.id IS '내부 식별자 (BIGSERIAL). skills.category_id가 참조';
COMMENT ON COLUMN categories.public_id IS '외부 노출 식별자 (UUID)';
COMMENT ON COLUMN categories.name IS '카테고리 표시 이름. 예: 코딩, 글쓰기';
COMMENT ON COLUMN categories.slug IS 'URL 경로용 식별자. 소문자 하이픈 구분. 전체 유니크';
COMMENT ON COLUMN categories.description IS '카테고리 설명. NULL 허용';
COMMENT ON COLUMN categories.parent_id IS '상위 카테고리 ID (categories.id 자기 참조). NULL이면 최상위';
COMMENT ON COLUMN categories.order_index IS '같은 레벨 내 정렬 순서. 오름차순';
COMMENT ON COLUMN categories.created_at IS '카테고리 등록 시각';
COMMENT ON COLUMN categories.updated_at IS '카테고리 정보 최종 변경 시각';

-- skills: 스킬(프롬프트 패키지) 메인 테이블
COMMENT ON TABLE skills IS '도메인 전문가가 제작한 AI 스킬 (프롬프트 패키지). 소프트 삭제 없음 — ARCHIVED 상태로 비공개 처리';
COMMENT ON COLUMN skills.id IS '내부 식별자 (BIGSERIAL). 연관 테이블 FK 참조용';
COMMENT ON COLUMN skills.public_id IS '외부 노출 식별자 (UUID). API 경로에 사용';
COMMENT ON COLUMN skills.author_id IS 'users.id 참조. 스킬 제작자';
COMMENT ON COLUMN skills.title IS '스킬 제목. 최대 200자';
COMMENT ON COLUMN skills.description IS '스킬 설명. 마케팅 텍스트 포함. TEXT 타입';
COMMENT ON COLUMN skills.category_id IS 'categories.id 참조. NULL이면 미분류';
COMMENT ON COLUMN skills.version IS '현재 공개 버전 문자열. 예: 1.0.0. 상세 이력은 skill_versions';
COMMENT ON COLUMN skills.status IS '공개 상태. DRAFT=초안(비공개), PUBLISHED=공개, ARCHIVED=보관(비공개). 공개 API는 PUBLISHED만 반환';
COMMENT ON COLUMN skills.license IS '사용 라이선스 종류. 예: MIT, CC-BY, PROPRIETARY';
COMMENT ON COLUMN skills.skill_md IS '스킬 마크다운 본문. 실제 프롬프트 콘텐츠 포함. TEXT 타입';
COMMENT ON COLUMN skills.price IS '판매 가격 (원화 정수, 소수점 없음). NUMERIC(10,0). 0이면 무료, NULL이면 미설정';
COMMENT ON COLUMN skills.preview_content IS '비구매자에게 노출되는 미리보기 콘텐츠. TEXT 타입';
COMMENT ON COLUMN skills.thumbnail_url IS '썸네일 이미지 CDN URL. 최대 500자';
COMMENT ON COLUMN skills.created_at IS '스킬 최초 생성 시각';
COMMENT ON COLUMN skills.updated_at IS '스킬 정보 최종 변경 시각';

-- skill_stats: 스킬 통계 (분리된 테이블)
COMMENT ON TABLE skill_stats IS '스킬 집계 통계. 빈번한 UPDATE로 인해 skills에서 분리. skills와 1:1 관계';
COMMENT ON COLUMN skill_stats.skill_id IS 'skills.id 참조 (복합 PK). 1:1 관계';
COMMENT ON COLUMN skill_stats.avg_rating IS '리뷰 평균 별점. NUMERIC(3,2), 범위 0.00~5.00. skill_reviews 변경 시 갱신';
COMMENT ON COLUMN skill_stats.review_count IS '누적 리뷰 수. skill_reviews 행 수와 동기화';
COMMENT ON COLUMN skill_stats.download_count IS '누적 다운로드/구매 수. purchases 확정 시 증가';
COMMENT ON COLUMN skill_stats.view_count IS '누적 조회 수. skill_usage_logs VIEW 액션 기준';
COMMENT ON COLUMN skill_stats.updated_at IS '통계 최종 갱신 시각';

-- skill_quality_scores: AI 품질 분석 점수
COMMENT ON TABLE skill_quality_scores IS 'AI 서비스가 분석한 스킬 품질 점수. 분석 전은 NULL. skills와 1:1 관계';
COMMENT ON COLUMN skill_quality_scores.skill_id IS 'skills.id 참조 (복합 PK). 1:1 관계';
COMMENT ON COLUMN skill_quality_scores.overall_score IS '종합 품질 점수. NUMERIC(5,2), 범위 0.00~100.00';
COMMENT ON COLUMN skill_quality_scores.completeness IS '완성도 세부 점수. NUMERIC(5,2), 범위 0.00~100.00';
COMMENT ON COLUMN skill_quality_scores.structure IS '구조화 세부 점수. NUMERIC(5,2), 범위 0.00~100.00';
COMMENT ON COLUMN skill_quality_scores.clarity IS '명확성 세부 점수. NUMERIC(5,2), 범위 0.00~100.00';
COMMENT ON COLUMN skill_quality_scores.analyzed_at IS 'AI 분석 완료 시각. NULL이면 미분석';
COMMENT ON COLUMN skill_quality_scores.model_version IS '분석에 사용된 AI 모델 버전. 예: gpt-4o-2024-11';

-- skill_embeddings: 벡터 임베딩
COMMENT ON TABLE skill_embeddings IS '스킬 텍스트의 벡터 임베딩. PGVector 유사도 검색에 사용. skills와 1:1 관계';
COMMENT ON COLUMN skill_embeddings.skill_id IS 'skills.id 참조 (복합 PK). 1:1 관계';
COMMENT ON COLUMN skill_embeddings.embedding IS '1536차원 float 벡터. OpenAI text-embedding-3-small 기준. HNSW 인덱스 대상';
COMMENT ON COLUMN skill_embeddings.model IS '임베딩 생성 모델 이름. 기본값: text-embedding-3-small';
COMMENT ON COLUMN skill_embeddings.created_at IS '임베딩 생성 시각. 재생성 시 갱신됨';

-- skill_versions: 버전 이력
COMMENT ON TABLE skill_versions IS '스킬 본문 버전 이력. skills.version이 현재 버전을 가리킴';
COMMENT ON COLUMN skill_versions.id IS '내부 식별자 (BIGSERIAL)';
COMMENT ON COLUMN skill_versions.skill_id IS 'skills.id 참조';
COMMENT ON COLUMN skill_versions.version IS '버전 문자열. 예: 1.0.0, 1.1.0. Semantic Versioning 권장';
COMMENT ON COLUMN skill_versions.content IS '해당 버전의 스킬 마크다운 전체 본문 스냅샷';
COMMENT ON COLUMN skill_versions.changelog IS '이 버전의 변경 사항 요약. NULL이면 최초 버전';
COMMENT ON COLUMN skill_versions.created_at IS '버전 등록(발행) 시각';

-- skill_components: 스킬 구성 요소
COMMENT ON TABLE skill_components IS '스킬을 구성하는 개별 요소 목록. 순서 있음. skills와 1:N 관계';
COMMENT ON COLUMN skill_components.id IS '내부 식별자 (BIGSERIAL)';
COMMENT ON COLUMN skill_components.public_id IS '외부 노출 식별자 (UUID)';
COMMENT ON COLUMN skill_components.skill_id IS 'skills.id 참조';
COMMENT ON COLUMN skill_components.type IS '컴포넌트 종류. PROMPT=프롬프트, CONTEXT=배경 정보, TOOL=도구 정의, OUTPUT=출력 형식';
COMMENT ON COLUMN skill_components.content IS '컴포넌트 실제 내용. TEXT 타입';
COMMENT ON COLUMN skill_components.order_index IS '스킬 내 컴포넌트 정렬 순서. 오름차순';
COMMENT ON COLUMN skill_components.created_at IS '컴포넌트 생성 시각';
COMMENT ON COLUMN skill_components.updated_at IS '컴포넌트 최종 수정 시각';

-- skill_tags: 스킬 태그
COMMENT ON TABLE skill_tags IS '스킬에 부착된 태그 목록. 복합 PK (skill_id, tag). 검색/필터링에 사용';
COMMENT ON COLUMN skill_tags.skill_id IS 'skills.id 참조 (복합 PK 구성)';
COMMENT ON COLUMN skill_tags.tag IS '태그 문자열. 최대 50자. 소문자 정규화 권장';

-- skill_usage_logs: 스킬 조회/다운로드 행동 로그
COMMENT ON TABLE skill_usage_logs IS '스킬 조회(VIEW)/다운로드(DOWNLOAD)/포크(FORK) 행동 로그. 통계 집계의 원본 데이터';
COMMENT ON COLUMN skill_usage_logs.id IS '내부 식별자 (BIGSERIAL)';
COMMENT ON COLUMN skill_usage_logs.skill_id IS 'skills.id 참조';
COMMENT ON COLUMN skill_usage_logs.user_id IS 'users.id 참조. 비로그인 접근은 NULL';
COMMENT ON COLUMN skill_usage_logs.action IS '행동 종류. VIEW=조회, DOWNLOAD=다운로드, FORK=포크';
COMMENT ON COLUMN skill_usage_logs.ip_address IS '요청 출발 IP. 비로그인 사용자 중복 집계 방지용. IPv6 포함 최대 45자';
COMMENT ON COLUMN skill_usage_logs.created_at IS '행동 발생 시각';


-- ============================================================
-- 3. Review 도메인
-- ============================================================

-- skill_reviews: 스킬 리뷰
COMMENT ON TABLE skill_reviews IS '구매자가 작성한 스킬 리뷰. 구매 완료 후에만 작성 가능 (앱 레벨 검증)';
COMMENT ON COLUMN skill_reviews.id IS '내부 식별자 (BIGSERIAL)';
COMMENT ON COLUMN skill_reviews.public_id IS '외부 노출 식별자 (UUID)';
COMMENT ON COLUMN skill_reviews.skill_id IS 'skills.id 참조';
COMMENT ON COLUMN skill_reviews.reviewer_id IS '리뷰 작성자 users.id 참조';
COMMENT ON COLUMN skill_reviews.rating IS '별점. 1~5 정수. SMALLINT 사용. 변경 시 skill_stats.avg_rating 갱신 필요';
COMMENT ON COLUMN skill_reviews.comment IS '리뷰 텍스트. 최대 5000자. NULL이면 별점만 남긴 리뷰';
COMMENT ON COLUMN skill_reviews.created_at IS '리뷰 작성 시각';
COMMENT ON COLUMN skill_reviews.updated_at IS '리뷰 최종 수정 시각';

-- skill_reports: 스킬 신고
COMMENT ON TABLE skill_reports IS '사용자가 접수한 스킬 신고 목록. 동일 사용자+스킬 조합은 1건만 허용';
COMMENT ON COLUMN skill_reports.id IS '내부 식별자 (BIGSERIAL)';
COMMENT ON COLUMN skill_reports.public_id IS '외부 노출 식별자 (UUID)';
COMMENT ON COLUMN skill_reports.reporter_id IS '신고자 users.id 참조';
COMMENT ON COLUMN skill_reports.skill_id IS '신고 대상 skills.id 참조';
COMMENT ON COLUMN skill_reports.reason IS '신고 유형 코드. 예: COPYRIGHT, SPAM, INAPPROPRIATE, MISLEADING';
COMMENT ON COLUMN skill_reports.description IS '신고자가 직접 입력한 상세 설명. TEXT 타입. NULL 허용';
COMMENT ON COLUMN skill_reports.status IS '신고 처리 상태. PENDING=접수, UNDER_REVIEW=검토중, RESOLVED=처리완료, DISMISSED=기각';
COMMENT ON COLUMN skill_reports.reason_detail IS '운영자 검토 메모. 최대 1000자';
COMMENT ON COLUMN skill_reports.resolved_by IS '처리한 운영자 users.id 참조. NULL이면 미처리';
COMMENT ON COLUMN skill_reports.resolution IS '처리 결과 요약. 최대 1000자. NULL이면 미처리';
COMMENT ON COLUMN skill_reports.resolved_at IS '신고 처리 완료 시각. NULL이면 미처리';
COMMENT ON COLUMN skill_reports.created_at IS '신고 접수 시각';
COMMENT ON COLUMN skill_reports.updated_at IS '신고 정보 최종 변경 시각';


-- ============================================================
-- 4. Payment 도메인
-- ============================================================

-- orders: 결제 주문 (구 transactions)
COMMENT ON TABLE orders IS '사용자가 생성한 결제 주문. PG사 결제 요청의 원본 단위. 구 테이블명: transactions';
COMMENT ON COLUMN orders.id IS '내부 식별자 (BIGSERIAL)';
COMMENT ON COLUMN orders.public_id IS '외부 노출 식별자 (UUID)';
COMMENT ON COLUMN orders.buyer_id IS '구매자 users.id 참조';
COMMENT ON COLUMN orders.skill_id IS '구매 대상 skills.id 참조';
COMMENT ON COLUMN orders.pg_order_id IS 'PG사(토스페이먼츠 등)에 전달한 주문번호. 최대 64자. PG사 웹훅 매칭에 사용';
COMMENT ON COLUMN orders.amount IS '결제 요청 금액. NUMERIC(19,4), 소수점 4자리. 단위: 원(KRW). 서버에서 재검증 필수';
COMMENT ON COLUMN orders.currency IS '통화 코드. ISO 4217 3자리. 현재 KRW만 지원';
COMMENT ON COLUMN orders.status IS '주문 상태. PENDING=대기, PAID=결제완료, CANCELLED=취소, REFUNDED=환불';
COMMENT ON COLUMN orders.created_at IS '주문 생성 시각';
COMMENT ON COLUMN orders.updated_at IS '주문 상태 최종 변경 시각';

-- payment_orders: PG사 결제 기록 (구 payment_records)
COMMENT ON TABLE payment_orders IS 'PG사로부터 수신한 결제 승인 원문 기록. 정산/환불 증빙용. 구 테이블명: payment_records';
COMMENT ON COLUMN payment_orders.id IS '내부 식별자 (BIGSERIAL)';
COMMENT ON COLUMN payment_orders.order_id IS 'orders.id 참조. 1건의 주문에 1건의 PG 기록이 원칙';
COMMENT ON COLUMN payment_orders.payment_key IS 'PG사가 발급한 결제 고유 키. 환불/조회 API 호출에 사용. 최대 200자';
COMMENT ON COLUMN payment_orders.pg_provider IS 'PG사 식별자. 예: TOSS, STRIPE';
COMMENT ON COLUMN payment_orders.method IS '결제 수단. 예: CARD, TRANSFER, VIRTUAL_ACCOUNT';
COMMENT ON COLUMN payment_orders.raw_response IS 'PG사 응답 원문 JSON (JSONB). 감사 및 분쟁 해결용. 개인정보 포함 가능';
COMMENT ON COLUMN payment_orders.confirmed_at IS 'PG사 결제 최종 승인 시각. NULL이면 아직 승인 전';
COMMENT ON COLUMN payment_orders.created_at IS 'PG 기록 생성 시각';
COMMENT ON COLUMN payment_orders.updated_at IS 'PG 기록 최종 변경 시각';

-- refunds: 환불 기록
COMMENT ON TABLE refunds IS '결제 취소/환불 기록. 부분 환불 지원 (amount < orders.amount 가능)';
COMMENT ON COLUMN refunds.id IS '내부 식별자 (BIGSERIAL)';
COMMENT ON COLUMN refunds.public_id IS '외부 노출 식별자 (UUID)';
COMMENT ON COLUMN refunds.order_id IS '환불 대상 orders.id 참조';
COMMENT ON COLUMN refunds.amount IS '환불 금액. NUMERIC(19,4). 원(KRW). 0 이상. 원주문 금액 초과 불가 (앱 검증)';
COMMENT ON COLUMN refunds.currency IS '통화 코드. ISO 4217 3자리. 현재 KRW만 지원';
COMMENT ON COLUMN refunds.reason IS '환불 사유. 최대 1000자';
COMMENT ON COLUMN refunds.status IS '환불 진행 상태. REQUESTED=요청, PROCESSING=처리중, COMPLETED=완료, FAILED=실패';
COMMENT ON COLUMN refunds.refunded_at IS '환불 실제 완료 시각. PG사 확인 후 기록. NULL이면 미완료';
COMMENT ON COLUMN refunds.created_at IS '환불 요청 접수 시각';
COMMENT ON COLUMN refunds.updated_at IS '환불 상태 최종 변경 시각';

-- purchases: 구매 내역 (접근 권한)
COMMENT ON TABLE purchases IS '결제 완료 후 발생하는 스킬 소유권 기록. 구매자의 스킬 접근 권한 판단 기준';
COMMENT ON COLUMN purchases.id IS '내부 식별자 (BIGSERIAL)';
COMMENT ON COLUMN purchases.public_id IS '외부 노출 식별자 (UUID)';
COMMENT ON COLUMN purchases.buyer_id IS '구매자 users.id 참조';
COMMENT ON COLUMN purchases.skill_id IS '구매한 skills.id 참조';
COMMENT ON COLUMN purchases.order_id IS '결제 원본 orders.id 참조';
COMMENT ON COLUMN purchases.status IS '소유권 상태. ACTIVE=유효(접근 허용), REFUNDED=환불됨(접근 차단)';
COMMENT ON COLUMN purchases.purchased_at IS '구매 완료(결제 승인) 시각. 영수증 발급 기준 시각';
COMMENT ON COLUMN purchases.created_at IS '레코드 생성 시각';
COMMENT ON COLUMN purchases.updated_at IS '소유권 상태 최종 변경 시각';

-- settlements: 판매자 정산 기록
COMMENT ON TABLE settlements IS '스킬 판매 후 제작자에게 지급할 정산 내역. net_amount = sell_amount - fee_amount';
COMMENT ON COLUMN settlements.id IS '내부 식별자 (BIGSERIAL)';
COMMENT ON COLUMN settlements.seller_id IS '정산 수취인 (스킬 제작자) users.id 참조';
COMMENT ON COLUMN settlements.order_id IS '정산 근거가 되는 orders.id 참조';
COMMENT ON COLUMN settlements.sell_amount IS '판매 금액. NUMERIC(19,4), 단위: 원(KRW). 구 컬럼명: gross_amount';
COMMENT ON COLUMN settlements.fee_amount IS '플랫폼 수수료. NUMERIC(19,4), 단위: 원(KRW). 0 이상';
COMMENT ON COLUMN settlements.net_amount IS '실제 지급액. NUMERIC(19,4), sell_amount - fee_amount. CHECK 제약으로 보장';
COMMENT ON COLUMN settlements.currency IS '통화 코드. ISO 4217 3자리. 현재 KRW만 지원';
COMMENT ON COLUMN settlements.status IS '정산 상태. PENDING=대기, PROCESSING=처리중, SETTLED=완료, FAILED=실패';
COMMENT ON COLUMN settlements.settled_at IS '실제 지급 완료 시각. NULL이면 미지급';
COMMENT ON COLUMN settlements.created_at IS '정산 레코드 생성 시각';
COMMENT ON COLUMN settlements.updated_at IS '정산 상태 최종 변경 시각';


-- ============================================================
-- 5. Notification 도메인
-- ============================================================

-- notifications: 앱 내 알림
COMMENT ON TABLE notifications IS '앱 내 사용자 알림 목록. 읽음 처리는 read_at으로 관리 (is_read 컬럼 대체)';
COMMENT ON COLUMN notifications.id IS '내부 식별자 (BIGSERIAL)';
COMMENT ON COLUMN notifications.public_id IS '외부 노출 식별자 (UUID)';
COMMENT ON COLUMN notifications.user_id IS '알림 수신자 users.id 참조';
COMMENT ON COLUMN notifications.type IS '알림 유형 코드. 예: PURCHASE_COMPLETE, REVIEW_RECEIVED, SETTLEMENT_DONE';
COMMENT ON COLUMN notifications.title IS '알림 제목. 최대 200자. 푸시 알림 제목으로도 사용';
COMMENT ON COLUMN notifications.message IS '알림 본문. 최대 1000자';
COMMENT ON COLUMN notifications.reference_id IS '알림과 연관된 리소스 ID. 최대 100자. reference_type과 함께 사용';
COMMENT ON COLUMN notifications.reference_type IS '연관 리소스 유형. 예: SKILL, ORDER, REVIEW. NULL이면 범용 알림';
COMMENT ON COLUMN notifications.action_url IS '알림 클릭 시 이동할 앱 내 경로. 최대 500자. NULL이면 이동 없음';
COMMENT ON COLUMN notifications.read_at IS '읽음 처리 시각. NULL이면 미읽음. 구 컬럼: is_read BOOLEAN';
COMMENT ON COLUMN notifications.created_at IS '알림 생성 시각';
COMMENT ON COLUMN notifications.updated_at IS '알림 최종 변경 시각';

-- device_tokens: 푸시 알림 디바이스 토큰
COMMENT ON TABLE device_tokens IS 'FCM/APNs 푸시 알림 발송을 위한 디바이스 토큰. 사용자별 복수 기기 지원';
COMMENT ON COLUMN device_tokens.id IS '내부 식별자 (BIGSERIAL)';
COMMENT ON COLUMN device_tokens.user_id IS '토큰 소유자 users.id 참조';
COMMENT ON COLUMN device_tokens.token IS 'FCM Registration Token 또는 APNs Device Token. 최대 500자. 주기적으로 갱신됨';
COMMENT ON COLUMN device_tokens.platform IS '기기 플랫폼. ANDROID 또는 IOS';
COMMENT ON COLUMN device_tokens.created_at IS '토큰 등록 시각';
COMMENT ON COLUMN device_tokens.updated_at IS '토큰 최종 갱신 시각';


-- ============================================================
-- 6. Subscription 도메인
-- ============================================================

-- subscriptions: 구독 계약
COMMENT ON TABLE subscriptions IS 'PRO 구독 계약. 빌링키 기반 자동 결제. plan_type이 users.tier에 반영됨';
COMMENT ON COLUMN subscriptions.id IS '내부 식별자 (BIGSERIAL)';
COMMENT ON COLUMN subscriptions.public_id IS '외부 노출 식별자 (UUID)';
COMMENT ON COLUMN subscriptions.user_id IS '구독자 users.id 참조';
COMMENT ON COLUMN subscriptions.billing_key IS 'PG사에서 발급한 자동결제 빌링키. 안전한 저장 필수. 외부 노출 금지';
COMMENT ON COLUMN subscriptions.status IS '구독 상태. ACTIVE=활성, PAST_DUE=결제실패, CANCELLED=해지, EXPIRED=만료';
COMMENT ON COLUMN subscriptions.plan_type IS '구독 플랜 종류. 예: PRO_MONTHLY, PRO_YEARLY';
COMMENT ON COLUMN subscriptions.plan_amount IS '구독 과금 금액. NUMERIC(12,2), 단위: 원(KRW). NULL이면 미확정';
COMMENT ON COLUMN subscriptions.currency IS '통화 코드. ISO 4217 최대 10자. 현재 KRW만 지원';
COMMENT ON COLUMN subscriptions.current_period_start IS '현재 구독 주기 시작 시각. 갱신마다 업데이트';
COMMENT ON COLUMN subscriptions.current_period_end IS '현재 구독 주기 종료 시각. 도래 시 자동 갱신 시도';
COMMENT ON COLUMN subscriptions.cancelled_at IS '구독 해지 요청 시각. NULL이면 해지 미요청. current_period_end까지는 유효';
COMMENT ON COLUMN subscriptions.created_at IS '구독 최초 시작 시각';
COMMENT ON COLUMN subscriptions.updated_at IS '구독 상태 최종 변경 시각';

-- subscription_payment_logs: 구독 결제 시도 로그
COMMENT ON TABLE subscription_payment_logs IS '구독 자동 갱신 결제 시도 로그. 성공/실패 이력 전체 보존';
COMMENT ON COLUMN subscription_payment_logs.id IS '내부 식별자 (BIGSERIAL)';
COMMENT ON COLUMN subscription_payment_logs.subscription_id IS 'subscriptions.id 참조';
COMMENT ON COLUMN subscription_payment_logs.pg_order_id IS 'PG사에 전달한 구독 결제용 주문번호. 최대 64자';
COMMENT ON COLUMN subscription_payment_logs.amount IS '결제 시도 금액. NUMERIC(19,4). 단위: 원(KRW)';
COMMENT ON COLUMN subscription_payment_logs.status IS '결제 시도 결과. SUCCESS=성공, FAILED=실패, PENDING=처리중';
COMMENT ON COLUMN subscription_payment_logs.pg_provider IS 'PG사 식별자. 예: TOSS. NULL이면 미확인';
COMMENT ON COLUMN subscription_payment_logs.currency IS '통화 코드. ISO 4217 최대 10자. 기본값: KRW';
COMMENT ON COLUMN subscription_payment_logs.payment_key IS 'PG사 결제 성공 시 발급된 키. 실패 시 NULL';
COMMENT ON COLUMN subscription_payment_logs.failure_reason IS '결제 실패 사유. TEXT 타입. PG사 에러 메시지 포함';
COMMENT ON COLUMN subscription_payment_logs.psp_raw_data IS 'PG사 응답 원문 JSON (JSONB). 분쟁/재시도 근거';
COMMENT ON COLUMN subscription_payment_logs.created_at IS '결제 시도 시각';


-- ============================================================
-- 7. Community 도메인
-- ============================================================

-- follows: 팔로우 관계
COMMENT ON TABLE follows IS '사용자 간 팔로우 관계. 복합 PK (follower_id, following_id). 방향 있는 단방향 관계';
COMMENT ON COLUMN follows.follower_id IS '팔로우하는 사용자 users.id 참조 (복합 PK 구성)';
COMMENT ON COLUMN follows.following_id IS '팔로우 받는 사용자 users.id 참조 (복합 PK 구성). follower_id와 동일 불가';
COMMENT ON COLUMN follows.created_at IS '팔로우 시작 시각';

-- discussions: 스킬 토론/댓글
COMMENT ON TABLE discussions IS '스킬에 달린 토론 및 댓글. depth 0=최상위 토론, depth 1=댓글. 소프트 삭제 적용';
COMMENT ON COLUMN discussions.id IS '내부 식별자 (BIGSERIAL)';
COMMENT ON COLUMN discussions.public_id IS '외부 노출 식별자 (UUID)';
COMMENT ON COLUMN discussions.skill_id IS '토론이 달린 skills.id 참조';
COMMENT ON COLUMN discussions.author_id IS '작성자 users.id 참조';
COMMENT ON COLUMN discussions.parent_id IS '상위 토론 discussions.id 참조. NULL이면 최상위 토론';
COMMENT ON COLUMN discussions.depth IS '댓글 깊이. 0=최상위 토론, 1=댓글. SMALLINT. 현재 1단계까지만 지원';
COMMENT ON COLUMN discussions.title IS '토론 제목. 최대 200자. depth=0인 경우에만 유의미. NULL 허용';
COMMENT ON COLUMN discussions.content IS '본문 내용. 최대 5000자';
COMMENT ON COLUMN discussions.is_accepted IS '채택된 답변 여부. 스킬 제작자가 채택. depth=1(댓글)에만 해당';
COMMENT ON COLUMN discussions.deleted_at IS '소프트 삭제 시각. NULL이면 정상. 삭제된 토론은 본문을 "삭제된 댓글입니다"로 대체';
COMMENT ON COLUMN discussions.created_at IS '토론/댓글 작성 시각';
COMMENT ON COLUMN discussions.updated_at IS '토론/댓글 최종 수정 시각';


-- ============================================================
-- 8. Lab 도메인
-- ============================================================

-- harnesses: 스킬 묶음 (하네스)
COMMENT ON TABLE harnesses IS '여러 스킬을 조합한 워크플로우 묶음. 제작자가 구성. DRAFT→PUBLISHED 상태 전이';
COMMENT ON COLUMN harnesses.id IS '내부 식별자 (BIGSERIAL)';
COMMENT ON COLUMN harnesses.public_id IS '외부 노출 식별자 (UUID)';
COMMENT ON COLUMN harnesses.creator_id IS '하네스 제작자 users.id 참조';
COMMENT ON COLUMN harnesses.name IS '하네스 이름. 최대 100자';
COMMENT ON COLUMN harnesses.description IS '하네스 설명. TEXT 타입. NULL 허용';
COMMENT ON COLUMN harnesses.is_public IS '공개 여부. TRUE이면 status=PUBLISHED인 경우 공개 목록 노출';
COMMENT ON COLUMN harnesses.status IS '상태. DRAFT=작성중, PUBLISHED=공개, ARCHIVED=보관';
COMMENT ON COLUMN harnesses.created_at IS '하네스 생성 시각';
COMMENT ON COLUMN harnesses.updated_at IS '하네스 최종 수정 시각';

-- harness_skills: 하네스-스킬 구성
COMMENT ON TABLE harness_skills IS '하네스에 포함된 스킬 목록. 복합 PK (harness_id, skill_id). 순서 및 설정 포함';
COMMENT ON COLUMN harness_skills.harness_id IS 'harnesses.id 참조 (복합 PK 구성)';
COMMENT ON COLUMN harness_skills.skill_id IS '포함된 skills.id 참조 (복합 PK 구성)';
COMMENT ON COLUMN harness_skills.order_index IS '하네스 내 스킬 실행 순서. SMALLINT. 오름차순. 중복 금지 권장';
COMMENT ON COLUMN harness_skills.configuration IS '스킬 실행 설정 JSON (JSONB). 프롬프트 파라미터 오버라이드 등. 기본값: {}';
COMMENT ON COLUMN harness_skills.created_at IS '하네스에 스킬 추가 시각';

-- experiments: A/B 테스트 실험
COMMENT ON TABLE experiments IS '스킬 버전 간 A/B 테스트 실험 정의. DRAFT→RUNNING→ENDED 상태 전이';
COMMENT ON COLUMN experiments.id IS '내부 식별자 (BIGSERIAL)';
COMMENT ON COLUMN experiments.public_id IS '외부 노출 식별자 (UUID)';
COMMENT ON COLUMN experiments.creator_id IS '실험 생성자 users.id 참조';
COMMENT ON COLUMN experiments.name IS '실험 이름. 최대 200자';
COMMENT ON COLUMN experiments.description IS '실험 목적 및 설계 설명. TEXT 타입';
COMMENT ON COLUMN experiments.status IS '실험 진행 상태. DRAFT=설계중, RUNNING=진행중, ENDED=종료, CANCELLED=취소';
COMMENT ON COLUMN experiments.winner_variant_id IS '실험 종료 후 선정된 우승 변형 experiment_variants.id 참조. NULL이면 미선정';
COMMENT ON COLUMN experiments.result_summary IS '실험 결과 요약 JSON (JSONB). 전환율, 노출 수 등 지표 포함';
COMMENT ON COLUMN experiments.started_at IS '실험 시작 시각. RUNNING 전이 시 기록';
COMMENT ON COLUMN experiments.ended_at IS '실험 종료 시각. ENDED 전이 시 기록';
COMMENT ON COLUMN experiments.created_at IS '실험 생성 시각';
COMMENT ON COLUMN experiments.updated_at IS '실험 정보 최종 변경 시각';

-- experiment_variants: A/B 테스트 변형(안)
COMMENT ON TABLE experiment_variants IS 'A/B 테스트 각 변형(안). experiments와 1:N 관계. 트래픽 비율 합이 100이어야 함 (앱 레벨 검증)';
COMMENT ON COLUMN experiment_variants.id IS '내부 식별자 (BIGSERIAL). experiments.winner_variant_id가 참조';
COMMENT ON COLUMN experiment_variants.public_id IS '외부 노출 식별자 (UUID)';
COMMENT ON COLUMN experiment_variants.experiment_id IS '소속 experiments.id 참조';
COMMENT ON COLUMN experiment_variants.skill_id IS '이 변형에서 테스트하는 skills.id 참조';
COMMENT ON COLUMN experiment_variants.variant_label IS '변형 구분 레이블. 예: A, B, C. 최대 5자. 실험 내 유니크 권장';
COMMENT ON COLUMN experiment_variants.traffic_percentage IS '이 변형에 할당할 트래픽 비율 (0~100 정수). 변형들의 합이 100이 되어야 함';
COMMENT ON COLUMN experiment_variants.created_at IS '변형 생성 시각';

-- experiment_impressions: A/B 테스트 노출 로그
COMMENT ON TABLE experiment_impressions IS 'A/B 테스트 노출 이벤트 로그. 사용자가 특정 변형을 노출받을 때 기록';
COMMENT ON COLUMN experiment_impressions.id IS '내부 식별자 (BIGSERIAL)';
COMMENT ON COLUMN experiment_impressions.experiment_id IS '노출된 experiments.id 참조';
COMMENT ON COLUMN experiment_impressions.variant_id IS '노출된 experiment_variants.id 참조';
COMMENT ON COLUMN experiment_impressions.user_id IS '노출 대상 users.id 참조';
COMMENT ON COLUMN experiment_impressions.created_at IS '노출 발생 시각';
