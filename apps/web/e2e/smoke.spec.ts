import { expect, test } from '@playwright/test';

test('랜딩 페이지가 로드된다', async ({ page }) => {
  await page.goto('/');
  await expect(page.getByText('AI 스킬 마켓플레이스')).toBeVisible();
  await expect(page.getByRole('link', { name: '시작하기' })).toBeVisible();
});
