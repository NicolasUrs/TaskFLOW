import React, { useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import { api } from "../api";
import { clearAuth, getAuth } from "../auth";
import AppointmentForm from "./AppointmentForm";
import "../static/Dashboard.css";
import Navbar from "../templates/Navbar";

export default function Dashboard() {
  const nav = useNavigate();
  const { email, role } = getAuth();

  const [items, setItems] = useState([]);
  const [showNew, setShowNew] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [editingValue, setEditingValue] = useState("");
  const [loading, setLoading] = useState(true);
  const [err, setErr] = useState("");
  const [message, setMessage] = useState("");

  // --- Notifications (UI toasts + optional OS notifications)
  const [alerts, setAlerts] = useState([]);
  const [notifEnabled, setNotifEnabled] = useState(
    typeof Notification !== "undefined" && Notification.permission === "granted"
  );

  // -------------------------------
  // Reminder prefs per appointment
  // -------------------------------
  const DEFAULT_PREFS = useMemo(
    () => ({ d1: false, h12: false, h1: true, m15: true }),
    []
  );

  const [prefsByAppt, setPrefsByAppt] = useState(() => {
    try {
      return (
        JSON.parse(localStorage.getItem("reminderPrefsByAppointment") || "null") ||
        {}
      );
    } catch {
      return {};
    }
  });

  // persist prefs map
  useEffect(() => {
    localStorage.setItem("reminderPrefsByAppointment", JSON.stringify(prefsByAppt));
  }, [prefsByAppt]);

  function getPrefsFor(apptId) {
    return prefsByAppt[apptId] || DEFAULT_PREFS;
  }

  function setPrefsFor(apptId, nextPrefs) {
    setPrefsByAppt((prev) => ({ ...prev, [apptId]: nextPrefs }));
  }

  function removePrefsFor(apptId) {
    setPrefsByAppt((prev) => {
      const copy = { ...prev };
      delete copy[apptId];
      return copy;
    });
  }

  function prefsLabel(p) {
    const parts = [];
    if (p.d1) parts.push("1d");
    if (p.h12) parts.push("12h");
    if (p.h1) parts.push("1h");
    if (p.m15) parts.push("15m");
    return parts.length ? parts.join(", ") : "none";
  }

  // --------------------------------
  // Notified milestones (dedupe)
  // --------------------------------
  function loadNotifiedSet() {
    try {
      return new Set(
        JSON.parse(localStorage.getItem("notifiedAppointmentMilestones") || "[]")
      );
    } catch {
      return new Set();
    }
  }

  function saveNotifiedSet(set) {
    localStorage.setItem(
      "notifiedAppointmentMilestones",
      JSON.stringify(Array.from(set))
    );
  }

  function addAlerts(newAlerts) {
    if (!newAlerts.length) return;

    // Optional OS notifications
    if (typeof Notification !== "undefined" && Notification.permission === "granted") {
      for (const a of newAlerts) {
        try {
          new Notification(a.title, { body: a.text });
        } catch {
          // ignore
        }
      }
    }

    // UI toasts
    setAlerts((prev) => [...newAlerts, ...prev].slice(0, 5));
  }

  function parseDateTime(s) {
    // If backend returns "YYYY-MM-DD HH:mm:ss", convert to ISO-like
    if (typeof s === "string" && s.includes(" ") && !s.includes("T")) {
      return new Date(s.replace(" ", "T"));
    }
    return new Date(s);
  }

  // Load appointments from backend
  async function load() {
    setLoading(true);
    setErr("");
    try {
      const data = await api("/api/appointments");
      setItems(data);
    } catch (e) {
      console.error("Load error:", e);
      setErr("Could not load appointments");
    } finally {
      setLoading(false);
    }
  }

  // Add new appointment
  async function addAppointment(payload) {
    try {
      await api("/api/appointments", {
        method: "POST",
        body: {
          user: { id: 0, name: "N/A", email },
          service: payload.service,
          dateTime: payload.dateTime,
        },
      });

      setShowNew(false);
      await load();
      showTempMessage("Appointment added successfully!");
    } catch (e) {
      console.error("Add appointment error:", e);
      alert("Failed to add appointment");
    }
  }

  // Delete appointment
  async function remove(id) {
    try {
      await api(`/api/appointments/${id}`, { method: "DELETE" });
      removePrefsFor(id);
      await load();
      showTempMessage("Appointment deleted!");
    } catch (e) {
      console.error("Delete error:", e);
      alert("Delete failed");
    }
  }

  // Update appointment
  async function updateAppointment(id, newDateTime) {
    try {
      await api(`/api/appointments/${id}`, {
        method: "PUT",
        body: { dateTime: newDateTime },
      });

      await load();
      showTempMessage("Appointment updated successfully!");
    } catch (e) {
      console.error("Update error:", e);
      alert("Update failed (permission?)");
    }
  }

  function showTempMessage(msg) {
    setMessage(msg);
    setTimeout(() => setMessage(""), 2500);
  }

  function logout() {
    clearAuth();
    nav("/login");
  }

  useEffect(() => {
    load();
  }, []);

  // Poll notifications (uses per-appointment prefs)
  useEffect(() => {
    let alive = true;

    async function pollNotifications() {
      try {
        const data = await api("/api/appointments");
        if (!alive) return;

        const now = new Date();
        const notified = loadNotifiedSet();
        const newAlerts = [];

        const WINDOW_MIN = 5;

        for (const ap of data) {
          const when = parseDateTime(ap.dateTime);
          if (Number.isNaN(when.getTime())) continue;

          const diffMin = (when - now) / 60000;
          if (diffMin < 0) continue;

          const prefs = getPrefsFor(ap.id);

          const milestones = [
            prefs.d1 ? { min: 24 * 60, key: "1d", label: "in 1 day" } : null,
            prefs.h12 ? { min: 12 * 60, key: "12h", label: "in 12 hours" } : null,
            prefs.h1 ? { min: 60, key: "1h", label: "in 1 hour" } : null,
            prefs.m15 ? { min: 15, key: "15m", label: "in 15 minutes" } : null,
          ].filter(Boolean);

          for (const m of milestones) {
            const hit = diffMin <= m.min && diffMin > m.min - WINDOW_MIN;
            if (!hit) continue;

            const milestoneKey = `${ap.id}|${m.key}`;
            if (notified.has(milestoneKey)) continue;

            notified.add(milestoneKey);

            newAlerts.push({
              id: milestoneKey,
              title: "Appointment reminder",
              text: `${ap.service || "Appointment"} ${m.label} (${when.toLocaleString()})`,
            });
          }
        }

        if (newAlerts.length) {
          saveNotifiedSet(notified);
          addAlerts(newAlerts);
        }
      } catch {
        // ignore polling errors
      }
    }

    pollNotifications();
    const t = setInterval(pollNotifications, 60_000);

    return () => {
      alive = false;
      clearInterval(t);
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [prefsByAppt, DEFAULT_PREFS]);

  async function enableNotifications() {
    if (typeof Notification === "undefined") {
      alert("Notifications are not supported in this browser.");
      return;
    }
    const perm = await Notification.requestPermission();
    setNotifEnabled(perm === "granted");
    if (perm !== "granted") {
      alert("Notifications were not enabled.");
    } else {
      showTempMessage("Notifications enabled!");
    }
  }

  function togglePref(apptId, key) {
    const p = getPrefsFor(apptId);
    setPrefsFor(apptId, { ...p, [key]: !p[key] });
  }

  function pillStyle(active) {
    return {
      padding: "6px 10px",
      borderRadius: 999,
      border: active ? "1px solid rgba(255,255,255,0.22)" : "1px solid rgba(255,255,255,0.10)",
      background: active ? "rgba(99,102,241,0.18)" : "rgba(255,255,255,0.04)",
      cursor: "pointer",
      fontSize: 12,
      fontWeight: 700,
      userSelect: "none",
    };
  }

  return (
    <div className="dash">
      <Navbar user={{ email, role }} onLogout={logout} />

      {/* Toast notifications (top-right) */}
      <div
        style={{
          position: "fixed",
          top: 16,
          right: 16,
          zIndex: 9999,
          display: "grid",
          gap: 10,
        }}
      >
        {alerts.map((a) => (
          <div
            key={a.id}
            style={{
              background: "rgba(20, 24, 28, 0.92)",
              color: "#e9eef5",
              border: "1px solid rgba(255,255,255,0.12)",
              padding: 12,
              borderRadius: 12,
              minWidth: 320,
              backdropFilter: "blur(8px)",
              boxShadow: "0 12px 30px rgba(0,0,0,0.35)",
            }}
          >
            <div style={{ fontWeight: 700, fontSize: 14 }}>{a.title}</div>
            <div style={{ fontSize: 13, marginTop: 6, opacity: 0.9 }}>{a.text}</div>
            <button
              className="btn outline"
              style={{ marginTop: 10, padding: "6px 10px" }}
              onClick={() => setAlerts((prev) => prev.filter((x) => x.id !== a.id))}
            >
              Dismiss
            </button>
          </div>
        ))}
      </div>

      <main className="content">
        <div className="header-row">
          <h2>Appointments</h2>

          <div style={{ display: "flex", gap: 10 }}>
            <button className="btn outline" onClick={enableNotifications}>
              {notifEnabled ? "Notifications enabled" : "Enable notifications"}
            </button>

            <button className="btn" onClick={() => setShowNew(true)}>
              + Add
            </button>
          </div>
        </div>

        {message && <div className="success">{message}</div>}
        {loading && <div className="muted">Loading…</div>}
        {err && <div className="error">{err}</div>}

        <div className="grid">
          {items.map((a) => {
            const prefs = getPrefsFor(a.id);

            return (
              <div className="card" key={a.id} style={{ position: "relative" }}>
                <div className="title">{a.service || "—"}</div>
                <div className="meta">{a.dateTime}</div>
                <div className="small">
                  by: {a.createdBy || a?.user?.email || "unknown"}
                </div>

                {/* CLICK toggles (no dropdown) */}
                <div
                  style={{
                    marginTop: 10,
                    padding: 10,
                    borderRadius: 12,
                    border: "1px solid rgba(255,255,255,0.10)",
                    background: "rgba(255,255,255,0.03)",
                  }}
                >
                  <div style={{ fontSize: 13, opacity: 0.9, marginBottom: 8 }}>
                    <span style={{ fontWeight: 700 }}>Reminders:</span>{" "}
                    <span>{prefsLabel(prefs)}</span>
                  </div>

                  <div style={{ display: "flex", gap: 10, flexWrap: "wrap" }}>
                    <span
                      role="button"
                      tabIndex={0}
                      style={pillStyle(!!prefs.d1)}
                      onClick={() => togglePref(a.id, "d1")}
                      onKeyDown={(e) => e.key === "Enter" && togglePref(a.id, "d1")}
                      title="Toggle 1 day reminder"
                    >
                      1d
                    </span>

                    <span
                      role="button"
                      tabIndex={0}
                      style={pillStyle(!!prefs.h12)}
                      onClick={() => togglePref(a.id, "h12")}
                      onKeyDown={(e) => e.key === "Enter" && togglePref(a.id, "h12")}
                      title="Toggle 12 hours reminder"
                    >
                      12h
                    </span>

                    <span
                      role="button"
                      tabIndex={0}
                      style={pillStyle(!!prefs.h1)}
                      onClick={() => togglePref(a.id, "h1")}
                      onKeyDown={(e) => e.key === "Enter" && togglePref(a.id, "h1")}
                      title="Toggle 1 hour reminder"
                    >
                      1h
                    </span>

                    <span
                      role="button"
                      tabIndex={0}
                      style={pillStyle(!!prefs.m15)}
                      onClick={() => togglePref(a.id, "m15")}
                      onKeyDown={(e) => e.key === "Enter" && togglePref(a.id, "m15")}
                      title="Toggle 15 minutes reminder"
                    >
                      15m
                    </span>
                  </div>

                  <div style={{ marginTop: 8, fontSize: 12, opacity: 0.85 }}>
                    Click to enable/disable. Saved automatically.
                  </div>
                </div>

                <div className="row" style={{ marginTop: 12 }}>
                  {editingId !== a.id ? (
                    <>
                      <button
                        className="btn outline"
                        onClick={() => {
                          setEditingId(a.id);
                          setEditingValue(a.dateTime?.slice(0, 16) || "");
                        }}
                      >
                        Edit
                      </button>

                      <button className="btn danger" onClick={() => remove(a.id)}>
                        Delete
                      </button>
                    </>
                  ) : (
                    <>
                      <input
                        type="datetime-local"
                        value={editingValue}
                        onChange={(e) => setEditingValue(e.target.value)}
                      />

                      <button
                        className="btn"
                        onClick={() => {
                          if (!editingValue) {
                            return alert("Please select a valid date/time");
                          }
                          updateAppointment(a.id, editingValue);
                          setEditingId(null);
                          setEditingValue("");
                        }}
                      >
                        Save
                      </button>

                      <button
                        className="btn outline"
                        onClick={() => {
                          setEditingId(null);
                          setEditingValue("");
                        }}
                      >
                        Cancel
                      </button>
                    </>
                  )}
                </div>
              </div>
            );
          })}
        </div>
      </main>

      {showNew && (
        <AppointmentForm onSubmit={addAppointment} onClose={() => setShowNew(false)} />
      )}
    </div>
  );
}