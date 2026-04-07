import { Pressable, Text, View } from 'react-native'
import type { MarketSkill } from '@aicrafthub/shared'
import { Avatar } from './Avatar'
import { Badge } from './Badge'
import { StarRating } from './StarRating'

interface SkillCardProps {
  skill: MarketSkill
  onPress?: (skillId: string) => void
  className?: string
}

/** 스킬 카드 — 마켓 리스트용 */
export function SkillCard({
  skill,
  onPress,
  className = '',
}: SkillCardProps) {
  const formattedPrice = skill.price != null && skill.price > 0
    ? `${skill.price.toLocaleString()}원`
    : '무료'

  const handlePress = () => {
    if (onPress) {
      onPress(skill.id)
    }
  }

  return (
    <Pressable
      onPress={handlePress}
      className={`bg-surface-container rounded-xl p-4 border border-outline-variant ${className}`}
    >
      {/* 상단: 제목 + 카테고리 */}
      <View className="flex-row justify-between items-start mb-2">
        <Text
          className="text-base font-semibold text-on-surface flex-1 mr-2"
          numberOfLines={2}
        >
          {skill.title}
        </Text>
        {typeof skill.categoryName === 'string' && skill.categoryName.length > 0 && (
          <Badge variant="info" size="sm">
            {skill.categoryName}
          </Badge>
        )}
      </View>

      {/* 설명 */}
      <Text
        className="text-sm text-on-surface-variant mb-3"
        numberOfLines={2}
      >
        {skill.description}
      </Text>

      {/* 작성자 */}
      <View className="flex-row items-center mb-2">
        <Avatar
          name={skill.authorNickname ?? ''}
          size="sm"
        />
        <Text className="text-sm text-on-surface-variant ml-2">
          {skill.authorNickname ?? 'Unknown'}
        </Text>
      </View>

      {/* 하단: 평점 + 가격 */}
      <View className="flex-row justify-between items-center">
        <StarRating rating={skill.avgRating} />
        <Text className="text-sm font-bold text-primary">
          {formattedPrice}
        </Text>
      </View>
    </Pressable>
  )
}
