'use client'

import { useState, useEffect } from 'react'
import { followApi } from '@/lib/community'

interface FollowButtonProps {
  creatorId: string
  currentUserId: string | null
}

export function FollowButton({ creatorId, currentUserId }: FollowButtonProps) {
  const [isFollowing, setIsFollowing] = useState(false)
  const [followerCount, setFollowerCount] = useState(0)
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    if (!currentUserId || currentUserId === creatorId) return
    followApi.getStatus(creatorId).then((status) => {
      setIsFollowing(status.isFollowing)
      setFollowerCount(status.followerCount)
    }).catch(() => {})
  }, [creatorId, currentUserId])

  if (!currentUserId || currentUserId === creatorId) return null

  async function handleToggle() {
    const prevFollowing = isFollowing
    const prevCount = followerCount
    setLoading(true)

    // optimistic update
    setIsFollowing(!prevFollowing)
    setFollowerCount(prevFollowing ? Math.max(0, prevCount - 1) : prevCount + 1)

    try {
      if (prevFollowing) {
        await followApi.unfollow(creatorId)
      } else {
        await followApi.follow(creatorId)
      }
    } catch {
      // 실패 시 rollback
      setIsFollowing(prevFollowing)
      setFollowerCount(prevCount)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="flex items-center gap-2">
      <button
        onClick={handleToggle}
        disabled={loading}
        className={`px-3 py-1.5 rounded-lg text-xs font-medium transition-colors ${
          isFollowing
            ? 'bg-surface-container-high text-on-surface-variant hover:bg-error-container hover:text-on-error-container'
            : 'bg-primary text-on-primary hover:brightness-110'
        } ${loading ? 'opacity-50' : ''}`}
      >
        {isFollowing ? '팔로잉' : '팔로우'}
      </button>
      <span className="text-xs text-on-surface-variant">
        팔로워 {followerCount}
      </span>
    </div>
  )
}
