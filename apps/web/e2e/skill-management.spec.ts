import { expect, test, type BrowserContext, type Page } from '@playwright/test';

const WEB_BASE = 'http://localhost:3100';

const TEST_USER = {
  email: 'e2e-test@aicrafthub.com',
  password: 'TestPass123!',
};

// 테스트 직렬 실행 — auth rate limit (10/60s) 초과 방지
test.describe.configure({ mode: 'serial' });

function uid(): string {
  return `${Date.now()}${Math.random().toString(36).slice(2, 6)}`;
}

async function login(ctx: BrowserContext): Promise<void> {
  const res = await ctx.request.post(`${WEB_BASE}/api/v1/auth/login`, {
    data: { email: TEST_USER.email, password: TEST_USER.password },
    headers: { 'Content-Type': 'application/json' },
  });
  if (!res.ok()) {
    throw new Error(`login failed: ${res.status()} ${await res.text()}`);
  }

  const cookies = await ctx.cookies();
  if (cookies.length === 0) {
    throw new Error('login succeeded but no cookies were set');
  }
  await ctx.clearCookies();
  await ctx.addCookies(
    cookies.map((c) => ({ ...c, path: '/', domain: 'localhost' })),
  );
}

async function createSkill(ctx: BrowserContext, title: string): Promise<string> {
  const res = await ctx.request.post(`${WEB_BASE}/api/v1/skills`, {
    data: {
      title,
      description: 'E2E 테스트 스킬',
      license: 'FREE_OPEN',
      tags: ['e2e-test'],
    },
    headers: { 'Content-Type': 'application/json' },
  });
  if (!res.ok()) {
    throw new Error(`skill create failed: ${res.status()} ${await res.text()}`);
  }
  const body = await res.json();
  return (body.data?.id ?? body.id) as string;
}

async function addPrompt(ctx: BrowserContext, skillId: string): Promise<void> {
  const res = await ctx.request.post(
    `${WEB_BASE}/api/v1/skills/${skillId}/components`,
    {
      data: { type: 'PROMPT', content: 'E2E 테스트 프롬프트', orderIndex: 0 },
      headers: { 'Content-Type': 'application/json' },
    },
  );
  if (!res.ok()) {
    throw new Error(`add component failed: ${res.status()} ${await res.text()}`);
  }
}

async function publish(ctx: BrowserContext, skillId: string): Promise<void> {
  const res = await ctx.request.post(
    `${WEB_BASE}/api/v1/skills/${skillId}/publish`,
  );
  if (!res.ok()) {
    throw new Error(`publish failed: ${res.status()} ${await res.text()}`);
  }
}

