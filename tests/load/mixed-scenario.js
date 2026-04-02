import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
  stages: [
    { duration: '1m', target: 25 },
    { duration: '3m', target: 50 },
    { duration: '1m', target: 0 },
  ],
  thresholds: {
    http_req_duration: ['p(95)<300'],
    http_req_failed: ['rate<0.02'],
  },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';

function searchSkills() {
  const queries = ['code', 'review', 'ai', 'prompt', 'tool'];
  const q = queries[Math.floor(Math.random() * queries.length)];
  const res = http.get(`${BASE_URL}/api/v1/market/skills?q=${q}&size=12`);
  check(res, { 'search 200': (r) => r.status === 200 });
}

function viewDetail() {
  const ids = [
    'b0000000-0000-0000-0001-000000000001',
    'b0000000-0000-0000-0002-000000000001',
    'b0000000-0000-0000-0003-000000000001',
    'b0000000-0000-0000-0004-000000000001',
    'b0000000-0000-0000-0005-000000000001',
  ];
  const id = ids[Math.floor(Math.random() * ids.length)];
  const res = http.get(`${BASE_URL}/api/v1/market/skills/${id}`);
  check(res, { 'detail 200': (r) => r.status === 200 });
}

function viewReviews() {
  const id = 'b0000000-0000-0000-0001-000000000001';
  const res = http.get(`${BASE_URL}/api/v1/skills/${id}/reviews?page=0&size=10`);
  check(res, { 'reviews 200': (r) => r.status === 200 });
}

function getCategories() {
  const res = http.get(`${BASE_URL}/api/v1/categories`);
  check(res, { 'categories 200': (r) => r.status === 200 });
}

export default function () {
  const rand = Math.random();
  if (rand < 0.40) searchSkills();
  else if (rand < 0.65) viewDetail();
  else if (rand < 0.80) getCategories();
  else viewReviews();
  sleep(Math.random() * 2 + 0.5);
}
