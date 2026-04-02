import { Logo } from '@/components/ui'

export default function AuthLayout({
  children,
}: {
  children: React.ReactNode
}) {
  return (
    <div className="min-h-screen flex items-center justify-center bg-surface p-4">
      <div className="w-full max-w-md space-y-8">
        <div className="text-center space-y-2">
          <Logo size="lg" />
          <p className="text-on-surface-variant text-sm">
            도메인 전문가를 위한 AI 활용 체계 마켓플레이스
          </p>
        </div>
        {children}
      </div>
    </div>
  )
}
