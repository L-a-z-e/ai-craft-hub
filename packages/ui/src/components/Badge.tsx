import { Text, View } from 'react-native'

const variantStyles = {
  default: 'bg-surface-container-high',
  success: 'bg-secondary-container',
  warning: 'bg-tertiary-container',
  error: 'bg-error-container',
  info: 'bg-primary-container',
} as const

const variantTextStyles = {
  default: 'text-on-surface',
  success: 'text-white',
  warning: 'text-white',
  error: 'text-white',
  info: 'text-white',
} as const

const sizeStyles = {
  sm: 'px-1.5 py-0.5',
  md: 'px-2.5 py-1',
} as const

const sizeTextStyles = {
  sm: 'text-xs',
  md: 'text-sm',
} as const

interface BadgeProps {
  children: string
  variant?: keyof typeof variantStyles
  size?: keyof typeof sizeStyles
  className?: string
}

/** 뱃지 컴포넌트 */
export function Badge({
  children,
  variant = 'default',
  size = 'md',
  className = '',
}: BadgeProps) {
  return (
    <View
      className={`rounded-full self-start ${variantStyles[variant]} ${sizeStyles[size]} ${className}`}
    >
      <Text
        className={`font-medium ${variantTextStyles[variant]} ${sizeTextStyles[size]}`}
      >
        {children}
      </Text>
    </View>
  )
}
