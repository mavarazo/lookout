import {
  Breadcrumb,
  BreadcrumbItem,
  BreadcrumbLink,
  BreadcrumbList,
  BreadcrumbPage,
  BreadcrumbSeparator,
} from '@/components/ui/breadcrumb.tsx'
import { Fragment, type ReactElement } from 'react'

export interface BreadcrumbProps {
  links?: BreadcrumbLinkProps[]
  currentPage: BreadcrumbPageProps
}

export interface BreadcrumbLinkProps {
  name: string
  link: ReactElement
}
export interface BreadcrumbPageProps {
  name: string
}

interface PageTitleProps {
  eyebrow?: string
  title: string
  description?: string
  breadcrumbs?: BreadcrumbProps
}

export function PageTitle({ eyebrow, title, description, breadcrumbs }: PageTitleProps) {
  return (
    <header>
      <div className="mb-7 space-y-3">
        {breadcrumbs && (
          <Breadcrumb>
            <BreadcrumbList>
              {breadcrumbs.links &&
                breadcrumbs.links.map((link, index) => (
                  <Fragment key={`${link.name}-${index}`}>
                    <BreadcrumbItem>
                      <BreadcrumbLink render={link.link}>{link.name}</BreadcrumbLink>
                    </BreadcrumbItem>
                    <BreadcrumbSeparator />
                  </Fragment>
                ))}
              <BreadcrumbItem>
                <BreadcrumbPage>{breadcrumbs.currentPage.name}</BreadcrumbPage>
              </BreadcrumbItem>
            </BreadcrumbList>
          </Breadcrumb>
        )}

        {eyebrow && (
          <p className="mb-2 text-xs font-semibold tracking-[0.16em] text-muted-foreground uppercase">
            {eyebrow}
          </p>
        )}

        <h1 className="text-3xl leading-tight font-semibold tracking-tight text-balance text-foreground sm:text-4xl">
          {title}
        </h1>
        {description && <p className="max-w-2xl text-base text-muted-foreground">{description}</p>}
      </div>
    </header>
  )
}
