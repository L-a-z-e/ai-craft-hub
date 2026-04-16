import { expect, test } from '@playwright/test';

const API_BASE = process.env.API_BASE_URL ?? 'http://localhost:8080';

function uid() {
  return `${Date.now()}${Math.random().toString(36).slice(2, 6)}`;
}

test.describe('회원가입 플로우', () => {
  test('폼이 정상 렌더링된다', async ({ page }) => {
    await page.goto('/register');
    await expect(page.getByRole('heading', { name: '회원가입' })).toBeVisible();
    await expect(page.getByRole('textbox', { name: '닉네임' })).toBeVisible();
    await expect(page.getByRole('textbox', { name: '이메일 주소' })).toBeVisible();
    await expect(page.getByRole('textbox', { name: '비밀번호' })).toBeVisible();
    await expect(page.getByRole('button', { name: '회원가입' })).toBeVisible();
  });

  test('소셜 로그인 버튼이 존재한다', async ({ page }) => {
    await page.goto('/register');
    await expect(page.getByRole('button', { name: '카카오로 가입' })).toBeVisible();
    await expect(page.getByRole('button', { name: /Google/i })).toBeVisible();
  });

  test('비밀번호 강도 표시기가 작동한다', async ({ page }) => {
    await page.goto('/register');
    const pwInput = page.getByRole('textbox', { name: '비밀번호' });
    await pwInput.fill('ab');
    await expect(page.getByText('약함')).toBeVisible();
    await pwInput.fill('Abcdef1!');
    await expect(page.getByText('강함')).toBeVisible();
  });

  test('회원가입 API 호출이 성공한다', async ({ page }) => {
    const id = uid();
    await page.goto('/register');
    await page.getByRole('textbox', { name: '닉네임' }).fill(`e2e${id}`);
    await page.getByRole('textbox', { name: '이메일 주소' }).fill(`e2e-${id}@test.com`);
    await page.getByRole('textbox', { name: '비밀번호' }).fill('Test1234!');
    await page.getByRole('button', { name: '회원가입' }).click();

    // 가입 성공 → 페이지 이동 시도 (register 페이지를 벗어남)
    await page.waitForURL((url) => !url.pathname.endsWith('/register'), { timeout: 10_000 });
  });

  test('로그인 링크가 존재한다', async ({ page }) => {
    await page.goto('/register');
    await page.getByRole('link', { name: '로그인' }).click();
    await page.waitForURL(/login/);
  });
});

test.describe('로그인 플로우', () => {
  let testEmail: string;

  test.beforeAll(async () => {
    const id = uid();
    testEmail = `login-${id}@test.com`;
    await fetch(`${API_BASE}/api/v1/auth/register`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email: testEmail, password: 'Test1234!', nickname: `lg${id}` }),
    });
  });

  test('폼이 정상 렌더링된다', async ({ page }) => {
    await page.goto('/login');
    await expect(page.getByRole('heading', { name: '로그인' })).toBeVisible();
    await expect(page.getByRole('textbox', { name: '이메일 주소' })).toBeVisible();
    await expect(page.getByRole('textbox', { name: '비밀번호' })).toBeVisible();
    await expect(page.getByRole('button', { name: '로그인', exact: true })).toBeVisible();
  });

  test('유효한 자격 증명으로 로그인 API 호출 성공', async ({ page }) => {
    // 브라우저 UI가 아닌 API 수준에서 로그인 성공 검증
    await page.goto('/login');
    const status = await page.evaluate(
      async (email) => {
        const res = await fetch('/api/v1/auth/login', {
          method: 'POST',
          credentials: 'include',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ email, password: 'Test1234!' }),
        });
        return res.status;
      },
      testEmail,
    );
    expect(status).toBe(200);
  });

  test('잘못된 비밀번호로 로그인 실패', async ({ page }) => {
    await page.goto('/login');
    await page.getByRole('textbox', { name: '이메일 주소' }).fill(testEmail);
    await page.getByRole('textbox', { name: '비밀번호' }).fill('WrongPass1!');
    await page.getByRole('button', { name: '로그인', exact: true }).click();

    await page.waitForTimeout(2_000);
    expect(page.url()).toContain('/login');
  });

  test('회원가입 링크가 존재한다', async ({ page }) => {
    await page.goto('/login');
    await page.getByRole('link', { name: '회원가입' }).click();
    await page.waitForURL(/register/);
  });
});

test.describe('접근 제어', () => {
  test('미인증 시 대시보드 접근 → 로그인 리다이렉트', async ({ page }) => {
    await page.goto('/dashboard/skills');
    await page.waitForURL(/login/, { timeout: 10_000 });
  });

  test('미인증 시 프로필 접근 → 로그인 리다이렉트', async ({ page }) => {
    await page.goto('/profile');
    await page.waitForURL(/login/, { timeout: 10_000 });
  });

  test('마켓플레이스는 미인증 접근 가능', async ({ page }) => {
    await page.goto('/marketplace');
    await page.waitForTimeout(2_000);
    expect(page.url()).toContain('/marketplace');
  });
});

