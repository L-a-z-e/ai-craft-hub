'use client'

import { type InputHTMLAttributes, forwardRef, useId, useState } from 'react'

interface InputProps extends InputHTMLAttributes<HTMLInputElement> {
  label: string
  error?: string
  hint?: string
  rightElement?: React.ReactNode
}

export const Input = forwardRef<HTMLInputElement, InputProps>(
  ({ label, error, hint, rightElement, className = '', id, ...props }, ref) => {
    const [focused, setFocused] = useState(false)
    const generatedId = useId()
    const inputId = id || generatedId

    return (
      <div className="space-y-1">
        <label
          htmlFor={inputId}
          className="block text-sm font-medium text-on-surface-variant"
        >
          {label}
        </label>
        <div className="relative">
          <input
            ref={ref}
            id={inputId}
            className={`w-full px-3 py-2.5 bg-surface-container-lowest rounded-lg text-on-surface placeholder:text-outline border-b-2 transition-colors duration-200 focus:outline-none ${
              error
                ? 'border-error'
                : focused
                  ? 'border-primary-container'
                  : 'border-outline-variant/30'
            } ${rightElement ? 'pr-10' : ''} ${className}`}
            onFocus={(e) => {
              setFocused(true)
              props.onFocus?.(e)
            }}
            onBlur={(e) => {
              setFocused(false)
              props.onBlur?.(e)
            }}
            {...props}
          />
          {rightElement && (
            <div className="absolute right-3 top-1/2 -translate-y-1/2">
              {rightElement}
            </div>
          )}
        </div>
        {error && (
          <p className="text-sm text-error font-mono">{error}</p>
        )}
        {hint && !error && (
          <p className="text-xs text-on-surface-variant font-mono">{hint}</p>
        )}
      </div>
    )
  },
)

Input.displayName = 'Input'
