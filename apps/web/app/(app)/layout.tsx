'use client'

import { useState, useEffect, useRef } from 'react'
import { useRouter, usePathname } from 'next/navigation'
import { Sidebar } from './components/Sidebar'
import { Header } from './components/Header'
import { userApi } from '@/lib/auth'
import { ApiError } from '@/lib/api'
import type { UserProfile } from '@aicrafthub/shared'

export default function AppLayout({
  children,
}: {
  children: React.ReactNode
}) {
  const [sidebarCollapsed, setSidebarCollapsed] = useState(false)
  const [user, setUser] = useState<UserProfile | null>(null)
  const [error, setError] = useState<string | null>(null)
  const router = useRouter()
  const pathname = usePathname()
  const pathnameRef = useRef(pathname)
  pathnameRef.current = pathname

  useEffect(() => {
    userApi.getMyProfile().then(setUser).catch((err: unknown) => {
      if (err instanceof ApiError && (err.status === 401 || err.status === 403)) {
        // 마켓플레이스는 공개 페이지이므로 인증 실패 시 redirect 하지 않음
        if (!pathnameRef.current.startsWith('/marketplace')) {
          router.push('/login')
        }
      } else {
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
        />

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
