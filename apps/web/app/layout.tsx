import type { Metadata } from 'next'

export const metadata: Metadata = {
  title: 'AI Craft Hub',
  description: 'Build, validate, share, and trade AI skills and harnesses',
}

export default function RootLayout({
  children,
}: {
  children: React.ReactNode
}) {
  return (
    <html lang="ko">
      <body>{children}</body>
    </html>
  )
}
