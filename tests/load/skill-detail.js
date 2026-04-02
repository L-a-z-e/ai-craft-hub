import http from 'k6/http';
import { check, sleep } from 'k6';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';

export const options = {
  vus: 50,
  duration: '2m',
  thresholds: {
    http_req_duration: ['p(95)<100'],
  },
};

// 시드 데이터에 존재하는 스킬 ID 목록 (환경에 맞게 조정)
const SKILL_IDS = (__ENV.SKILL_IDS || '').split(',').filter(Boolean);

export function setup() {
  // 스킬 ID가 환경변수로 전달되지 않으면 마켓에서 조회
  if (SKILL_IDS.length > 0) {
    return { skillIds: SKILL_IDS };
  }

  const res = http.get(`${BASE_URL}/api/v1/market/skills?page=0&size=50`);
  if (res.status !== 200) {
    console.error('스킬 목록 조회 실패 - 시드 데이터를 확인하세요');
    return { skillIds: [] };
  }

  const body = res.json();
  const ids = (body.data?.items || []).map((item) => item.id);
  console.log(`${ids.length}개 스킬 ID 수집 완료`);
  return { skillIds: ids };
}

export default function (data) {
  if (data.skillIds.length === 0) {
    console.warn('테스트할 스킬 ID가 없습니다');
    sleep(1);
    return;
  }

  const skillId = data.skillIds[Math.floor(Math.random() * data.skillIds.length)];
  const res = http.get(`${BASE_URL}/api/v1/market/skills/${skillId}`);

  check(res, {
    'status is 200': (r) => r.status === 200,
    'response has skill data': (r) => {
      const body = r.json();
      return body.data && body.data.id;
    },
  });

  sleep(Math.random() * 1.5 + 0.3);
}
