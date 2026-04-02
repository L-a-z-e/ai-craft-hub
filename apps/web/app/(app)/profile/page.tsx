'use client'

import { useState, useEffect, type FormEvent } from 'react'
import { Button, Input, Card } from '@/components/ui'
import { userApi } from '@/lib/auth'
import { ApiError } from '@/lib/api'
import type { UserProfile } from '@aicrafthub/shared'

const PROVIDER_LABELS: Record<string, string> = {
  EMAIL: '이메일',
  KAKAO: '카카오',
  GOOGLE: 'Google',
}

export default function ProfilePage() {
  const [profile, setProfile] = useState<UserProfile | null>(null)
  const [isEditing, setIsEditing] = useState(false)
  const [nickname, setNickname] = useState('')
  const [domainInput, setDomainInput] = useState('')
  const [domains, setDomains] = useState<string[]>([])
  const [error, setError] = useState('')
  const [isSaving, setIsSaving] = useState(false)

  useEffect(() => {
    userApi.getMyProfile()
      .then((p) => {
        setProfile(p)
        setNickname(p.nickname)
        setDomains(p.domains)
      })
      .catch((err: unknown) => {
        setError(err instanceof ApiError ? err.message : '프로필을 불러올 수 없습니다')
      })
  }, [])

  function handleAddDomain() {
    const trimmed = domainInput.trim()
    if (trimmed && !domains.includes(trimmed)) {
      setDomains([...domains, trimmed])
      setDomainInput('')
    }
  }

  function handleRemoveDomain(domain: string) {
    setDomains(domains.filter((d) => d !== domain))
  }

  async function handleSave(e: FormEvent) {
    e.preventDefault()
    setError('')
    setIsSaving(true)

    try {
      const updated = await userApi.updateProfile({ nickname, domains })
      setProfile(updated)
      setIsEditing(false)
    } catch (err) {
      if (err instanceof ApiError) {
        setError(err.message)
      } else {
        setError('프로필 수정 중 오류가 발생했습니다')
      }
    } finally {
      setIsSaving(false)
    }
  }

  if (!profile) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="animate-spin h-8 w-8 border-2 border-primary border-t-transparent rounded-full" />
      </div>
    )
  }

  return (
    <div className="max-w-2xl space-y-6">
      <h1 className="text-2xl font-bold">프로필</h1>

      {/* 프로필 카드 */}
      <Card variant="outlined" className="flex items-center gap-6">
        <div className="w-20 h-20 rounded-full bg-primary-container/30 flex items-center justify-center text-primary text-2xl font-bold shrink-0">
          {profile.nickname.charAt(0).toUpperCase()}
        </div>
        <div className="flex-1 min-w-0">
          <h2 className="text-lg font-semibold text-on-surface">{profile.nickname}</h2>
          <p className="text-sm text-on-surface-variant">{profile.email}</p>
          <span className="inline-block mt-1 px-2 py-0.5 text-xs font-mono bg-secondary/10 text-secondary rounded">
            {PROVIDER_LABELS[profile.provider] || profile.provider}
          </span>
        </div>
        {!isEditing && (
          <Button variant="secondary" size="sm" onClick={() => setIsEditing(true)}>
            수정
          </Button>
        )}
      </Card>

      {/* 수정 폼 */}
      {isEditing && (
        <Card variant="outlined">
          <form onSubmit={handleSave} className="space-y-4">
            <h3 className="font-semibold text-on-surface">프로필 수정</h3>
            <Input
              label="닉네임"
              value={nickname}
              onChange={(e) => setNickname(e.target.value)}
              hint="2~20자, 한글/영문/숫자/밑줄"
            />

            <div className="space-y-2">
              <label className="block text-sm font-medium text-on-surface-variant">
                전문 분야
              </label>
              <div className="flex flex-wrap gap-2">
                {domains.map((domain) => (
                  <span
                    key={domain}
                    className="inline-flex items-center gap-1 px-2.5 py-1 bg-primary-container/15 text-primary text-sm rounded-md"
                  >
                    {domain}
                    <button
                      type="button"
                      onClick={() => handleRemoveDomain(domain)}
                      className="text-primary/50 hover:text-primary"
                    >
                      ×
                    </button>
                  </span>
                ))}
              </div>
              <div className="flex gap-2">
                <input
                  type="text"
                  value={domainInput}
                  onChange={(e) => setDomainInput(e.target.value)}
                  onKeyDown={(e) => e.key === 'Enter' && (e.preventDefault(), handleAddDomain())}
                  placeholder="분야 입력 후 Enter"
                  className="flex-1 px-3 py-2 bg-surface-container-lowest rounded-lg text-sm text-on-surface placeholder:text-outline border-b-2 border-outline-variant/30 focus:border-primary-container focus:outline-none"
                />
                <Button type="button" variant="secondary" size="sm" onClick={handleAddDomain}>
                  추가
                </Button>
              </div>
            </div>

            {error && (
              <p className="text-sm text-error">{error}</p>
            )}

            <div className="flex gap-3 justify-end">
              <Button type="button" variant="ghost" onClick={() => setIsEditing(false)}>
                취소
              </Button>
              <Button type="submit" isLoading={isSaving}>
                저장
              </Button>
            </div>
          </form>
        </Card>
      )}

      {/* 통계 */}
      <Card variant="outlined" className="flex gap-8">
        <div>
          <p className="text-2xl font-bold text-on-surface font-mono">{profile.reputationScore.toLocaleString()}</p>
          <p className="text-xs text-on-surface-variant">평판</p>
        </div>
        <div>
          <p className="text-2xl font-bold text-on-surface font-mono">{new Date(profile.createdAt).getFullYear()}.{String(new Date(profile.createdAt).getMonth() + 1).padStart(2, '0')}</p>
          <p className="text-xs text-on-surface-variant">가입일</p>
        </div>
      </Card>
    </div>
  )
}
