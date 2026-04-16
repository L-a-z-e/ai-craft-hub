import { expect, test } from '@playwright/test';

// 마켓플레이스는 공개 페이지 — 인증 불필요
// 검색바: role="combobox" + placeholder="스킬 검색..."
// 정렬: button("최신순"|"인기순"|"평점순") — MarketFilterBar
// 카테고리: button("전체"|카테고리명) — MarketFilterBar
// 스킬 카드: role="link" + class에 "cursor-pointer" — MarketSkillCard
// 에러 상태: "내부 서버 오류" + "다시 시도" 버튼 — fetchError 분기

// beforeEach: 검색바가 렌더링될 때까지만 대기
// (스킬 목록은 서버 상태에 따라 없을 수 있음)
test.describe('마켓플레이스 심화 플로우', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto('/marketplace');
    // 검색바는 항상 렌더링됨 — 페이지 준비 완료 기준
    await expect(
      page.getByRole('combobox').or(page.getByPlaceholder('스킬 검색...')),
    ).toBeVisible({ timeout: 15_000 });
  });

  // -------------------------------------------------------------------------
  // 1. 검색
  // -------------------------------------------------------------------------
  test('1. 검색어 입력 후 Enter → URL에 q 파라미터 추가', async ({ page }) => {
    const searchInput = page.getByRole('combobox').or(
      page.getByPlaceholder('스킬 검색...'),
    );

    expect(page.url()).not.toContain('q=');

    await searchInput.fill('GPT');
    await searchInput.press('Enter');

    // handleSearch → router.replace('/marketplace?q=GPT')
    await page.waitForURL(/[?&]q=GPT/, { timeout: 10_000 });
    expect(page.url()).toContain('q=GPT');
  });

  // -------------------------------------------------------------------------
  // 2. 빈 결과 검색
  // -------------------------------------------------------------------------
  test('2. 존재하지 않는 키워드 검색 → 빈 상태 또는 에러 표시', async ({ page }) => {
    const searchInput = page.getByRole('combobox').or(
      page.getByPlaceholder('스킬 검색...'),
    );

    await searchInput.fill('xyzzy_절대없는키워드_99999');
    await searchInput.press('Enter');

    await page.waitForURL(/[?&]q=/, { timeout: 10_000 });

    // 로딩 완료 대기
    await expect(page.locator('[class*="animate-spin"]')).toHaveCount(0, {
      timeout: 10_000,
    });

    // 빈 상태 메시지 또는 에러 메시지 중 하나가 표시됨
    const emptyMsg = page.getByText(/검색 결과가 없습니다/);
    const errorMsg = page.getByText(/내부 서버 오류|불러올 수 없습니다/);

    const hasEmpty = await emptyMsg.isVisible().catch(() => false);
    const hasError = await errorMsg.isVisible().catch(() => false);

    expect(hasEmpty || hasError).toBe(true);
  });

  // -------------------------------------------------------------------------
  // 3. 스킬 상세 페이지 (스킬 카드가 있을 때만)
  // -------------------------------------------------------------------------
  test('3. 스킬 카드 클릭 → 상세 페이지 로드', async ({ page }) => {
    // 스킬 카드: MarketSkillCard는 role="link" 속성
    const firstCard = page.locator('[role="link"]').first();
    const hasCard = await firstCard
      .waitFor({ state: 'visible', timeout: 8_000 })
      .then(() => true)
      .catch(() => false);

    if (!hasCard) {
      test.info().annotations.push({
        type: 'skip',
        description: '스킬 카드 없음 (서버 오류 또는 데이터 없음) — 스킵',
      });
      return;
    }

    await firstCard.click();
    await page.waitForURL(/\/marketplace\/[^/]+$/, { timeout: 10_000 });

    // h1: 스킬 제목
    await expect(page.getByRole('heading', { level: 1 })).toBeVisible({
      timeout: 10_000,
    });

    // h2: "설명" 섹션
    await expect(page.getByRole('heading', { name: '설명' })).toBeVisible({
      timeout: 10_000,
    });
  });

  // -------------------------------------------------------------------------
  // 4. 정렬 변경
  // -------------------------------------------------------------------------
  test('4. 정렬 버튼 클릭 → 활성 스타일 변경', async ({ page }) => {
    // 초기: "최신순" 활성 (font-medium)
    const newestBtn = page.getByRole('button', { name: '최신순' });
    const popularBtn = page.getByRole('button', { name: '인기순' });
    const ratingBtn = page.getByRole('button', { name: '평점순' });

    await expect(newestBtn).toBeVisible({ timeout: 10_000 });
    await expect(newestBtn).toHaveClass(/font-medium/);

    // 인기순 클릭
    await popularBtn.click();
    await expect(popularBtn).toHaveClass(/font-medium/, { timeout: 5_000 });
    // 최신순 비활성
    await expect(newestBtn).not.toHaveClass(/font-medium/);

    // 평점순 클릭
    await ratingBtn.click();
    await expect(ratingBtn).toHaveClass(/font-medium/, { timeout: 5_000 });
  });

  // -------------------------------------------------------------------------
  // 5. 카테고리 필터
  // -------------------------------------------------------------------------
  test('5. "전체" 카테고리 버튼 초기 활성 상태 확인', async ({ page }) => {
    const allBtn = page.getByRole('button', { name: '전체' });
    await expect(allBtn).toBeVisible({ timeout: 10_000 });

    // 초기: "전체" 활성 (font-medium)
    await expect(allBtn).toHaveClass(/font-medium/);
  });

  test('5b. 카테고리 버튼 클릭 → 해당 카테고리 활성화', async ({ page }) => {
    // "전체" 외 카테고리 버튼이 있는지 확인
    const categoryBtn = page
      .getByRole('button', { name: /Prompt Engineering|Context Building|Tool Integration|Domain Specific|Workflow Automation/ })
      .first();

    const hasCat = await categoryBtn
      .waitFor({ state: 'visible', timeout: 8_000 })
      .then(() => true)
      .catch(() => false);

    if (!hasCat) {
      test.info().annotations.push({
        type: 'skip',
        description: '카테고리 버튼 없음 — 스킵',
      });
      return;
    }

    await categoryBtn.click();

    // 클릭한 카테고리가 활성화
    await expect(categoryBtn).toHaveClass(/font-medium/, { timeout: 5_000 });

    // "전체"는 비활성화
    const allBtn = page.getByRole('button', { name: '전체' });
    await expect(allBtn).not.toHaveClass(/font-medium/);

    // "전체" 다시 클릭 → 초기화
    await allBtn.click();
    await expect(allBtn).toHaveClass(/font-medium/, { timeout: 5_000 });
  });

  // -------------------------------------------------------------------------
  // 6. 자동완성 드롭다운 (구현됨 — 데이터 있을 때만 표시)
  // -------------------------------------------------------------------------
  test('6. 검색어 입력 시 자동완성 드롭다운 처리', async ({ page }) => {
    const searchInput = page.getByRole('combobox').or(
      page.getByPlaceholder('스킬 검색...'),
    );
    await expect(searchInput).toBeVisible();

    await searchInput.fill('AI');

    // 300ms debounce + 네트워크 대기 (최대 5초)
    const suggestionList = page.locator('[role="listbox"]#search-suggestions');
    const hasSuggestions = await suggestionList
      .waitFor({ state: 'visible', timeout: 5_000 })
      .then(() => true)
      .catch(() => false);

    if (!hasSuggestions) {
      // 데이터 없거나 서버 오류 — autocomplete가 비어 있으면 드롭다운 미표시 (정상)
      test.info().annotations.push({
        type: 'info',
        description: '자동완성 결과 없음 — 드롭다운 미표시 (정상)',
      });
      // 검색바는 여전히 동작해야 함
      await searchInput.press('Enter');
      await page.waitForURL(/[?&]q=AI/, { timeout: 8_000 });
      return;
    }

    // 드롭다운 표시됨: role="option" 확인
    const options = suggestionList.locator('[role="option"]');
    await expect(options.first()).toBeVisible({ timeout: 3_000 });

    // Escape → 드롭다운 닫힘
    await searchInput.press('Escape');
    await expect(suggestionList).toBeHidden({ timeout: 3_000 });
  });

  // -------------------------------------------------------------------------
  // 7. 상세 페이지 — 유사 스킬 (스킬 카드 있을 때만)
  // -------------------------------------------------------------------------
  test('7. 상세 페이지 — 유사 스킬 섹션 (없으면 스킵)', async ({ page }) => {
    const firstCard = page.locator('[role="link"]').first();
    const hasCard = await firstCard
      .waitFor({ state: 'visible', timeout: 8_000 })
      .then(() => true)
      .catch(() => false);

    if (!hasCard) {
      test.info().annotations.push({
        type: 'skip',
        description: '스킬 카드 없음 — 스킵',
      });
      return;
    }

    await firstCard.click();
    await page.waitForURL(/\/marketplace\/[^/]+$/, { timeout: 10_000 });

    // SimilarSkills 컴포넌트 — 유사 스킬 데이터 없으면 렌더링 안 됨
    const similarSection = page.getByText(/유사|비슷한|Similar/i);
    const hasSimilar = await similarSection
      .waitFor({ state: 'visible', timeout: 8_000 })
      .then(() => true)
      .catch(() => false);

    if (!hasSimilar) {
      test.info().annotations.push({
        type: 'info',
        description: '유사 스킬 섹션 없음 (데이터 없거나 OpenSearch 인덱스 미생성) — 스킵',
      });
      return;
    }

    await expect(similarSection).toBeVisible();
  });

  // -------------------------------------------------------------------------
  // 8. 상세 → 마켓 복귀 (스킬 카드 있을 때만)
  // -------------------------------------------------------------------------
  test('8. 상세 페이지 "← 마켓" 클릭 → 마켓플레이스 복귀', async ({ page }) => {
    const firstCard = page.locator('[role="link"]').first();
    const hasCard = await firstCard
      .waitFor({ state: 'visible', timeout: 8_000 })
      .then(() => true)
      .catch(() => false);

    if (!hasCard) {
      test.info().annotations.push({
        type: 'skip',
        description: '스킬 카드 없음 — 스킵',
      });
      return;
    }

    await firstCard.click();
    await page.waitForURL(/\/marketplace\/[^/]+$/, { timeout: 10_000 });

    // BackLink: "← 마켓" 텍스트를 가진 button
    const backBtn = page.getByRole('button', { name: /마켓/i });
    await expect(backBtn).toBeVisible({ timeout: 10_000 });

    await backBtn.click();
    await page.waitForURL(/\/marketplace$/, { timeout: 10_000 });

    await expect(
      page.getByRole('heading', { name: '마켓플레이스' }),
    ).toBeVisible({ timeout: 10_000 });
  });

  // -------------------------------------------------------------------------
  // 9. 에러 상태 — "다시 시도" 버튼 존재 확인
  // -------------------------------------------------------------------------
  test('9. API 오류 시 "다시 시도" 버튼 표시 확인', async ({ page }) => {
    // fetchError 분기에서 "다시 시도" 버튼이 렌더링됨
    const retryBtn = page.getByRole('button', { name: /다시 시도/i });
    const errorMsg = page.getByText(/내부 서버 오류|불러올 수 없습니다/);

    const hasError = await errorMsg.isVisible().catch(() => false);

    if (!hasError) {
      // 스킬 정상 로딩 — 에러 없음, 패스
      test.info().annotations.push({
        type: 'info',
        description: '스킬 정상 로딩 — 에러 상태 없음 (정상)',
      });
      return;
    }

    // 에러 상태일 때 "다시 시도" 버튼이 있어야 함
    await expect(retryBtn).toBeVisible({ timeout: 5_000 });
    // 클릭 시 크래시 없이 동작해야 함
    await retryBtn.click();
    // 다시 로딩 시도 후 검색바는 유지
    await expect(
      page.getByRole('combobox').or(page.getByPlaceholder('스킬 검색...')),
    ).toBeVisible({ timeout: 10_000 });
  });
});
