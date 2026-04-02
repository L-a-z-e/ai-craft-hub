import http from 'k6/http';
import { check, sleep } from 'k6';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';

export const options = {
  vus: 50,
  duration: '2m',
  thresholds: {
    http_req_duration: ['p(95)<200'],
  },
};

const KEYWORDS = ['AI', 'prompt', 'coding', 'writing', 'marketing', 'data'];
const SORT_OPTIONS = ['createdAt,desc', 'averageRating,desc', 'downloadCount,desc'];

export default function () {
  const keyword = KEYWORDS[Math.floor(Math.random() * KEYWORDS.length)];
  const sort = SORT_OPTIONS[Math.floor(Math.random() * SORT_OPTIONS.length)];
  const page = Math.floor(Math.random() * 5);

  const res = http.get(
    `${BASE_URL}/api/v1/market/skills?keyword=${keyword}&page=${page}&size=20&sort=${sort}`,
  );

  check(res, {
    'status is 200': (r) => r.status === 200,
    'response has items': (r) => {
      const body = r.json();
      return body.data && Array.isArray(body.data.items);
    },
  });

  sleep(Math.random() * 2 + 0.5);
}
