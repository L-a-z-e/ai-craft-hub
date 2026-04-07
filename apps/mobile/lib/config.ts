import Constants from 'expo-constants'

const devApiUrl = 'http://localhost:8080'

export const API_BASE =
  Constants.expoConfig?.extra?.apiUrl ?? devApiUrl

export const WEB_BASE =
  Constants.expoConfig?.extra?.webUrl ?? 'http://localhost:3100'

export const APP_SCHEME = 'aicrafthub'
