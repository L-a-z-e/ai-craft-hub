import { Pressable, View } from 'react-native'
import type { ReactNode } from 'react'
import type { ViewProps } from 'react-native'

const variantStyles = {
  default: 'bg-surface-container rounded-xl p-4',
  elevated: 'bg-surface-container-high rounded-xl p-4 shadow-lg',
  outlined: 'bg-surface-container rounded-xl p-4 border border-outline-variant',
} as const

interface CardProps extends Omit<ViewProps, 'children'> {
  children: ReactNode
  variant?: keyof typeof variantStyles
  onPress?: () => void
  className?: string
}

/** 카드 컴포넌트 — onPress 시 Pressable 래핑 */
export function Card({
  children,
  variant = 'default',
  onPress,
  className = '',
  ...viewProps
}: CardProps) {
  const style = `${variantStyles[variant]} ${className}`

  if (onPress) {
    return (
      <Pressable onPress={onPress} className={style}>
        {children}
      </Pressable>
    )
  }

  return (
    <View className={style} {...viewProps}>
      {children}
    </View>
  )
}
