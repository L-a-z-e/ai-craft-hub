import type {
  DiscussionDetail,
  DiscussionSummary,
  FeedSkill,
  FollowStatus,
  FollowUser,
  PageResponse,
} from '@aicrafthub/shared'
import { api } from './api'

export const followApi = {
  follow: (userId: string) =>
    api.post<void>(`/api/v1/community/follows/${userId}`),

  unfollow: (userId: string) =>
    api.delete<void>(`/api/v1/community/follows/${userId}`),

  getStatus: (userId: string) =>
    api.get<FollowStatus>(`/api/v1/community/follows/${userId}/status`),

  getFollowing: (page = 0, size = 20) =>
    api.get<PageResponse<FollowUser>>(
      `/api/v1/community/follows/following?page=${page}&size=${size}`,
    ),

  getFollowers: (page = 0, size = 20) =>
    api.get<PageResponse<FollowUser>>(
      `/api/v1/community/follows/followers?page=${page}&size=${size}`,
    ),
}

export const feedApi = {
  getFeed: (page = 0, size = 20) =>
    api.get<PageResponse<FeedSkill>>(
      `/api/v1/community/feed?page=${page}&size=${size}`,
    ),
}

export const discussionApi = {
  list: (skillId: string, page = 0, size = 20) =>
    api.get<PageResponse<DiscussionSummary>>(
      `/api/v1/community/skills/${skillId}/discussions?page=${page}&size=${size}`,
    ),

  getById: (skillId: string, id: string) =>
    api.get<DiscussionDetail>(
      `/api/v1/community/skills/${skillId}/discussions/${id}`,
    ),

  create: (skillId: string, data: { title: string; content: string }) =>
    api.post<DiscussionDetail>(
      `/api/v1/community/skills/${skillId}/discussions`,
      data,
    ),

  createReply: (skillId: string, discussionId: string, data: { content: string }) =>
    api.post<DiscussionDetail>(
      `/api/v1/community/skills/${skillId}/discussions/${discussionId}/replies`,
      data,
    ),

  update: (skillId: string, id: string, data: { content: string }) =>
    api.put<DiscussionDetail>(
      `/api/v1/community/skills/${skillId}/discussions/${id}`,
      data,
    ),

  delete: (skillId: string, id: string) =>
    api.delete<void>(
      `/api/v1/community/skills/${skillId}/discussions/${id}`,
    ),

  accept: (skillId: string, id: string) =>
    api.post<void>(
      `/api/v1/community/skills/${skillId}/discussions/${id}/accept`,
    ),
}
