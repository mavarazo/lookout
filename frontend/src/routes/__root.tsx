import { createRootRouteWithContext, Link, Outlet } from '@tanstack/react-router'
import type { QueryClient } from '@tanstack/react-query'
import { LucideArrowUpRight, LucideLighthouse } from 'lucide-react'
import { SeriesSort, TrendingTimeWindow } from '@/api/generated'

interface RouterContext {
  queryClient: QueryClient
}

export const Route = createRootRouteWithContext<RouterContext>()({
  component: RootComponent,
})

function RootComponent() {
  return (
    <div className="flex min-h-screen flex-col">
      <header className="sticky top-0 z-10 border-b border-border bg-background/95 backdrop-blur">
        <div className="mx-auto flex h-19 max-w-7xl items-center gap-10 px-8">
          <Link to="/" className="flex shrink-0 items-center gap-3" aria-label="Lookout home">
            <span className="grid size-9 place-items-center rounded-xl bg-primary text-primary-foreground">
              <LucideLighthouse />
            </span>
            <span className="text-xl font-semibold tracking-[-0.04em]">lookout</span>
          </Link>

          <nav className="hidden items-center gap-7 text-sm md:flex" aria-label="Main navigation">
            <Link
              to="/series"
              search={{ seriesSort: SeriesSort.RecentlyAdded, page: 1 }}
              className="text-muted-foreground transition hover:text-foreground"
              activeProps={{ className: 'font-semibold text-foreground' }}
            >
              My Series
            </Link>
            <Link
              to="/discover"
              search={{
                feed: 'popular',
                trendingTimeWindow: TrendingTimeWindow.Day,
                query: '',
                page: 1,
              }}
              className="text-muted-foreground transition hover:text-foreground"
              activeProps={{ className: 'font-semibold text-foreground' }}
            >
              Discover
            </Link>
          </nav>
        </div>
      </header>
      <main className="mx-auto w-full max-w-7xl flex-1 px-8 pt-12 pb-20">
        <Outlet />
      </main>
      <footer className="border-t border-border">
        <div className="mx-auto max-w-7xl px-8 py-10">
          <div className="grid gap-8 sm:grid-cols-2 lg:grid-cols-3">
            <div className="space-y-3">
              <div className="flex items-center gap-2">
                <span className="grid size-7 place-items-center rounded-lg bg-primary text-primary-foreground">
                  <LucideLighthouse className="size-4" />
                </span>
                <span className="font-semibold tracking-[-0.04em]">lookout</span>
              </div>
              <p className="max-w-xs text-sm text-muted-foreground">
                Track the series you watch, mark episodes as watched, and discover something new to
                watch next.
              </p>
            </div>

            <div className="space-y-2">
              <h2 className="text-xs font-semibold tracking-[0.15em] text-foreground uppercase">
                Made by
              </h2>
              <p className="text-sm text-muted-foreground">Marco Niederberger</p>
              <a
                href="https://github.com/mavarazo/lookout"
                target="_blank"
                rel="noopener noreferrer"
                className="inline-flex items-center gap-1 text-sm font-medium text-foreground transition hover:text-primary"
              >
                View on GitHub
                <LucideArrowUpRight className="size-3.5" aria-hidden="true" />
              </a>
            </div>

            <div className="space-y-3">
              <p className="text-sm text-muted-foreground">
                This product uses the TMDB API but is not endorsed or certified by TMDB.
              </p>
              <img
                src="https://www.themoviedb.org/assets/v4/logos/v2/blue_square_1-5bdc75aaebeb75dc7ae79426ddd9be3b2be1e342510f8202baf6bffa71d7f5c4.svg"
                alt="The Movie Database (TMDB)"
                className="h-10 w-auto"
              />
            </div>
          </div>

          <div className="mt-8 border-t border-border pt-6">
            <p className="text-xs text-muted-foreground">
              © {new Date().getFullYear()} Marco Niederberger
            </p>
          </div>
        </div>
      </footer>
    </div>
  )
}
