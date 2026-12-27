import { useSuspenseQuery } from '@tanstack/react-query'
import { Suspense, type SyntheticEvent, useEffect, useState } from 'react'
import { searchSeriesQueryOptions } from '../api/queries.ts'
import { AddToWatchlistButton } from './AddToWatchlistButton.tsx'
import { SeriesCard } from '@/features/shared/components/SeriesCard.tsx'
import { Button } from '@/components/ui/button.tsx'
import { PaginationControls } from '@/components/ui/pagination.tsx'
import { InputGroup, InputGroupAddon, InputGroupInput } from '@/components/ui/input-group.tsx'
import { SearchIcon } from 'lucide-react'

interface DiscoverySearchProps {
  query: string
  page: number
  onSearch: (query: string) => void
  onPageChange: (page: number) => void
}

export function DiscoverySearch({ query, page, onSearch, onPageChange }: DiscoverySearchProps) {
  const [inputValue, setInputValue] = useState(query)

  useEffect(() => setInputValue(query), [query])

  function handleSearch(event: SyntheticEvent) {
    event.preventDefault()
    onSearch(inputValue.trim())
  }

  return (
    <div>
      <form onSubmit={handleSearch} className="flex max-w-2xl gap-3">
        <InputGroup>
          <InputGroupInput
            value={inputValue}
            onChange={(event) => setInputValue(event.target.value)}
            placeholder="Search series by title..."
            aria-label="Search series by title"
          />
          <InputGroupAddon align="inline-start">
            <SearchIcon className="text-muted-foreground" />
          </InputGroupAddon>
        </InputGroup>
        <Button type="submit">Search</Button>
      </form>

      {query && (
        <Suspense
          fallback={<p className="mt-14 text-sm text-muted-foreground">Searching series…</p>}
        >
          <SearchResults query={query} page={page} onPageChange={onPageChange} />
        </Suspense>
      )}
    </div>
  )
}

interface SearchResultsProps {
  query: string
  page: number
  onPageChange: (page: number) => void
}

function SearchResults({ query, page, onPageChange }: SearchResultsProps) {
  const { data } = useSuspenseQuery(searchSeriesQueryOptions(query, page))

  return (
    <section aria-labelledby="search-results-title" className="mt-14">
      <div className="mb-5 flex items-end justify-between gap-4">
        <div>
          <p className="mb-1 text-xs font-semibold tracking-[0.15em] text-muted-foreground uppercase">
            Search results
          </p>
          <h2
            id="search-results-title"
            className="text-2xl font-semibold tracking-[-0.035em] text-foreground"
          >
            Results for “{query}”
          </h2>
          <p className="mt-1 text-sm text-muted-foreground">{data.totalElements} series found</p>
        </div>
      </div>

      {data.items.length > 0 ? (
        <ul className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
          {data.items.map((item) => (
            <li key={item.extId}>
              <SeriesCard
                name={item.name || item.originalName || 'Untitled'}
                backdropUrl={item.backdropW500Url}
                description={item.overview}
                action={
                  item.extId && (
                    <AddToWatchlistButton
                      id={item.extId}
                      name={item.name || item.originalName || 'Untitled'}
                      alreadyAdded={item.isAlreadyAdded}
                    />
                  )
                }
              />
            </li>
          ))}
        </ul>
      ) : (
        <p className="rounded-xl border border-border bg-card px-5 py-8 text-sm text-muted-foreground">
          No series found. Try another title.
        </p>
      )}
      <PaginationControls
        className="mt-8"
        ariaLabel="Search result pages"
        page={data.page}
        totalPages={data.totalPages}
        onPageChange={onPageChange}
      />
    </section>
  )
}
