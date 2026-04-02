import { expect, test } from '@playwright/test';

test.describe('마켓플레이스', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto('/marketplace');
  });

  test('마켓플레이스 페이지가 로딩된다', async ({ page }) => {
    await expect(page).toHaveTitle(/마켓플레이스|marketplace/i);
    await expect(page.getByRole('heading', { level: 1 })).toBeVisible();
  });

  test('검색바가 존재한다', async ({ page }) => {
    const searchInput = page.getByRole('searchbox').or(
      page.getByPlaceholder(/검색|search/i),
    );
    await expect(searchInput).toBeVisible();
  });

  test('필터바가 존재한다', async ({ page }) => {
    const filterSection = page.getByRole('region', { name: /필터|filter/i }).or(
      page.locator('[data-testid="filter-bar"]'),
    );
    await expect(filterSection).toBeVisible();
  });

  test('스킬 카드가 표시된다', async ({ page }) => {
    const skillCards = page.locator('[data-testid="skill-card"]').or(
      page.getByRole('article'),
    );
    await expect(skillCards.first()).toBeVisible({ timeout: 10_000 });

    const count = await skillCards.count();
    expect(count).toBeGreaterThan(0);
  });
});
