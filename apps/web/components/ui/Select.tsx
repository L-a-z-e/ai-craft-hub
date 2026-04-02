'use client'

import { type SelectHTMLAttributes, forwardRef, useId, useState } from 'react'

interface SelectOption {
  value: string
  label: string
}

interface SelectProps extends Omit<SelectHTMLAttributes<HTMLSelectElement>, 'children'> {
  label: string
  options: SelectOption[]
  placeholder?: string
  error?: string
  hint?: string
}

export const Select = forwardRef<HTMLSelectElement, SelectProps>(
  ({ label, options, placeholder, error, hint, className = '', id, ...props }, ref) => {
    const [focused, setFocused] = useState(false)
    const generatedId = useId()
    const selectId = id || generatedId

    return (
      <div className="space-y-1">
        <label
          htmlFor={selectId}
          className="block text-sm font-medium text-on-surface-variant"
        >
          {label}
        </label>
        <select
          ref={ref}
          id={selectId}
          className={`w-full px-3 py-2.5 bg-surface-container-lowest rounded-lg text-on-surface border-b-2 transition-colors duration-200 focus:outline-none appearance-none ${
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
        >
          {placeholder && (
            <option value="" disabled>
              {placeholder}
            </option>
          )}
          {options.map((opt) => (
            <option key={opt.value} value={opt.value}>
              {opt.label}
            </option>
          ))}
        </select>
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

Select.displayName = 'Select'
