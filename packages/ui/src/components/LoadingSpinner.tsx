import { ActivityIndicator, View } from 'react-native'
import { colors } from '../theme/colors'

const sizeMap = {
  sm: 'small' as const,
  md: 'large' as const,
  lg: 'large' as const,
} as const

interface LoadingSpinnerProps {
  size?: keyof typeof sizeMap
  color?: string
  className?: string
}

/** 로딩 스피너 — ActivityIndicator 래퍼 */
export function LoadingSpinner({
  size = 'md',
  color = colors.primary.DEFAULT,
  className = '',
}: LoadingSpinnerProps) {
  return (
    <View className={`items-center justify-center p-4 ${className}`}>
      <ActivityIndicator size={sizeMap[size]} color={color} />
    </View>
  )
}
