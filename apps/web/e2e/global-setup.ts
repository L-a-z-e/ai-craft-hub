const API_BASE = process.env.API_BASE_URL ?? 'http://localhost:8080';

const TEST_USER = {
  email: 'e2e-test@aicrafthub.com',
  password: 'TestPass123!',
  nickname: 'E2E Tester',
};

async function globalSetup() {
  try {
    const response = await fetch(`${API_BASE}/api/v1/auth/register`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(TEST_USER),
    });

    if (response.ok) {
      console.log('[global-setup] 테스트 유저 생성 완료');
    } else {
      const body = await response.text();
      console.log(`[global-setup] 테스트 유저 생성 스킵 (${response.status}): ${body}`);
    }
  } catch (error) {
    console.log('[global-setup] API 서버 미응답 - 테스트 유저 생성 스킵:', error);
  }
}

export default globalSetup;
