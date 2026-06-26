const API_BASE =
  import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api";

export function apiClient(token) {
  return async function request(path, options = {}) {
    const res = await fetch(`${API_BASE}${path}`, {
      ...options,
      headers: {
        "Content-Type": "application/json",
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
        ...(options.headers || {}),
      },
    });

    const text = await res.text();
    let data = null;

    try {
      data = text ? JSON.parse(text) : null;
    } catch {
      data = { message: text };
    }

    if (!res.ok) {
      throw new Error(
        data?.message ||
          data?.error ||
          data?.details ||
          JSON.stringify(data) ||
          "Request failed",
      );
    }

    return data;
  };
}
