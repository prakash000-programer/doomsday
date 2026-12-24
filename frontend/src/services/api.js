const BASE_URL = '/api/v1';

/** An error with the message and field errors sent by the backend (see ApiError.java). */
export class ApiError extends Error {
  constructor(message, status, fieldErrors = {}) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

export async function request(path, { method = 'GET', body } = {}) {
  let response;
  try {
    response = await fetch(BASE_URL + path, {
      method,
      headers: body ? { 'Content-Type': 'application/json' } : undefined,
      body: body ? JSON.stringify(body) : undefined,
    });
  } catch {
    throw new ApiError('Cannot reach the server. Check your connection, then try again.', 0);
  }

  if (response.status === 204) {
    return null;
  }
  const data = await response.json().catch(() => null);
  if (!response.ok) {
    // Without a JSON body the answer came from the proxy, which means the backend is not running.
    const fallback = 'The backend is not answering. Check that it is running, then try again.';
    throw new ApiError(data?.message ?? fallback, response.status, data?.fieldErrors);
  }
  return data;
}
