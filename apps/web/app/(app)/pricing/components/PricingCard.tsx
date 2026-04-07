'use client'

import { Card } from '@/components/ui/Card'
import { Badge } from '@/components/ui/Badge'

interface PricingFeature {
  text: string
  included: boolean
}

interface PricingCardProps {
  name: string
  price: string
  period: string
  description: string
  features: PricingFeature[]
  highlighted?: boolean
  badge?: string
  action: React.ReactNode
}

export default function PricingCard({
  name,
  price,
  period,
  description,
  features,
  highlighted = false,
  badge,
  action,
}: PricingCardProps) {
  return (
    <Card
      variant={highlighted ? 'elevated' : 'outlined'}
      className={`p-8 relative ${highlighted ? 'ring-2 ring-primary' : ''}`}
    >
      {badge && (
        <div className="absolute -top-3 left-1/2 -translate-x-1/2">
          <Badge variant="info">{badge}</Badge>
        </div>
      )}

      <div className="text-center mb-6">
        <h3 className="text-xl font-bold text-on-surface mb-2">{name}</h3>
        <p className="text-on-surface-variant text-sm mb-4">{description}</p>
        <div className="flex items-baseline justify-center gap-1">
          <span className="text-4xl font-bold text-on-surface">{price}</span>
          <span className="text-on-surface-variant">{period}</span>
        </div>
      </div>

      <ul className="space-y-3 mb-8">
        {features.map((feature) => (
          <li key={feature.text} className="flex items-center gap-3">
            <span
              className={`text-sm ${feature.included ? 'text-secondary' : 'text-on-surface-variant line-through'}`}
            >
              {feature.included ? '✓' : '—'}
            </span>
            <span
              className={`text-sm ${feature.included ? 'text-on-surface' : 'text-on-surface-variant'}`}
            >
              {feature.text}
            </span>
          </li>
        ))}
      </ul>

      {action}
    </Card>
  )
}
