interface PosterProps {
  src: string | null
  alt: string
}

export function Poster({ src, alt }: PosterProps) {
  return (
    <>
      {src ? (
        <img
          src={src}
          alt={alt}
          loading="lazy"
          className="size-full object-cover transition-transform duration-200 group-hover:scale-[1.03]"
        />
      ) : (
        <div className="flex size-full items-center justify-center text-sm text-muted-foreground">
          <div className="grid size-full place-items-center text-[#536d52]" aria-hidden="true">
            <svg viewBox="0 0 48 48" fill="none" className="size-12 opacity-70">
              <rect
                x="7"
                y="10"
                width="34"
                height="28"
                rx="5"
                stroke="currentColor"
                strokeWidth="1.5"
              />
              <path
                d="m12 31 8-8 6 6 4-4 7 7"
                stroke="currentColor"
                strokeWidth="1.5"
                strokeLinecap="round"
                strokeLinejoin="round"
              />
              <circle cx="30" cy="18" r="3" stroke="currentColor" strokeWidth="1.5" />
            </svg>
          </div>
        </div>
      )}
    </>
  )
}
