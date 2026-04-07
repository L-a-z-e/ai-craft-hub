import { useState } from 'react'
import { ScrollView, Text, View } from 'react-native'
import Constants from 'expo-constants'
import { SafeAreaView } from 'react-native-safe-area-context'
import { Avatar, Badge, Button, Input, Modal } from '@aicrafthub/ui'
import { useAuth } from '../../hooks/useAuth'
import { userApi } from '../../lib/user'
import { ApiError } from '../../lib/api'

/** 프로필 탭 — 사용자 정보 표시 + 편집 */
export default function ProfileScreen() {
  const { user, logout, refreshUser } = useAuth()
  const [isEditModalVisible, setIsEditModalVisible] = useState(false)
  const [editNickname, setEditNickname] = useState('')
  const [editError, setEditError] = useState('')
  const [isSaving, setIsSaving] = useState(false)
  const [isLoggingOut, setIsLoggingOut] = useState(false)

  const appVersion = Constants.expoConfig?.version ?? '1.0.0'

  const openEditModal = () => {
    setEditNickname(user?.nickname ?? '')
    setEditError('')
    setIsEditModalVisible(true)
  }

  const handleSaveProfile = async () => {
    if (!editNickname.trim()) {
      setEditError('닉네임을 입력해주세요.')
      return
    }

    setEditError('')
    setIsSaving(true)
    try {
      await userApi.updateProfile({ nickname: editNickname.trim() })
      await refreshUser()
      setIsEditModalVisible(false)
    } catch (e) {
      if (e instanceof ApiError) {
        setEditError(e.message)
      } else {
        setEditError('프로필 수정에 실패했습니다.')
      }
    } finally {
      setIsSaving(false)
    }
  }

  const handleLogout = async () => {
    setIsLoggingOut(true)
    try {
      await logout()
    } catch {
      // 로그아웃 실패해도 화면 전환은 AuthProvider에서 처리
    } finally {
      setIsLoggingOut(false)
    }
  }

  if (!user) {
    return (
      <SafeAreaView className="flex-1 bg-surface items-center justify-center">
        <Text className="text-on-surface-variant">로딩 중...</Text>
      </SafeAreaView>
    )
  }

  return (
    <SafeAreaView className="flex-1 bg-surface" edges={['bottom']}>
      <ScrollView
        className="flex-1"
        contentContainerClassName="px-6 py-4"
      >
        {/* 아바타 + 기본 정보 */}
        <View className="items-center mb-6">
          <Avatar
            imageUrl={user.profileImageUrl}
            name={user.nickname}
            size="lg"
            className="mb-3"
          />
          <View className="flex-row items-center gap-2">
            <Text className="text-xl font-bold text-on-surface">
              {user.nickname}
            </Text>
            {user.tier === 'PRO' && (
              <Badge variant="warning" size="sm">
                PRO
              </Badge>
            )}
          </View>
          <Text className="text-sm text-on-surface-variant mt-1">
            {user.email}
          </Text>
        </View>

        {/* 도메인 태그 */}
        {user.domains.length > 0 && (
          <View className="mb-6">
            <Text className="text-sm font-medium text-on-surface-variant mb-2">
              전문 분야
            </Text>
            <View className="flex-row flex-wrap gap-2">
              {user.domains.map((domain) => (
                <Badge key={domain} variant="info" size="sm">
                  {domain}
                </Badge>
              ))}
            </View>
          </View>
        )}

        {/* 통계 */}
        <View className="bg-surface-container rounded-xl p-4 mb-6">
          <View className="flex-row justify-around">
            <View className="items-center">
              <Text className="text-lg font-bold text-on-surface">
                {user.reputationScore}
              </Text>
              <Text className="text-xs text-on-surface-variant">평판 점수</Text>
            </View>
            <View className="items-center">
              <Text className="text-lg font-bold text-on-surface">
                {user.role}
              </Text>
              <Text className="text-xs text-on-surface-variant">역할</Text>
            </View>
          </View>
        </View>

        {/* 프로필 편집 버튼 */}
        <Button
          variant="outline"
          size="md"
          onPress={openEditModal}
          className="mb-3"
        >
          프로필 편집
        </Button>

        {/* 로그아웃 버튼 */}
        <Button
          variant="danger"
          size="md"
          loading={isLoggingOut}
          disabled={isLoggingOut}
          onPress={handleLogout}
          className="mb-6"
        >
          로그아웃
        </Button>

        {/* 앱 버전 */}
        <View className="items-center mt-4">
          <Text className="text-xs text-outline">
            AI Craft Hub v{appVersion}
          </Text>
        </View>
      </ScrollView>

      {/* 프로필 편집 모달 */}
      <Modal
        visible={isEditModalVisible}
        onClose={() => setIsEditModalVisible(false)}
        title="프로필 편집"
      >
        <Input
          label="닉네임"
          placeholder="새 닉네임을 입력하세요"
          value={editNickname}
          onChangeText={setEditNickname}
          error={editError}
        />
        <View className="flex-row gap-3 mt-4">
          <Button
            variant="ghost"
            size="md"
            onPress={() => setIsEditModalVisible(false)}
            className="flex-1"
          >
            취소
          </Button>
          <Button
            variant="primary"
            size="md"
            loading={isSaving}
            disabled={isSaving}
            onPress={handleSaveProfile}
            className="flex-1"
          >
            저장
          </Button>
        </View>
      </Modal>
    </SafeAreaView>
  )
}
