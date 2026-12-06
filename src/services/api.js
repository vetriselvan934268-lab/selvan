const API_BASE_URL = import.meta.env.VITE_API_URL || "http://localhost:8080";

async function request(path, { token, ...options } = {}) {
  let response;
  try {
    response = await fetch(`${API_BASE_URL}${path}`, {
      ...options,
      headers: {
        "Content-Type": "application/json",
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
        ...options.headers,
      },
    });
  } catch {
    throw new Error("Cannot reach the EduShild API. The backend may not be configured yet.");
  }

  const body = await response.json().catch(() => null);
  if (!response.ok) {
    throw new Error(body?.message || `Request failed (${response.status}).`);
  }
  return body;
}

export const api = {
  adminLogin: (data) => request("/api/auth/admin/login", { method: "POST", body: JSON.stringify(data) }),
  requestStudentCode: (data) => request("/api/auth/student/request-code", { method: "POST", body: JSON.stringify(data) }),
  verifyStudentCode: (data) => request("/api/auth/student/verify-code", { method: "POST", body: JSON.stringify(data) }),
  listStudents: (token) => request("/api/admin/students", { token }),
  registerStudent: (token, data) => request("/api/admin/students", { token, method: "POST", body: JSON.stringify(data) }),
  updateProgress: (token, id, data) => request(`/api/admin/students/${id}/progress`, { token, method: "PUT", body: JSON.stringify(data) }),
  myProgress: (token) => request("/api/student/me", { token }),
  askQuestion: (token, question) => request("/api/student/ask", { token, method: "POST", body: JSON.stringify({ question }) }),
};
