export function PolicyPage({ title, body }: { title: string; body: string }) {
  return (
    <div className="mx-auto max-w-3xl px-4 py-14 sm:px-6 lg:px-8">
      <h1 className="font-serif text-3xl font-semibold sm:text-4xl">{title}</h1>
      <p className="mt-5 text-sm leading-relaxed text-[var(--text-muted)]">{body}</p>
    </div>
  );
}
