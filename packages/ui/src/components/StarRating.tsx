import { Text, View } from 'react-native'

interface StarRatingProps {
  rating: number
  maxStars?: number
  readonly?: boolean
  className?: string
}

/** 별점 표시 컴포넌트 — 유니코드 별 사용 */
export function StarRating({
  rating,
  maxStars = 5,
  className = '',
}: StarRatingProps) {
  const clampedRating = Math.max(0, Math.min(rating, maxStars))
  const fullStars = Math.floor(clampedRating)
  const hasHalf = clampedRating - fullStars >= 0.5
  const emptyStars = maxStars - fullStars - (hasHalf ? 1 : 0)

  return (
    <View className={`flex-row items-center ${className}`}>
      {Array.from({ length: fullStars }, (_, i) => (
        <Text key={`full-${i}`} className="text-tertiary text-base">
          {'★'}
        </Text>
      ))}
      {hasHalf && (
        <Text key="half" className="text-tertiary text-base">
          {'★'}
        </Text>
      )}
      {Array.from({ length: emptyStars }, (_, i) => (
        <Text key={`empty-${i}`} className="text-outline text-base">
          {'☆'}
        </Text>
      ))}
      <Text className="text-xs text-on-surface-variant ml-1">
        {clampedRating.toFixed(1)}
      </Text>
    </View>
  )
}
