import type { HTMLAttributes } from 'react'

interface CardProps extends HTMLAttributes<HTMLDivElement> {
  variant?: 'default' | 'elevated' | 'outlined'
}

export function Card({ variant = 'default', className = '', children, ...props }: CardProps) {
  const variantStyles = {
    default: 'bg-surface-container-low',
    elevated: 'bg-surface-container-high hover:bg-surface-container-highest transition-colors',
    outlined: 'bg-surface-container-low border border-outline-variant/15',
  }

  return (
    <div
      className={`rounded-xl p-6 ${variantStyles[variant]} ${className}`}
      {...props}
    >
      {children}
    </div>
  )
}
