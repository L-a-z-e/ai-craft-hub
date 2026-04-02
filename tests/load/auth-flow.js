import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
  stages: [
    { duration: '30s', target: 10 },
    { duration: '1m', target: 20 },
    { duration: '30s', target: 0 },
  ],
  thresholds: {
    http_req_duration: ['p(95)<300'],
    http_req_failed: ['rate<0.01'],
  },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';

export default function () {
  // k6는 VU별 쿠키 jar를 자동 관리 — Set-Cookie 응답을 자동 저장하고 후속 요청에 전송
  const loginRes = http.post(`${BASE_URL}/api/v1/auth/login`, JSON.stringify({
    email: 'e2e-test@aicrafthub.com',
    password: 'TestPass123!',
  }), { headers: { 'Content-Type': 'application/json' } });

  check(loginRes, { 'login status 200': (r) => r.status === 200 });
  sleep(1);

  // 쿠키가 자동으로 전송됨 (수동 Cookie 헤더 불필요)
  const profileRes = http.get(`${BASE_URL}/api/v1/users/me`);
  check(profileRes, { 'profile status 200': (r) => r.status === 200 });
  sleep(1);
}
