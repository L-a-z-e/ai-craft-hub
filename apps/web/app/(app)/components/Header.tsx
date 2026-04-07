'use client'

import { useState, useRef, useEffect } from 'react'
import { useRouter } from 'next/navigation'
import type { Notification } from '@aicrafthub/shared'
import { authApi } from '@/lib/auth'
import { NotificationBell } from './NotificationBell'
import { NotificationPanel } from './NotificationPanel'

interface HeaderProps {
  onMenuToggle: () => void
  nickname?: string
  tier?: string
  unreadCount?: number
  notifications?: Notification[]
  onMarkAsRead?: (id: string) => void
  onMarkAllAsRead?: () => void
}

export function Header({ onMenuToggle, nickname, tier, unreadCount = 0, notifications = [], onMarkAsRead, onMarkAllAsRead }: HeaderProps) {
  const [menuOpen, setMenuOpen] = useState(false)
  const [notificationOpen, setNotificationOpen] = useState(false)
  const menuRef = useRef<HTMLDivElement>(null)
  const router = useRouter()

  useEffect(() => {
    function handleClickOutside(e: MouseEvent) {
      if (menuRef.current && !menuRef.current.contains(e.target as Node)) {
        setMenuOpen(false)
      }
    }
    document.addEventListener('mousedown', handleClickOutside)
    return () => document.removeEventListener('mousedown', handleClickOutside)
  }, [])

  async function handleLogout() {
    await authApi.logout().catch(() => { console.warn('로그아웃 API 실패 — 세션 쿠키가 남아있을 수 있습니다') })
    router.push('/login')
  }

  return (
    <header className="h-14 bg-surface-container-low flex items-center justify-between px-4 shrink-0">
      {/* 왼쪽: 햄버거 + 검색 */}
      <div className="flex items-center gap-3">
        <button
          onClick={onMenuToggle}
          className="p-1.5 rounded-md hover:bg-surface-container-high text-on-surface-variant transition"
          aria-label="메뉴 토글"
        >
          <svg width="20" height="20" viewBox="0 0 20 20" fill="none">
            <path d="M3 5h14M3 10h14M3 15h14" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" />
          </svg>
        </button>
        <div className="hidden sm:flex items-center gap-2 bg-surface-container-lowest rounded-lg px-3 py-1.5">
          <svg width="16" height="16" viewBox="0 0 16 16" fill="none" className="text-outline">
            <circle cx="7" cy="7" r="5" stroke="currentColor" strokeWidth="1.5" />
            <path d="M11 11l3 3" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" />
          </svg>
          <input
            type="text"
            placeholder="검색..."
            className="bg-transparent text-sm text-on-surface placeholder:text-outline w-48 focus:outline-none"
          />
        </div>
      </div>

      {/* 오른쪽: 알림 + 사용자 메뉴 */}
      <div className="flex items-center gap-2">
        {/* 알림 */}
        <div className="relative">
          <NotificationBell
            unreadCount={unreadCount}
            onClick={() => setNotificationOpen(!notificationOpen)}
          />
          <NotificationPanel
            isOpen={notificationOpen}
            onClose={() => setNotificationOpen(false)}
            realtimeNotifications={notifications}
            onMarkAsRead={onMarkAsRead ?? (() => {})}
            onMarkAllAsRead={onMarkAllAsRead ?? (() => {})}
          />
        </div>

        {/* 사용자 메뉴 */}
        <div className="relative" ref={menuRef}>
        <button
          onClick={() => setMenuOpen(!menuOpen)}
          className="flex items-center gap-2 px-2 py-1 rounded-lg hover:bg-surface-container-high transition"
        >
          <div className="w-8 h-8 rounded-full bg-primary-container/30 flex items-center justify-center text-primary text-sm font-semibold">
            {nickname?.charAt(0)?.toUpperCase() || '?'}
          </div>
          <span className="hidden sm:block text-sm text-on-surface">{nickname || '사용자'}</span>
            {tier === 'PRO' && (
              <span className="hidden sm:inline-flex px-1.5 py-0.5 text-[10px] font-bold bg-secondary/20 text-secondary rounded">
                PRO
              </span>
            )}
        </button>

        {menuOpen && (
          <div className="absolute right-0 top-full mt-1 w-48 py-1 bg-surface-container-highest rounded-xl shadow-xl shadow-black/30 backdrop-blur-xl z-50">
            <button
              onClick={() => { setMenuOpen(false); router.push('/profile') }}
              className="w-full px-4 py-2 text-left text-sm text-on-surface hover:bg-surface-container-high transition"
            >
              프로필
            </button>
            <button
              onClick={() => { setMenuOpen(false); router.push('/settings') }}
              className="w-full px-4 py-2 text-left text-sm text-on-surface hover:bg-surface-container-high transition"
            >
              설정
            </button>
            <div className="my-1 border-t border-outline-variant/15" />
            <button
              onClick={handleLogout}
              className="w-full px-4 py-2 text-left text-sm text-error hover:bg-error/10 transition"
            >
              로그아웃
            </button>
          </div>
        )}
      </div>
      </div>
    </header>
  )
}
