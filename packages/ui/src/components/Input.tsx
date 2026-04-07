import { Text, TextInput, View } from 'react-native'
import type { TextInputProps } from 'react-native'

interface InputProps extends Omit<TextInputProps, 'className'> {
  label?: string
  error?: string
  className?: string
}

/** 텍스트 입력 컴포넌트 — label, error 메시지 지원 */
export function Input({
  label,
  error,
  className = '',
  multiline = false,
  secureTextEntry = false,
  placeholder,
  ...textInputProps
}: InputProps) {
  const hasError = typeof error === 'string' && error.length > 0
  const borderStyle = hasError ? 'border-error' : 'border-outline-variant focus:border-primary'
  const inputHeight = multiline ? 'min-h-[100px]' : ''

  return (
    <View className={`gap-1 ${className}`}>
      {typeof label === 'string' && label.length > 0 && (
        <Text className="text-sm font-medium text-on-surface mb-1">
          {label}
        </Text>
      )}
      <TextInput
        className={`bg-surface-container-high text-on-surface px-3 py-2.5 rounded-lg border ${borderStyle} ${inputHeight}`}
        placeholderTextColor="#8c909f"
        placeholder={placeholder}
        multiline={multiline}
        secureTextEntry={secureTextEntry}
        textAlignVertical={multiline ? 'top' : 'center'}
        {...textInputProps}
      />
      {hasError && (
        <Text className="text-xs text-error mt-0.5">
          {error}
        </Text>
      )}
    </View>
  )
}
