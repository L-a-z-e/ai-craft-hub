import { useCallback, useEffect, useState } from 'react'
import {
  FlatList,
  Linking,
  Pressable,
  ScrollView,
  Text,
  View,
} from 'react-native'
import { useLocalSearchParams, useRouter } from 'expo-router'
import { Stack } from 'expo-router'
import {
  Avatar,
  Badge,
  Button,
  Card,
  EmptyState,
  LoadingSpinner,
  SkillCard,
  StarRating,
} from '@aicrafthub/ui'
import { marketApi } from '../../lib/market'
import { reviewApi } from '../../lib/review'
import { WEB_BASE } from '../../lib/config'
import type {
  MarketSkillDetail,
  SimilarSkill,
  SkillReview,
  MarketSkill,
} from '@aicrafthub/shared'

/** 스킬 상세 화면 */
export default function SkillDetailScreen() {
  const { id } = useLocalSearchParams<{ id: string }>()
  const router = useRouter()
  const [skill, setSkill] = useState<MarketSkillDetail | null>(null)
  const [reviews, setReviews] = useState<SkillReview[]>([])
  const [similarSkills, setSimilarSkills] = useState<SimilarSkill[]>([])
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    if (!id) return

    const load = async () => {
      setIsLoading(true)
      setError('')
      try {
        const [skillData, reviewData, similarData] = await Promise.all([
          marketApi.getById(id),
          reviewApi.getBySkillId(id, 0, 3),
          marketApi.getSimilar(id).catch(() => [] as SimilarSkill[]),
        ])
        setSkill(skillData)
        setReviews(reviewData.items)
        setSimilarSkills(similarData)
      } catch {
        setError('스킬 정보를 불러올 수 없습니다.')
      } finally {
        setIsLoading(false)
      }
    }
    load()
  }, [id])

  const handleWebPurchase = useCallback(() => {
    if (!id) return
    Linking.openURL(`${WEB_BASE}/market/${id}`)
  }, [id])

  const handleSimilarPress = useCallback(
    (skillId: string) => {
      router.push(`/skill/${skillId}`)
    },
    [router],
  )

  if (isLoading) {
    return (
      <View className="flex-1 bg-surface">
        <Stack.Screen options={{ title: '로딩 중...' }} />
        <LoadingSpinner size="lg" className="flex-1" />
      </View>
    )
  }

  if (error || !skill) {
    return (
      <View className="flex-1 bg-surface">
        <Stack.Screen options={{ title: '오류' }} />
        <EmptyState
          title={error || '스킬을 찾을 수 없습니다'}
          actionLabel="뒤로 가기"
          onAction={() => router.back()}
          className="flex-1"
        />
      </View>
    )
  }

  const formattedPrice =
    skill.price != null && skill.price > 0
      ? `${skill.price.toLocaleString()}원`
      : '무료'

  const isPaid = skill.price != null && skill.price > 0

  return (
    <View className="flex-1 bg-surface">
      <Stack.Screen
        options={{
          title: skill.title,
          headerStyle: { backgroundColor: '#0b1326' },
          headerTintColor: '#dae2fd',
        }}
      />
      <ScrollView
        className="flex-1"
        contentContainerClassName="pb-6"
      >
        {/* 제목 + 카테고리 */}
        <View className="px-4 pt-4">
          <View className="flex-row items-start gap-2 mb-2">
            <Text className="text-2xl font-bold text-on-surface flex-1">
              {skill.title}
            </Text>
            {typeof skill.categoryName === 'string' &&
              skill.categoryName.length > 0 && (
                <Badge variant="info" size="md">
                  {skill.categoryName}
                </Badge>
              )}
          </View>

          {/* 작성자 */}
          <View className="flex-row items-center mb-4">
            <Avatar
              name={skill.authorNickname ?? ''}
              size="sm"
            />
            <Text className="text-sm text-on-surface-variant ml-2">
              {skill.authorNickname ?? 'Unknown'}
            </Text>
            <Text className="text-xs text-outline ml-2">
              v{skill.version}
            </Text>
          </View>

          {/* 평점 + 통계 */}
          <View className="flex-row items-center gap-4 mb-4">
            <StarRating rating={skill.avgRating} />
            <Text className="text-sm text-on-surface-variant">
              {skill.reviewCount}개 리뷰
            </Text>
            <Text className="text-sm text-on-surface-variant">
              {skill.downloadCount}회 다운로드
            </Text>
          </View>

          {/* 가격 + 구매 버튼 */}
          <Card variant="outlined" className="mb-4">
            <View className="flex-row justify-between items-center">
              <Text className="text-xl font-bold text-primary">
                {formattedPrice}
              </Text>
              {isPaid && (
                <Button
                  variant="primary"
                  size="md"
                  onPress={handleWebPurchase}
                >
                  웹에서 구매
                </Button>
              )}
            </View>
          </Card>

          {/* 태그 */}
          {skill.tags.length > 0 && (
            <View className="flex-row flex-wrap gap-2 mb-4">
              {skill.tags.map((tag) => (
                <Badge key={tag} variant="default" size="sm">
                  {tag}
                </Badge>
              ))}
            </View>
          )}

          {/* 설명 */}
          <View className="mb-6">
            <Text className="text-base font-semibold text-on-surface mb-2">
              설명
            </Text>
            <Text className="text-sm text-on-surface-variant leading-5">
              {skill.description}
            </Text>
          </View>

          {/* 라이선스 */}
          <View className="flex-row items-center gap-2 mb-6">
            <Text className="text-sm text-on-surface-variant">라이선스:</Text>
            <Badge variant="default" size="sm">
              {skill.license}
            </Badge>
          </View>
        </View>

        {/* 리뷰 섹션 */}
        <View className="px-4 mb-6">
          <View className="flex-row justify-between items-center mb-3">
            <Text className="text-base font-semibold text-on-surface">
              리뷰 ({skill.reviewCount})
            </Text>
            {skill.reviewCount > 3 && (
              <Pressable
                onPress={() => {
                  // 추후 전체 리뷰 화면으로 이동 가능
                }}
              >
                <Text className="text-sm text-primary">더보기</Text>
              </Pressable>
            )}
          </View>
          {reviews.length > 0 ? (
            <View className="gap-3">
              {reviews.map((review) => (
                <Card key={review.id} variant="default">
                  <View className="flex-row items-center justify-between mb-2">
                    <View className="flex-row items-center gap-2">
                      <Avatar
                        name={review.reviewerNickname ?? ''}
                        size="sm"
                      />
                      <Text className="text-sm font-medium text-on-surface">
                        {review.reviewerNickname ?? 'Anonymous'}
                      </Text>
                    </View>
                    <StarRating rating={review.rating} />
                  </View>
                  {typeof review.comment === 'string' &&
                    review.comment.length > 0 && (
                      <Text className="text-sm text-on-surface-variant">
                        {review.comment}
                      </Text>
                    )}
                  <Text className="text-xs text-outline mt-2">
                    {new Date(review.createdAt).toLocaleDateString('ko-KR')}
                  </Text>
                </Card>
              ))}
            </View>
          ) : (
            <Text className="text-sm text-on-surface-variant">
              아직 리뷰가 없습니다.
            </Text>
          )}
        </View>

        {/* 유사 스킬 섹션 */}
        {similarSkills.length > 0 && (
          <View className="mb-6">
            <Text className="text-base font-semibold text-on-surface px-4 mb-3">
              유사한 스킬
            </Text>
            <FlatList
              data={similarSkills}
              horizontal
              showsHorizontalScrollIndicator={false}
              contentContainerStyle={{ paddingHorizontal: 16 }}
              ItemSeparatorComponent={() => <View className="w-3" />}
              keyExtractor={(item) => item.id}
              renderItem={({ item }) => {
                // SimilarSkill을 MarketSkill 형태로 변환
                const asMarketSkill: MarketSkill = {
                  id: item.id,
                  title: item.title,
                  description: item.description,
                  authorNickname: item.authorNickname,
                  categoryName: item.categoryName,
                  tags: item.tags,
                  version: '',
                  license: '',
                  avgRating: item.avgRating,
                  reviewCount: item.reviewCount,
                  downloadCount: 0,
                  price: null,
                  thumbnailUrl: item.thumbnailUrl,
                  createdAt: '',
                }
                return (
                  <View className="w-64">
                    <SkillCard
                      skill={asMarketSkill}
                      onPress={handleSimilarPress}
                    />
                  </View>
                )
              }}
            />
          </View>
        )}
      </ScrollView>
    </View>
  )
}
