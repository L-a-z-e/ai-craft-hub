import { describe, expect, it } from 'vitest';

describe('LandingPage', () => {
  it('랜딩 페이지 모듈이 존재한다', async () => {
    const mod = await import('../page');
    expect(mod.default).toBeDefined();
  });
});
