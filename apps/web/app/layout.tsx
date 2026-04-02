import type { Metadata } from 'next'
import { Inter, JetBrains_Mono, Noto_Sans_KR } from 'next/font/google'
import './globals.css'

const inter = Inter({
  subsets: ['latin'],
  variable: '--font-inter',
  display: 'swap',
})

const jetbrainsMono = JetBrains_Mono({
  subsets: ['latin'],
  variable: '--font-jetbrains-mono',
  display: 'swap',
})

const notoSansKr = Noto_Sans_KR({
  subsets: ['latin'],
  weight: ['400', '500', '700'],
  variable: '--font-noto-sans-kr',
  display: 'swap',
  preload: false,
})

export const metadata: Metadata = {
  title: 'AI Craft Hub',
  description: '도메인 전문가를 위한 AI 활용 체계 마켓플레이스',
}

export default function RootLayout({
  children,
}: {
  children: React.ReactNode
}) {
  return (
    <html
      lang="ko"
      className={`dark ${inter.variable} ${jetbrainsMono.variable} ${notoSansKr.variable}`}
    >
      <body className="min-h-screen bg-surface text-on-surface antialiased font-sans">
        {children}
      </body>
    </html>
  )
}
