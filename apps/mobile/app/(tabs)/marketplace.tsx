import { useCallback, useEffect, useRef, useState } from 'react'
import {
  FlatList,
  RefreshControl,
  TextInput,
  View,
} from 'react-native'
import { useRouter } from 'expo-router'
import { SkillCard, EmptyState, LoadingSpinner } from '@aicrafthub/ui'
import { marketApi } from '../../lib/market'
import type { MarketSkill } from '@aicrafthub/shared'

/** 마켓플레이스 탭 — 스킬 검색 + 무한 스크롤 */
export default function MarketplaceScreen() {
  const router = useRouter()
  const [skills, setSkills] = useState<MarketSkill[]>([])
  const [isLoading, setIsLoading] = useState(true)
  const [isRefreshing, setIsRefreshing] = useState(false)
  const [isLoadingMore, setIsLoadingMore] = useState(false)
  const [searchQuery, setSearchQuery] = useState('')
  const [hasMore, setHasMore] = useState(true)
  const pageRef = useRef(0)
  const searchTimeoutRef = useRef<ReturnType<typeof setTimeout> | null>(null)

  const fetchSkills = useCallback(async (query: string, page: number, reset: boolean) => {
    const params = {
      q: query || undefined,
      page,
      size: 20,
      sort: 'newest' as const,
    }
    const result = await marketApi.search(params)
    if (reset) {
      setSkills(result.items)
    } else {
      setSkills((prev) => [...prev, ...result.items])
    }
    setHasMore(page + 1 < result.totalPages)
    pageRef.current = page
  }, [])

  // 언마운트 시 디바운스 타이머 정리
  useEffect(() => {
    return () => {
      if (searchTimeoutRef.current) {
        clearTimeout(searchTimeoutRef.current)
      }
    }
  }, [])

  // 초기 로딩
  useEffect(() => {
    const load = async () => {
      setIsLoading(true)
      try {
        await fetchSkills('', 0, true)
      } catch {
        // 로딩 실패 시 빈 상태
      } finally {
        setIsLoading(false)
      }
    }
    load()
  }, [fetchSkills])

  // 검색 디바운스
  const handleSearch = useCallback(
    (text: string) => {
      setSearchQuery(text)
      if (searchTimeoutRef.current) {
        clearTimeout(searchTimeoutRef.current)
      }
      searchTimeoutRef.current = setTimeout(async () => {
        setIsLoading(true)
        try {
          await fetchSkills(text, 0, true)
        } catch {
          // 검색 실패
        } finally {
          setIsLoading(false)
        }
      }, 500)
    },
    [fetchSkills],
  )

  // 새로고침
  const handleRefresh = useCallback(async () => {
    setIsRefreshing(true)
    try {
      await fetchSkills(searchQuery, 0, true)
    } catch {
      // 새로고침 실패
    } finally {
      setIsRefreshing(false)
    }
  }, [fetchSkills, searchQuery])

  // 무한 스크롤
  const handleLoadMore = useCallback(async () => {
    if (!hasMore || isLoadingMore || isLoading) return
    setIsLoadingMore(true)
    try {
      await fetchSkills(searchQuery, pageRef.current + 1, false)
    } catch {
      // 추가 로딩 실패
    } finally {
      setIsLoadingMore(false)
    }
  }, [hasMore, isLoadingMore, isLoading, fetchSkills, searchQuery])

  const handleSkillPress = useCallback(
    (skillId: string) => {
      router.push(`/skill/${skillId}`)
    },
    [router],
  )

  const renderItem = useCallback(
    ({ item }: { item: MarketSkill }) => (
      <SkillCard
        skill={item}
        onPress={handleSkillPress}
        className="mx-4 mb-3"
      />
    ),
    [handleSkillPress],
  )

  const keyExtractor = useCallback((item: MarketSkill) => item.id, [])

  return (
    <View className="flex-1 bg-surface">
      {/* 검색바 */}
      <View className="px-4 py-3">
        <TextInput
          className="bg-surface-container-high text-on-surface px-4 py-3 rounded-xl border border-outline-variant"
          placeholder="스킬 검색..."
          placeholderTextColor="#8c909f"
          value={searchQuery}
          onChangeText={handleSearch}
          autoCapitalize="none"
          returnKeyType="search"
        />
      </View>

      {/* 스킬 리스트 */}
      {isLoading && skills.length === 0 ? (
        <LoadingSpinner size="lg" className="flex-1" />
      ) : (
        <FlatList
          data={skills}
          renderItem={renderItem}
          keyExtractor={keyExtractor}
          contentContainerStyle={skills.length === 0 ? { flex: 1 } : undefined}
          ListEmptyComponent={
            <EmptyState
              title="스킬을 찾을 수 없습니다"
              description="다른 검색어로 시도해보세요"
            />
          }
          ListFooterComponent={
            isLoadingMore ? <LoadingSpinner size="sm" /> : null
          }
          onEndReached={handleLoadMore}
          onEndReachedThreshold={0.3}
          refreshControl={
            <RefreshControl
              refreshing={isRefreshing}
              onRefresh={handleRefresh}
              tintColor="#adc6ff"
            />
          }
        />
      )}
    </View>
  )
}
