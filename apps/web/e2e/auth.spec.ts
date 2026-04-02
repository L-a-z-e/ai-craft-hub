import { expect, test } from '@playwright/test';

test.describe('회원가입 페이지', () => {
  test('회원가입 페이지가 렌더링된다', async ({ page }) => {
    await page.goto('/auth/register');

    await expect(page).toHaveTitle(/회원가입|가입/);
    await expect(page.getByRole('heading', { level: 1 })).toBeVisible();
  });

  test('이메일과 비밀번호 입력 폼이 존재한다', async ({ page }) => {
    await page.goto('/auth/register');

    await expect(page.getByLabel(/이메일|email/i)).toBeVisible();
    await expect(page.getByLabel(/비밀번호|password/i).first()).toBeVisible();
    await expect(page.getByRole('button', { name: /가입|등록|sign up/i })).toBeVisible();
  });
});

test.describe('로그인 페이지', () => {
  test('로그인 페이지가 렌더링된다', async ({ page }) => {
    await page.goto('/auth/login');

    await expect(page).toHaveTitle(/로그인|login/i);
    await expect(page.getByRole('heading', { level: 1 })).toBeVisible();
  });

  test('이메일과 비밀번호 입력 폼이 존재한다', async ({ page }) => {
    await page.goto('/auth/login');

    await expect(page.getByLabel(/이메일|email/i)).toBeVisible();
    await expect(page.getByLabel(/비밀번호|password/i)).toBeVisible();
    await expect(page.getByRole('button', { name: /로그인|login/i })).toBeVisible();
  });
});
