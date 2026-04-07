import { Image, Text, View } from 'react-native'
import { colors } from '../theme/colors'

const sizeStyles = {
  sm: 'w-8 h-8',
  md: 'w-10 h-10',
  lg: 'w-14 h-14',
} as const

const textSizeStyles = {
  sm: 'text-xs',
  md: 'text-sm',
  lg: 'text-lg',
} as const

const imageSizeMap = {
  sm: 32,
  md: 40,
  lg: 56,
} as const

interface AvatarProps {
  imageUrl?: string | null
  name?: string
  size?: keyof typeof sizeStyles
  className?: string
}

/** 아바타 컴포넌트 — 이미지 또는 이니셜 폴백 */
export function Avatar({
  imageUrl,
  name = '',
  size = 'md',
  className = '',
}: AvatarProps) {
  const initials = name
    .split(' ')
    .slice(0, 2)
    .map((part) => part.charAt(0).toUpperCase())
    .join('')

  const hasImage = typeof imageUrl === 'string' && imageUrl.length > 0
  const dimension = imageSizeMap[size]

  if (hasImage) {
    return (
      <Image
        source={{ uri: imageUrl }}
        className={`${sizeStyles[size]} rounded-full ${className}`}
        style={{ width: dimension, height: dimension, borderRadius: dimension / 2 }}
        accessibilityLabel={name.length > 0 ? `${name} avatar` : 'avatar'}
      />
    )
  }

  return (
    <View
      className={`${sizeStyles[size]} rounded-full items-center justify-center ${className}`}
      style={{ backgroundColor: colors.primary.container }}
      accessibilityLabel={name.length > 0 ? `${name} avatar` : 'avatar'}
    >
      <Text className={`font-bold text-white ${textSizeStyles[size]}`}>
        {initials.length > 0 ? initials : '?'}
      </Text>
    </View>
  )
}
