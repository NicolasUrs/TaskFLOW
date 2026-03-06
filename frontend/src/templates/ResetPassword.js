import React, { useMemo, useState } from "react";
import { Link, useNavigate, useLocation } from "react-router-dom";
import "../static/Form.css";

function useQuery() {
  const { search } = useLocation();
  return useMemo(() => new URLSearchParams(search), [search]);
}

export default function ResetPassword() {
  const nav = useNavigate();
  const query = useQuery();
  const token = query.get("token") || "";

  const [newPassword, setNewPassword] = useState("");
  const [confirm, setConfirm] = useState("");
  const [err, setErr] = useState("");
  const [msg, setMsg] = useState("");
  const [loading, setLoading] = useState(false);

  async function onSubmit(e) {
    e.preventDefault();
    setErr("");
    setMsg("");

    if (!token) {
      setErr("Invalid reset link (missing token).");
      return;
    }
    if (newPassword.length < 6) {
      setErr("Password must be at least 6 characters.");
      return;
    }
    if (newPassword !== confirm) {
      setErr("Passwords do not match.");
      return;
    }

    setLoading(true);
    try {
      const res = await fetch("http://localhost:8080/api/auth/reset-password", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ token, newPassword }),
      });

      const contentType = res.headers.get("content-type") || "";
      const payload = contentType.includes("application/json")
        ? await res.json()
        : await res.text();

      if (!res.ok) {
        const msgErr =
          typeof payload === "string" ? payload : payload?.message || "Reset failed";
        setErr(msgErr);
        return;
      }

      setMsg("Password updated. You can now log in.");
      setTimeout(() => nav("/login"), 1200);
    } catch {
      setErr("Network error");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="form-wrap">
      <h2>Reset password</h2>

      {!token && (
        <div className="error">
          Missing token in URL. Please request a new reset link.
        </div>
      )}

      <form onSubmit={onSubmit} className="form-card">
        <input
          placeholder="New password"
          value={newPassword}
          onChange={(e) => setNewPassword(e.target.value)}
          type="password"
          required
        />
        <input
          placeholder="Confirm new password"
          value={confirm}
          onChange={(e) => setConfirm(e.target.value)}
          type="password"
          required
        />

        {err && <div className="error">{err}</div>}
        {msg && <div className="success">{msg}</div>}

        <button className="btn" type="submit" disabled={loading || !token}>
          {loading ? "Updating..." : "Update password"}
        </button>
      </form>

      <p className="muted">
        <Link to="/login">Back to login</Link>
      </p>
    </div>
  );
}
