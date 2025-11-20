export async function api(url, opts = {}) {
  const token = localStorage.getItem("token");

  // Set headers
  const headers = {
    "Content-Type": "application/json",
    ...(token ? { Authorization: "Bearer " + token } : {}),
    ...opts.headers, // permite adăugarea de headere suplimentare
  };

  const options = {
    method: opts.method || "GET",
    headers,
    body: opts.body ? JSON.stringify(opts.body) : undefined,
  };

  // Prefix URL's without any full domain
  const fullUrl = url.startsWith("http")
    ? url
    : `http://localhost:8080${url}`;

  //Execute the request
  const res = await fetch(fullUrl, options);

  //if not ok(404,500 etc.)
  if (!res.ok) {
    const text = await res.text();
    throw new Error(text || res.statusText);
  }

  try {
    return await res.json();
  } catch {
    return null;
  }
}
