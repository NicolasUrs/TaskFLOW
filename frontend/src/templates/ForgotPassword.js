import React, { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import "../static/Form.css";

export default function ForgotPassword() {
  const nav = useNavigate();
  const [email, setEmail] = useState("");
  const [msg, setMsg] = useState("");
  const [err, setErr] = useState("");
  const [loading, setLoading] = useState(false);

  async function onSubmit(e) {
    e.preventDefault();
    setErr("");
    setMsg("");
    setLoading(true);

    try {
      const res = await fetch("http://localhost:8080/api/auth/forgot-password", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email }),
      });

      const text = await res.text();

      if (!res.ok) {
        setErr(text || "Request failed");
      } else {
        setMsg(text || "If the email exists, a reset link was sent.");
        setTimeout(() => nav("/login"), 1200);
      }
    } catch {
      setErr("Network error");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="form-wrap">
      <h2>Forgot password</h2>

      <form onSubmit={onSubmit} className="form-card">
        <input
          placeholder="Email"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          type="email"
          required
        />

        {err && <div className="error">{err}</div>}
        {msg && <div className="success">{msg}</div>}

        <button className="btn" type="submit" disabled={loading}>
          {loading ? "Sending..." : "Send reset link"}
        </button>
      </form>

      <p className="muted">
        <Link to="/login">Back to login</Link>
      </p>
    </div>
  );
}
