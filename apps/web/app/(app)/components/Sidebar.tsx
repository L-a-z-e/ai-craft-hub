'use client'

import Link from 'next/link'
import { usePathname } from 'next/navigation'
import { Logo } from '@/components/ui'

interface NavItem {
  label: string
  href: string
  icon: React.ReactNode
}

const mainNav: NavItem[] = [
  { label: 'Dashboard', href: '/dashboard', icon: <svg width="18" height="18" viewBox="0 0 18 18" fill="none" stroke="currentColor" strokeWidth="1.5"><rect x="2" y="2" width="6" height="6" rx="1" /><rect x="10" y="2" width="6" height="6" rx="1" /><rect x="2" y="10" width="6" height="6" rx="1" /><rect x="10" y="10" width="6" height="6" rx="1" /></svg> },
  { label: '내 스킬', href: '/dashboard/skills', icon: <svg width="18" height="18" viewBox="0 0 18 18" fill="none" stroke="currentColor" strokeWidth="1.5"><path d="M9 2L2 6v6l7 4 7-4V6L9 2z" /><path d="M2 6l7 4 7-4" /><path d="M9 10v8" /></svg> },
  { label: '마켓플레이스', href: '/marketplace', icon: <svg width="18" height="18" viewBox="0 0 18 18" fill="none" stroke="currentColor" strokeWidth="1.5"><circle cx="9" cy="9" r="7" /><path d="M6 9l2 2 4-4" /></svg> },
  { label: '피드', href: '/dashboard/feed', icon: <svg width="18" height="18" viewBox="0 0 18 18" fill="none" stroke="currentColor" strokeWidth="1.5"><path d="M3 3a1 1 0 011-1h10a1 1 0 011 1v3H3V3z" /><path d="M3 8h12v3H3V8z" /><path d="M3 13h12v3a1 1 0 01-1 1H4a1 1 0 01-1-1v-3z" /></svg> },
  { label: '구매 내역', href: '/dashboard/purchases', icon: <svg width="18" height="18" viewBox="0 0 18 18" fill="none" stroke="currentColor" strokeWidth="1.5"><rect x="3" y="5" width="12" height="10" rx="1.5" /><path d="M6 5V3.5a3 3 0 0 1 6 0V5" /></svg> },
  { label: '분석', href: '/dashboard/analytics', icon: <svg width="18" height="18" viewBox="0 0 18 18" fill="none" stroke="currentColor" strokeWidth="1.5"><path d="M3 15V9m4 6V6m4 9V3m4 12V8" /></svg> },
  { label: '정산', href: '/dashboard/settlements', icon: <svg width="18" height="18" viewBox="0 0 18 18" fill="none" stroke="currentColor" strokeWidth="1.5"><rect x="2" y="3" width="14" height="12" rx="2" /><path d="M2 7h14" /><path d="M6 11h2" /></svg> },
  { label: 'Craft Lab', href: '/lab', icon: <svg width="18" height="18" viewBox="0 0 18 18" fill="none" stroke="currentColor" strokeWidth="1.5"><path d="M7 2v5L4 14a1 1 0 001 1h8a1 1 0 001-1l-3-7V2" /><path d="M5 2h8" /><path d="M6 11h6" /></svg> },
]

const accountNav: NavItem[] = [
  { label: '구독 관리', href: '/dashboard/subscription', icon: <svg width="18" height="18" viewBox="0 0 18 18" fill="none" stroke="currentColor" strokeWidth="1.5"><path d="M9 2l2 4h4l-3.5 3 1.5 4.5L9 11l-4 2.5L6.5 9 3 6h4L9 2z" /></svg> },
  { label: '프로필', href: '/profile', icon: <svg width="18" height="18" viewBox="0 0 18 18" fill="none" stroke="currentColor" strokeWidth="1.5"><circle cx="9" cy="7" r="3" /><path d="M3 16c0-3.3 2.7-6 6-6s6 2.7 6 6" /></svg> },
  { label: '설정', href: '/settings', icon: <svg width="18" height="18" viewBox="0 0 18 18" fill="none" stroke="currentColor" strokeWidth="1.5"><circle cx="9" cy="9" r="2" /><path d="M9 2v2m0 10v2m-7-7h2m10 0h2m-2.5-4.5L13 5m-8 8l-1.5 1.5m0-9L5 5m8 8l1.5 1.5" /></svg> },
]

export function Sidebar({ collapsed, onToggle }: { collapsed: boolean; onToggle: () => void }) {
  const pathname = usePathname()

  return (
    <>
      {/* 모바일 오버레이 */}
      {!collapsed && (
        <div
          className="fixed inset-0 bg-black/50 z-40 lg:hidden"
          onClick={onToggle}
        />
      )}

      <aside
        className={`fixed top-0 left-0 z-50 h-screen bg-surface-container-low flex flex-col transition-all duration-300 ${
          collapsed ? '-translate-x-full lg:translate-x-0 lg:w-16' : 'w-64'
        }`}
      >
        {/* 로고 */}
        <div className="h-14 flex items-center px-4 shrink-0">
          {collapsed ? (
            <span className="text-primary font-bold text-lg hidden lg:block mx-auto">A</span>
          ) : (
            <Logo size="sm" />
          )}
        </div>

        {/* 네비게이션 */}
        <nav className="flex-1 px-2 py-4 space-y-1 overflow-y-auto">
          {mainNav.map((item) => (
            <NavLink
              key={item.href}
              item={item}
              active={pathname === item.href}
              collapsed={collapsed}
            />
          ))}

          <div className="pt-4 pb-1 px-3">
            {!collapsed && (
              <span className="text-[10px] font-mono text-on-surface-variant/40 uppercase tracking-wider">
                계정
              </span>
            )}
          </div>

          {accountNav.map((item) => (
            <NavLink
              key={item.href}
              item={item}
              active={pathname === item.href}
              collapsed={collapsed}
            />
          ))}
        </nav>

        {/* 하단 CTA */}
        {!collapsed && (
          <div className="p-4">
            <Link
              href="/dashboard/skills?create=true"
              className="w-full flex items-center justify-center gap-2 px-4 py-2.5 bg-gradient-to-br from-primary to-primary-container text-on-primary font-semibold rounded-lg text-sm hover:brightness-110 transition"
            >
              + 새 스킬
            </Link>
          </div>
        )}
      </aside>
    </>
  )
}

function NavLink({
  item,
  active,
  collapsed,
}: {
  item: NavItem
  active: boolean
  collapsed: boolean
}) {
  return (
    <Link
      href={item.href}
      className={`flex items-center gap-3 px-3 py-2 rounded-lg text-sm transition-colors ${
        active
          ? 'bg-primary-container/15 text-primary'
          : 'text-on-surface-variant hover:bg-surface-container-high'
      } ${collapsed ? 'justify-center' : ''}`}
      title={collapsed ? item.label : undefined}
    >
      <span className="shrink-0">{item.icon}</span>
      {!collapsed && <span>{item.label}</span>}
    </Link>
  )
}
