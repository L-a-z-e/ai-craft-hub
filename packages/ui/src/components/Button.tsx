import { ActivityIndicator, Pressable, Text, View } from 'react-native'
import type { PressableProps } from 'react-native'

const variantStyles = {
  primary: 'bg-primary-container',
  secondary: 'bg-secondary-container',
  outline: 'border border-outline',
  ghost: '',
  danger: 'bg-error-container',
} as const

const variantTextStyles = {
  primary: 'text-white',
  secondary: 'text-white',
  outline: 'text-on-surface',
  ghost: 'text-primary',
  danger: 'text-white',
} as const

const sizeStyles = {
  sm: 'px-3 py-1.5',
  md: 'px-4 py-2.5',
  lg: 'px-6 py-3.5',
} as const

const sizeTextStyles = {
  sm: 'text-sm',
  md: 'text-base',
  lg: 'text-lg',
} as const

interface ButtonProps extends Omit<PressableProps, 'children'> {
  children: string
  variant?: keyof typeof variantStyles
  size?: keyof typeof sizeStyles
  loading?: boolean
  disabled?: boolean
  className?: string
}

/** 공유 버튼 컴포넌트 — Pressable 기반, NativeWind 스타일링 */
export function Button({
  children,
  variant = 'primary',
  size = 'md',
  loading = false,
  disabled = false,
  className = '',
  ...pressableProps
}: ButtonProps) {
  const isDisabled = disabled || loading
  const baseStyle = 'rounded-lg items-center justify-center flex-row'
  const disabledStyle = isDisabled ? 'opacity-50' : ''

  return (
    <Pressable
      disabled={isDisabled}
      className={`${baseStyle} ${variantStyles[variant]} ${sizeStyles[size]} ${disabledStyle} ${className}`}
      {...pressableProps}
    >
      {loading ? (
        <View className="flex-row items-center gap-2">
          <ActivityIndicator size="small" color="#ffffff" />
          <Text className={`font-semibold ${variantTextStyles[variant]} ${sizeTextStyles[size]}`}>
            {children}
          </Text>
        </View>
      ) : (
        <Text className={`font-semibold ${variantTextStyles[variant]} ${sizeTextStyles[size]}`}>
          {children}
        </Text>
      )}
    </Pressable>
  )
}
