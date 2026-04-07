/** 팔로우 상태 */
export interface FollowStatus {
  isFollowing: boolean
  followerCount: number
  followingCount: number
}

/** 팔로우 사용자 */
export interface FollowUser {
  userId: string
  nickname: string | null
  followedAt: string
}

/** 디스커션 요약 (질문 목록) */
export interface DiscussionSummary {
  id: string
  skillId: string
  authorId: string
  authorNickname: string | null
  title: string | null
  content: string
  isAccepted: boolean
  replyCount: number
  createdAt: string
  updatedAt: string
}

/** 디스커션 상세 (질문 + 답변) */
export interface DiscussionDetail {
  id: string
  skillId: string
  authorId: string
  authorNickname: string | null
  parentId: string | null
  title: string | null
  content: string
  isAccepted: boolean
  replies: DiscussionDetail[] | null
  createdAt: string
  updatedAt: string
}

/** 피드 스킬 */
export interface FeedSkill {
  id: string
  title: string
  description: string
  authorId: string
  authorNickname: string | null
  categoryName: string | null
  tags: string[]
  avgRating: number
  reviewCount: number
  downloadCount: number
  thumbnailUrl: string | null
  createdAt: string
}
