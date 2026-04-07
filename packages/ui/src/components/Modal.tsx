import { Modal as RNModal, Pressable, Text, View } from 'react-native'
import type { ReactNode } from 'react'

interface ModalProps {
  visible: boolean
  onClose: () => void
  title?: string
  children: ReactNode
  className?: string
}

/** 모달 컴포넌트 — React Native Modal 래퍼 */
export function Modal({
  visible,
  onClose,
  title,
  children,
  className = '',
}: ModalProps) {
  return (
    <RNModal
      visible={visible}
      transparent
      animationType="fade"
      onRequestClose={onClose}
    >
      <View className="flex-1 justify-center items-center bg-black/60 px-4">
        <View
          className={`bg-surface-container-high rounded-2xl w-full max-w-md p-6 ${className}`}
        >
          {typeof title === 'string' && title.length > 0 && (
            <View className="flex-row justify-between items-center mb-4">
              <Text className="text-lg font-bold text-on-surface">
                {title}
              </Text>
              <Pressable onPress={onClose} className="p-1">
                <Text className="text-on-surface-variant text-xl">
                  {'✕'}
                </Text>
              </Pressable>
            </View>
          )}
          {children}
        </View>
      </View>
    </RNModal>
  )
}
