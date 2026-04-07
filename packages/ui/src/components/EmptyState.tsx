import { Text, View } from 'react-native'
import { Button } from './Button'

interface EmptyStateProps {
  icon?: string
  title: string
  description?: string
  actionLabel?: string
  onAction?: () => void
  className?: string
}

/** 빈 상태 컴포넌트 — 데이터 없음, 검색 결과 없음 등 */
export function EmptyState({
  icon = '📭',
  title,
  description,
  actionLabel,
  onAction,
  className = '',
}: EmptyStateProps) {
  return (
    <View className={`items-center justify-center py-12 px-6 ${className}`}>
      <Text className="text-4xl mb-4">{icon}</Text>
      <Text className="text-lg font-semibold text-on-surface text-center mb-2">
        {title}
      </Text>
      {typeof description === 'string' && description.length > 0 && (
        <Text className="text-sm text-on-surface-variant text-center mb-4">
          {description}
        </Text>
      )}
      {typeof actionLabel === 'string' && actionLabel.length > 0 && onAction != null && (
        <Button variant="primary" size="md" onPress={onAction}>
          {actionLabel}
        </Button>
      )}
    </View>
  )
}
