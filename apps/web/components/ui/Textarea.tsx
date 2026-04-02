'use client'

import { type TextareaHTMLAttributes, forwardRef, useId, useState } from 'react'

interface TextareaProps extends TextareaHTMLAttributes<HTMLTextAreaElement> {
  label: string
  error?: string
  hint?: string
}

export const Textarea = forwardRef<HTMLTextAreaElement, TextareaProps>(
  ({ label, error, hint, className = '', id, rows = 4, ...props }, ref) => {
    const [focused, setFocused] = useState(false)
    const generatedId = useId()
    const textareaId = id || generatedId

    return (
      <div className="space-y-1">
        <label
          htmlFor={textareaId}
          className="block text-sm font-medium text-on-surface-variant"
        >
          {label}
        </label>
        <textarea
          ref={ref}
          id={textareaId}
          rows={rows}
          className={`w-full px-3 py-2.5 bg-surface-container-lowest rounded-lg text-on-surface placeholder:text-outline border-b-2 transition-colors duration-200 focus:outline-none resize-y ${
            error
              ? 'border-error'
              : focused
                ? 'border-primary-container'
                : 'border-outline-variant/30'
          } ${className}`}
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

Textarea.displayName = 'Textarea'