// ---------------------------------------------------------------------------
// 메인 유저 테스트 (로그인 1회)
// ---------------------------------------------------------------------------
test.describe('스킬 관리', () => {
  let page: Page;

  test.beforeAll(async ({ browser }) => {
    const ctx = await browser.newContext();
    await login(ctx);
    page = await ctx.newPage();
  });

  test.afterAll(async () => {
    await page?.context().close();
  });

  test('1. 스킬 목록 — "내 스킬" 제목과 상태 탭 표시', async () => {
    await page.goto('/dashboard/skills');

    await expect(
      page.getByRole('heading', { name: '내 스킬' }),
    ).toBeVisible({ timeout: 15_000 });
    await expect(page.getByRole('tab', { name: '전체' })).toBeVisible();
    await expect(page.getByRole('tab', { name: '초안' })).toBeVisible();
    await expect(page.getByRole('tab', { name: '게시됨' })).toBeVisible();
    await expect(page.getByRole('tab', { name: '보관됨' })).toBeVisible();
  });

  test('2. 스킬 생성 — 템플릿 모달 → Blank → 에디터 로드', async () => {
    await page.goto('/dashboard/skills');
    await expect(
      page.getByRole('button', { name: /새 스킬 만들기/i }),
    ).toBeVisible({ timeout: 10_000 });

    await page.getByRole('button', { name: /새 스킬 만들기/i }).click();
    await expect(page.getByText('템플릿 선택')).toBeVisible({
      timeout: 10_000,
    });

    await page.getByRole('button', { name: /Blank/i }).click();

    await page.waitForURL(/\/dashboard\/skills\/.+\/edit/, {
      timeout: 20_000,
    });
    await expect(page.getByRole('button', { name: /저장/i })).toBeVisible({
      timeout: 10_000,
    });
  });

  test('3. 스킬 편집 — 저장 버튼 클릭 → "저장됨" 표시', async () => {
    const skillId = await createSkill(page.context(), `편집테스트-${uid()}`);
    await page.goto(`/dashboard/skills/${skillId}/edit`);

    await expect(page.getByRole('button', { name: /저장/i })).toBeVisible({
      timeout: 15_000,
    });

    // 메타데이터 패널의 제목 입력
    const titleInput = page.getByLabel('제목');
    if (await titleInput.isVisible().catch(() => false)) {
      await titleInput.fill(`수정됨-${uid()}`);
    }

    await page.getByRole('button', { name: /저장/i }).click();
    await expect(page.getByText(/저장됨/)).toBeVisible({ timeout: 10_000 });
  });

  test('4. 스킬 발행 — 상세에서 게시 → "게시됨" 배지', async () => {
    const skillId = await createSkill(page.context(), `발행테스트-${uid()}`);
    await addPrompt(page.context(), skillId);

    await page.goto(`/dashboard/skills/${skillId}`);

    const publishBtn = page.getByRole('button', { name: '게시', exact: true });
    await expect(publishBtn).toBeVisible({ timeout: 15_000 });
    await publishBtn.click();

    await expect(page.getByText('게시됨')).toBeVisible({ timeout: 10_000 });
  });

  test('5. 스킬 보관 — 게시된 스킬 보관 → "보관됨" 배지', async () => {
    const skillId = await createSkill(page.context(), `보관테스트-${uid()}`);
    await addPrompt(page.context(), skillId);
    await publish(page.context(), skillId);

    await page.goto(`/dashboard/skills/${skillId}`);
    await expect(page.getByText('게시됨')).toBeVisible({ timeout: 15_000 });

    await page.getByRole('button', { name: '보관', exact: true }).click();
    await expect(page.getByText('보관됨')).toBeVisible({ timeout: 10_000 });
  });

  test('6. 버전 관리 — 버전 이력 페이지 로드', async () => {
    const skillId = await createSkill(page.context(), `버전테스트-${uid()}`);
    await page.goto(`/dashboard/skills/${skillId}`);

    const btn = page.getByRole('button', { name: '버전 이력' });
    await expect(btn).toBeVisible({ timeout: 15_000 });
    await btn.click();

    await page.waitForURL(`**/dashboard/skills/${skillId}/versions`, {
      timeout: 10_000,
    });
    await expect(
      page.getByRole('heading', { name: '버전 이력' }),
    ).toBeVisible();
  });

  test('7. Import — 텍스트 입력 후 스킬 만들기 → 에디터 이동', async () => {
    await page.goto('/dashboard/skills/import');

    await expect(
      page.getByRole('heading', { name: /SKILL\.md 가져오기/i }),
    ).toBeVisible({ timeout: 10_000 });

    const skillMdContent = [
      '---',
      `name: 임포트테스트-${uid()}`,
      'description: E2E Import 테스트',
      'version: "1.0.0"',
      'license: FREE_OPEN',
      'tags:',
      '  - test',
      '---',
      '',
      '## PROMPT',
      '테스트 프롬프트입니다.',
    ].join('\n');

    await page.getByLabel('SKILL.md 내용').fill(skillMdContent);

    const importBtn = page.getByRole('button', { name: '스킬 만들기' });
    await expect(importBtn).toBeEnabled();
    await importBtn.click();

    await page.waitForURL(/\/dashboard\/skills\/.+\/edit/, {
      timeout: 15_000,
    });
  });

  test('8. beforeunload — 에디터 수정 시 "저장하지 않은 변경사항" 표시', async () => {
    const skillId = await createSkill(page.context(), `이탈경고-${uid()}`);
    await page.goto(`/dashboard/skills/${skillId}/edit`);

    await expect(page.getByRole('button', { name: /저장/i })).toBeVisible({
      timeout: 15_000,
    });

    // CodeMirror 에디터에 입력
    const editorArea = page.locator('.cm-content').first();
    if (await editorArea.isVisible().catch(() => false)) {
      await editorArea.click();
      await page.keyboard.type('beforeunload 테스트');

      await expect(page.getByText('저장하지 않은 변경사항')).toBeVisible({
        timeout: 10_000,
      });
    }
  });
});

// ---------------------------------------------------------------------------
// 빈 상태 (별도 계정 필요)
// ---------------------------------------------------------------------------
test.describe('빈 상태', () => {
  test('신규 계정에서 빈 상태 메시지와 CTA 버튼 표시', async ({ browser }) => {
    const id = uid();
    const newEmail = `empty-${id}@test.com`;
    const ctx = await browser.newContext();

    // 신규 계정 등록
    const registerRes = await ctx.request.post(
      `${WEB_BASE}/api/v1/auth/register`,
      {
        data: {
          email: newEmail,
          password: 'Test1234!',
          nickname: `emp${id.slice(-6)}`,
        },
        headers: { 'Content-Type': 'application/json' },
      },
    );
    if (!registerRes.ok()) {
      throw new Error(
        `register failed: ${registerRes.status()} ${await registerRes.text()}`,
      );
    }

    // 로그인 + 쿠키 재설정
    const loginRes = await ctx.request.post(`${WEB_BASE}/api/v1/auth/login`, {
      data: { email: newEmail, password: 'Test1234!' },
      headers: { 'Content-Type': 'application/json' },
    });
    if (!loginRes.ok()) {
      throw new Error(
        `login failed: ${loginRes.status()} ${await loginRes.text()}`,
      );
    }
    const cookies = await ctx.cookies();
    await ctx.clearCookies();
    await ctx.addCookies(
      cookies.map((c) => ({ ...c, path: '/', domain: 'localhost' })),
    );

    const page = await ctx.newPage();
    await page.goto('/dashboard/skills');
    await expect(page.getByText('아직 스킬이 없습니다')).toBeVisible({
      timeout: 15_000,
    });
    await expect(
      page.getByRole('button', { name: /첫 스킬 만들기/i }),
    ).toBeVisible();

    await ctx.close();
  });
});
