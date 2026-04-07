'use client'

import { useState, useEffect, useRef } from 'react'
import { useRouter, usePathname } from 'next/navigation'
import { Sidebar } from './components/Sidebar'
import { Header } from './components/Header'
import { EmailVerificationBanner } from './components/EmailVerificationBanner'
import { userApi } from '@/lib/auth'
import { ApiError } from '@/lib/api'
import { useNotifications } from '@/lib/use-notifications'
import type { UserProfile } from '@aicrafthub/shared'

export default function AppLayout({
  children,
}: {
  children: React.ReactNode
}) {
  const [sidebarCollapsed, setSidebarCollapsed] = useState(false)
  const [user, setUser] = useState<UserProfile | null>(null)
  const [error, setError] = useState<string | null>(null)
  const { unreadCount, notifications, markAsRead, markAllAsRead } = useNotifications()
  const router = useRouter()
  const pathname = usePathname()
  const pathnameRef = useRef(pathname)

  useEffect(() => {
    pathnameRef.current = pathname
  }, [pathname])

  useEffect(() => {
    userApi.getMyProfile().then(setUser).catch((err: unknown) => {
      // 공개 페이지(마켓플레이스, 온보딩)는 인증 실패를 무시
      const isPublicPath = pathnameRef.current.startsWith('/marketplace') || pathnameRef.current.startsWith('/onboarding')
      if (err instanceof ApiError && (err.status === 401 || err.status === 403)) {
        if (!isPublicPath) {
          router.push('/login')
        }
      } else if (!isPublicPath) {
        setError(err instanceof ApiError ? err.message : '프로필을 불러올 수 없습니다')
      }
    })
  }, [router])

  return (
    <div className="min-h-screen bg-surface">
      <Sidebar
        collapsed={sidebarCollapsed}
        onToggle={() => setSidebarCollapsed(!sidebarCollapsed)}
      />

      <div
        className={`transition-all duration-300 ${
          sidebarCollapsed ? 'lg:ml-16' : 'lg:ml-64'
        }`}
      >
        <Header
          onMenuToggle={() => setSidebarCollapsed(!sidebarCollapsed)}
          nickname={user?.nickname}
          tier={user?.tier}
          unreadCount={unreadCount}
          notifications={notifications}
          onMarkAsRead={markAsRead}
          onMarkAllAsRead={markAllAsRead}
        />

        {user && <EmailVerificationBanner emailVerified={user.emailVerified ?? false} />}

        <main className="p-6">
          {error ? (
            <div className="rounded-lg bg-error/10 p-4 text-error text-sm">
              {error}
              <button
                onClick={() => window.location.reload()}
                className="ml-3 underline"
              >
                다시 시도
              </button>
            </div>
          ) : (
            children
          )}
        </main>
      </div>
    </div>
  )
}
