import Link from 'next/link'
import { serverFetch } from '@/lib/server-api'
import type { MarketSkill, PageResponse } from '@aicrafthub/shared'

export const revalidate = 3600

export default async function LandingPage() {
  const result = await serverFetch<PageResponse<MarketSkill>>(
    '/api/v1/market/skills?sort=popular&size=6',
    3600,
  )
  const skills = result?.items ?? []

  return (
    <div className="min-h-screen">
      {/* 네비게이션 */}
      <nav className="fixed top-0 left-0 right-0 z-50 bg-surface/80 backdrop-blur-lg border-b border-outline-variant/20">
        <div className="max-w-6xl mx-auto px-6 h-16 flex items-center justify-between">
          <Link href="/" className="text-xl font-bold text-primary">
            AI Craft Hub
          </Link>
          <div className="flex items-center gap-4">
            <Link href="/marketplace" className="text-sm text-on-surface-variant hover:text-on-surface transition-colors">
              마켓플레이스
            </Link>
            <Link href="/login" className="text-sm text-on-surface-variant hover:text-on-surface transition-colors">
              로그인
            </Link>
            <Link
              href="/register"
              className="text-sm px-4 py-2 rounded-lg bg-primary-container text-on-primary-container font-medium hover:brightness-110 transition-all"
            >
              시작하기
            </Link>
          </div>
        </div>
      </nav>

      {/* Hero */}
      <section className="pt-32 pb-20 px-6">
        <div className="max-w-4xl mx-auto text-center">
          <h1 className="text-4xl md:text-6xl font-bold text-on-surface leading-tight">
            도메인 전문가를 위한
            <br />
            <span className="bg-gradient-to-r from-primary-container to-secondary bg-clip-text text-transparent">
              AI 스킬 마켓플레이스
            </span>
          </h1>
          <p className="mt-6 text-lg text-on-surface-variant max-w-2xl mx-auto">
            검증된 AI 활용 체계를 구축하고, 공유하고, 발견하세요.
            프롬프트 엔지니어링부터 워크플로우 자동화까지.
          </p>
          <div className="mt-10 flex items-center justify-center gap-4">
            <Link
              href="/register"
              className="px-8 py-3 rounded-lg bg-gradient-to-r from-primary-container to-primary text-on-primary-container font-semibold text-base hover:brightness-110 transition-all"
            >
              무료로 시작하기
            </Link>
            <Link
              href="/marketplace"
              className="px-8 py-3 rounded-lg border border-outline-variant text-on-surface font-medium text-base hover:bg-surface-container transition-all"
            >
              스킬 둘러보기
            </Link>
          </div>
        </div>
      </section>

      {/* Features */}
      <section className="py-20 px-6 bg-surface-container-low">
        <div className="max-w-6xl mx-auto">
          <h2 className="text-2xl md:text-3xl font-bold text-center text-on-surface mb-12">
            AI 활용의 새로운 기준
          </h2>
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
            <FeatureCard
              icon="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253"
              title="스킬 빌더"
              description="SKILL.md 형식으로 AI 활용 체계를 구조화하세요. 프롬프트, 컨텍스트, 도구를 체계적으로 관리합니다."
            />
            <FeatureCard
              icon="M9.663 17h4.673M12 3v1m6.364 1.636l-.707.707M21 12h-1M4 12H3m3.343-5.657l-.707-.707m2.828 9.9a5 5 0 117.072 0l-.548.547A3.374 3.374 0 0014 18.469V19a2 2 0 11-4 0v-.531c0-.895-.356-1.754-.988-2.386l-.548-.547z"
              title="AI 품질 분석"
              description="Claude AI가 스킬의 구조, 명확성, 재사용성을 자동 분석하고 개선 제안을 제공합니다."
            />
            <FeatureCard
              icon="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"
              title="마켓플레이스"
              description="검증된 스킬을 검색하고 발견하세요. 카테고리, 태그, AI 유사도 기반 추천을 지원합니다."
            />
            <FeatureCard
              icon="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z"
              title="커뮤니티"
              description="리뷰와 평점으로 스킬의 가치를 검증하세요. 도메인 전문가들의 집단 지성을 활용합니다."
            />
          </div>
        </div>
      </section>

      {/* Showcase */}
      {skills.length > 0 && (
        <section className="py-20 px-6">
          <div className="max-w-6xl mx-auto">
            <h2 className="text-2xl md:text-3xl font-bold text-center text-on-surface mb-4">
              인기 스킬
            </h2>
            <p className="text-center text-on-surface-variant mb-12">
              커뮤니티에서 가장 많이 활용되는 스킬을 확인하세요
            </p>
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
              {skills.map((skill) => (
                <Link
                  key={skill.id}
                  href={`/marketplace/${skill.id}`}
                  className="block rounded-xl border border-outline-variant/40 bg-surface-container p-5 hover:border-primary-container/60 hover:bg-surface-container-high transition-all"
                >
                  <h3 className="font-semibold text-on-surface truncate">{skill.title}</h3>
                  <p className="mt-1 text-sm text-on-surface-variant line-clamp-2">{skill.description}</p>
                  <div className="mt-3 flex items-center justify-between text-xs text-on-surface-variant">
                    <span>{skill.categoryName ?? '미분류'}</span>
                    <div className="flex items-center gap-2">
                      <span>{'★'.repeat(Math.min(Math.max(Math.round(skill.avgRating), 0), 5))}{' '}{skill.avgRating.toFixed(1)}</span>
                      <span>{skill.downloadCount.toLocaleString()} 다운로드</span>
                    </div>
                  </div>
                </Link>
              ))}
            </div>
            <div className="mt-10 text-center">
              <Link
                href="/marketplace"
                className="inline-block px-6 py-3 rounded-lg border border-outline-variant text-on-surface font-medium hover:bg-surface-container transition-all"
              >
                전체 스킬 둘러보기 →
              </Link>
            </div>
          </div>
        </section>
      )}

      {/* CTA */}
      <section className="py-20 px-6 bg-gradient-to-b from-surface-container-low to-surface">
        <div className="max-w-3xl mx-auto text-center">
          <h2 className="text-2xl md:text-3xl font-bold text-on-surface">
            지금 시작하세요
          </h2>
          <p className="mt-4 text-on-surface-variant">
            무료로 가입하고 AI 활용 체계를 구축해보세요.
            수천 명의 도메인 전문가와 함께합니다.
          </p>
          <Link
            href="/register"
            className="mt-8 inline-block px-8 py-3 rounded-lg bg-gradient-to-r from-primary-container to-primary text-on-primary-container font-semibold hover:brightness-110 transition-all"
          >
            무료로 시작하기
          </Link>
        </div>
      </section>

      {/* Footer */}
      <footer className="py-8 px-6 border-t border-outline-variant/20">
        <div className="max-w-6xl mx-auto flex items-center justify-between text-xs text-on-surface-variant">
          <span>&copy; 2026 AI Craft Hub</span>
          <div className="flex items-center gap-4">
            <Link href="/marketplace" className="hover:text-on-surface">마켓플레이스</Link>
          </div>
        </div>
      </footer>
    </div>
  )
}

function FeatureCard({ icon, title, description }: { icon: string; title: string; description: string }) {
  return (
    <div className="rounded-xl border border-outline-variant/30 bg-surface-container p-6 hover:border-primary-container/40 transition-colors">
      <div className="w-10 h-10 rounded-lg bg-primary-container/20 flex items-center justify-center mb-4">
        <svg className="w-5 h-5 text-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24" strokeWidth={1.5}>
          <path strokeLinecap="round" strokeLinejoin="round" d={icon} />
        </svg>
      </div>
      <h3 className="font-semibold text-on-surface">{title}</h3>
      <p className="mt-2 text-sm text-on-surface-variant leading-relaxed">{description}</p>
    </div>
  )
}
