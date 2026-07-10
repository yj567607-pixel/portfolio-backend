// src/api/client.js
// Central place for the API base URL so it's never hardcoded anywhere else.
// Set VITE_API_BASE_URL in your .env (local) and in Vercel/Netlify env settings (prod).

const BASE_URL = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080";

async function request(path, options = {}) {
  const res = await fetch(`${BASE_URL}${path}`, {
    headers: {
      "Content-Type": "application/json",
      ...(options.headers || {}),
    },
    ...options,
  });

  const body = await res.json().catch(() => null);

  if (!res.ok) {
    const message = body?.message || `Request failed with status ${res.status}`;
    throw new Error(message);
  }

  return body;
}

export const api = {
  submitContact: (data) =>
    request("/api/contact", {
      method: "POST",
      body: JSON.stringify(data),
    }),

  getProjects: () => request("/api/projects"),

  getFeaturedProjects: () => request("/api/projects/featured"),

  getProjectById: (id) => request(`/api/projects/${id}`),
};
