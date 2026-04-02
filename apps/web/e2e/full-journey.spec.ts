import { expect, test } from '@playwright/test';

test.describe('전체 네비게이션 플로우', () => {
  test('랜딩 -> 마켓플레이스 -> 스킬 상세 전체 여정', async ({ page }) => {
    // 1단계: 랜딩 페이지
    await page.goto('/');
    await expect(page.getByText('AI 스킬 마켓플레이스')).toBeVisible();

    // 마켓플레이스로 이동하는 링크/버튼 클릭
    const marketLink = page.getByRole('link', { name: /마켓플레이스|둘러보기|시작하기/i });
    await expect(marketLink).toBeVisible();
    await marketLink.click();

    // 2단계: 마켓플레이스 페이지
    await page.waitForURL(/\/marketplace/);
    const searchInput = page.getByRole('searchbox').or(
      page.getByPlaceholder(/검색|search/i),
    );
    await expect(searchInput).toBeVisible();

    // 스킬 카드가 로드될 때까지 대기
    const skillCards = page.locator('[data-testid="skill-card"]').or(
      page.getByRole('article'),
    );
    await expect(skillCards.first()).toBeVisible({ timeout: 10_000 });

    // 3단계: 첫 번째 스킬 상세로 이동
    await skillCards.first().click();
    await page.waitForURL(/\/marketplace\/|\/skills\//);

    // 스킬 상세 페이지 요소 확인
    await expect(page.getByRole('heading', { level: 1 })).toBeVisible();

    // 스킬 상세 내용이 표시되는지 확인 (제목, 설명, 평점 등)
    const detailContent = page.locator('[data-testid="skill-detail"]').or(
      page.locator('main'),
    );
    await expect(detailContent).toBeVisible();
  });
});
