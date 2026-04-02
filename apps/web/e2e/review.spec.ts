import { expect, test } from '@playwright/test';

test.describe('리뷰 섹션', () => {
  test('스킬 상세 페이지에서 리뷰 섹션이 표시된다', async ({ page }) => {
    // 마켓플레이스에서 첫 번째 스킬로 이동
    await page.goto('/marketplace');

    const firstSkill = page.locator('[data-testid="skill-card"]').or(
      page.getByRole('article'),
    ).first();
    await expect(firstSkill).toBeVisible({ timeout: 10_000 });
    await firstSkill.click();

    // 스킬 상세 페이지에서 리뷰 섹션 확인
    const reviewSection = page.getByRole('region', { name: /리뷰|review/i }).or(
      page.locator('[data-testid="review-section"]').or(
        page.getByText(/리뷰|평점|review/i).first(),
      ),
    );
    await expect(reviewSection).toBeVisible({ timeout: 10_000 });
  });

  test('리뷰 목록이 렌더링된다', async ({ page }) => {
    await page.goto('/marketplace');

    const firstSkill = page.locator('[data-testid="skill-card"]').or(
      page.getByRole('article'),
    ).first();
    await expect(firstSkill).toBeVisible({ timeout: 10_000 });
    await firstSkill.click();

    // 리뷰 목록이 로드될 때까지 대기
    const reviewItems = page.locator('[data-testid="review-item"]').or(
      page.locator('[data-testid="review-section"] article').or(
        page.locator('.review-item'),
      ),
    );

    // 리뷰가 0개 이상 렌더링됨 (시드 데이터에 따라)
    // 리뷰가 없는 경우 "리뷰 없음" 메시지가 표시될 수 있음
    const hasReviews = (await reviewItems.count()) > 0;
    const hasEmptyMessage = await page.getByText(/리뷰가 없|아직 리뷰|no review/i).isVisible()
      .catch(() => false);

    expect(hasReviews || hasEmptyMessage).toBe(true);
  });
});
