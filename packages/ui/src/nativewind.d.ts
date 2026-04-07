/**
 * NativeWind 타입 확장 — className prop 지원
 * NativeWind 설치 시 이 파일은 nativewind/types.d.ts로 대체됨
 */
import 'react-native'

declare module 'react-native' {
  interface ViewProps {
    className?: string
  }
  interface TextProps {
    className?: string
  }
  interface ImageProps {
    className?: string
  }
  interface PressableProps {
    className?: string
  }
  interface TextInputProps {
    className?: string
  }
  interface ScrollViewProps {
    className?: string
  }
  interface FlatListProps<ItemT> {
    className?: string
  }
  interface ModalProps {
    className?: string
  }
}
