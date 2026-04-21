export type ApiError = {
  timestamp: string
  status: number
  error: string
  message: string
  path: string
  fieldErrors: Record<string, string>
}

async function parseJsonSafe(res: Response) {
  const text = await res.text()
  return text ? JSON.parse(text) : null
}

export async function api<T>(path: string, init?: RequestInit): Promise<T> {
  const res = await fetch(path, {
    ...init,
    headers: {
      'Content-Type': 'application/json',
      ...(init?.headers ?? {}),
    },
  })

  if (!res.ok) {
    const body = (await parseJsonSafe(res)) as ApiError | null
    const msg = body?.message ?? `${res.status} ${res.statusText}`
    throw new Error(msg)
  }

  return (await parseJsonSafe(res)) as T
}

