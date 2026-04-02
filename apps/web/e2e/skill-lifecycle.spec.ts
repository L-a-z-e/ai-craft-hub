import { expect, test } from '@playwright/test';

test.describe('스킬 라이프사이클 (인증 필요)', () => {
  test('인증 후 스킬 목록 페이지에 접근할 수 있다', async ({ page }) => {
    // 로그인 수행
    await page.goto('/auth/login');
    await page.getByLabel(/이메일|email/i).fill('e2e-test@aicrafthub.com');
    await page.getByLabel(/비밀번호|password/i).fill('TestPass123!');
    await page.getByRole('button', { name: /로그인|login/i }).click();

    // 로그인 후 스킬 목록으로 이동
    await page.waitForURL(/\/(dashboard|skills|my)/);
    await page.goto('/skills');

    await expect(page.getByRole('heading', { level: 1 })).toBeVisible();
  });

  test('스킬 생성 페이지가 존재한다 (인증 필요)', async ({ page }) => {
    // 로그인 수행
    await page.goto('/auth/login');
    await page.getByLabel(/이메일|email/i).fill('e2e-test@aicrafthub.com');
    await page.getByLabel(/비밀번호|password/i).fill('TestPass123!');
    await page.getByRole('button', { name: /로그인|login/i }).click();

    await page.waitForURL(/\/(dashboard|skills|my)/);
    await page.goto('/skills/new');

    await expect(page.getByRole('heading')).toBeVisible();
    // 스킬 편집기 또는 생성 폼이 존재하는지 확인
    const editor = page.locator('[data-testid="skill-editor"]').or(
      page.getByRole('textbox').first(),
    );
    await expect(editor).toBeVisible();
  });
});

test.describe('스킬 라이프사이클 (미인증)', () => {
  test('미인증 사용자는 스킬 생성 페이지에 접근할 수 없다', async ({ page }) => {
    await page.goto('/skills/new');

    // 로그인 페이지로 리다이렉트되거나 접근 거부 메시지가 표시됨
    await expect(
      page.getByRole('button', { name: /로그인|login/i }).or(
        page.getByText(/로그인이 필요|인증 필요|권한/i),
      ),
    ).toBeVisible();
  });
});
