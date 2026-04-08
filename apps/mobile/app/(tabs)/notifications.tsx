import { useCallback } from 'react'
import { FlatList, Pressable, RefreshControl, Text, View } from 'react-native'
import { useRouter } from 'expo-router'
import { Button, EmptyState, LoadingSpinner } from '@aicrafthub/ui'
import { useNotifications } from '../../hooks/useNotifications'
import type { Notification } from '@aicrafthub/shared'

/** 알림 탭 — 알림 목록 + 읽음/미읽음 처리 */
export default function NotificationsScreen() {
  const router = useRouter()
  const {
    notifications,
    unreadCount,
    isLoading,
    isRefreshing,
    hasMore,
    refresh,
    loadMore,
    markAsRead,
    markAllAsRead,
  } = useNotifications()

  const handleNotificationPress = useCallback(
    async (notification: Notification) => {
      if (notification.readAt === null) {
        await markAsRead(notification.id)
      }

      // 참조 타입에 따라 해당 화면으로 이동
      if (notification.referenceType === 'SKILL' && notification.referenceId) {
        router.push(`/skill/${notification.referenceId}`)
      }
    },
    [markAsRead, router],
  )

  const renderItem = useCallback(
    ({ item }: { item: Notification }) => (
      <Pressable
        onPress={() => handleNotificationPress(item)}
        className={`px-4 py-3 border-b border-outline-variant ${
          item.readAt !== null ? 'bg-surface' : 'bg-surface-container-low'
        }`}
      >
        <View className="flex-row items-start gap-3">
          {/* 미읽음 표시 */}
          {item.readAt === null && (
            <View className="w-2 h-2 rounded-full bg-primary mt-2" />
          )}
          <View className={`flex-1 ${item.readAt !== null ? 'ml-5' : ''}`}>
            <Text
              className={`text-sm ${
                item.readAt !== null
                  ? 'text-on-surface-variant font-normal'
                  : 'text-on-surface font-semibold'
              }`}
              numberOfLines={1}
            >
              {item.title}
            </Text>
            <Text
              className="text-sm text-on-surface-variant mt-1"
              numberOfLines={2}
            >
              {item.message}
            </Text>
            <Text className="text-xs text-outline mt-1">
              {formatDate(item.createdAt)}
            </Text>
          </View>
        </View>
      </Pressable>
    ),
    [handleNotificationPress],
  )

  const keyExtractor = useCallback((item: Notification) => item.id, [])

  return (
    <View className="flex-1 bg-surface">
      {/* 모두 읽음 버튼 */}
      {unreadCount > 0 && (
        <View className="px-4 py-2 border-b border-outline-variant">
          <Button
            variant="ghost"
            size="sm"
            onPress={markAllAsRead}
          >
            모두 읽음
          </Button>
        </View>
      )}

      {/* 알림 리스트 */}
      {isLoading && notifications.length === 0 ? (
        <LoadingSpinner size="lg" className="flex-1" />
      ) : (
        <FlatList
          data={notifications}
          renderItem={renderItem}
          keyExtractor={keyExtractor}
          contentContainerStyle={
            notifications.length === 0 ? { flex: 1 } : undefined
          }
          ListEmptyComponent={
            <EmptyState
              title="알림이 없습니다"
              description="새로운 소식이 있으면 알려드릴게요"
            />
          }
          ListFooterComponent={
            hasMore ? <LoadingSpinner size="sm" /> : null
          }
          onEndReached={loadMore}
          onEndReachedThreshold={0.3}
          refreshControl={
            <RefreshControl
              refreshing={isRefreshing}
              onRefresh={refresh}
              tintColor="#adc6ff"
            />
          }
        />
      )}
    </View>
  )
}

/** 날짜 포맷 — 상대 시간 표시 */
function formatDate(dateStr: string): string {
  const date = new Date(dateStr)
  const now = new Date()
  const diffMs = now.getTime() - date.getTime()
  const diffMin = Math.floor(diffMs / 60000)
  const diffHour = Math.floor(diffMs / 3600000)
  const diffDay = Math.floor(diffMs / 86400000)

  if (diffMin < 1) return '방금 전'
  if (diffMin < 60) return `${diffMin}분 전`
  if (diffHour < 24) return `${diffHour}시간 전`
  if (diffDay < 7) return `${diffDay}일 전`
  return date.toLocaleDateString('ko-KR')
}
