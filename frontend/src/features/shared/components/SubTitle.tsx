import type { ReactNode } from 'react'

interface SubTitleProps {
  eyebrow?: string
  title: string
  description?: string
  action?: ReactNode
}

export function SubTitle({ eyebrow, title, description, action }: SubTitleProps) {
  return (
    <div className="flex flex-wrap items-start justify-between gap-x-4 gap-y-2">
      <div className="min-w-0">
        {eyebrow && (
          <p className="mb-1 text-xs font-semibold tracking-[0.15em] text-muted-foreground uppercase">
            {eyebrow}
          </p>
        )}

        <h2 className="text-2xl font-semibold tracking-[-0.035em] text-foreground">{title}</h2>

        {description && <p className="mt-2 text-base text-muted-foreground">{description}</p>}
      </div>

      {action && (
        <div className="shrink-0 pt-1 [&>*]:inline-flex [&>*]:items-center [&>*]:gap-2">
          {action}
        </div>
      )}
    </div>
  )
}
