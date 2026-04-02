interface LogoProps {
  size?: 'sm' | 'md' | 'lg'
}

const sizeStyles = {
  sm: 'text-lg',
  md: 'text-xl',
  lg: 'text-2xl',
}

export function Logo({ size = 'md' }: LogoProps) {
  return (
    <div className={`font-bold ${sizeStyles[size]}`}>
      <span className="text-primary">AI</span>
      <span className="text-on-surface"> Craft Hub</span>
    </div>
  )
}
