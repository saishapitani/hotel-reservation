import React, { useEffect, useMemo, useState } from "react";

const API_BASE = import.meta.env.VITE_API_BASE ?? "http://localhost:8080/api";

/** ---------- small helpers (robust to backend field name variants) ---------- */
function asMoney(value) {
  const n = Number(
    value ??
      // common alternates we saw during refactors
      value?.basePrice ??
      value?.price
  );
  if (Number.isFinite(n)) return `$${n.toFixed(2)}`;
  return "—";
}

function pickRoomTypeName(r) {
  // support both DTOs {roomTypeName, roomTypeCode} and nested {roomType:{name, code}}
  return (
    r.roomTypeName ??
    r.room_type_name ??
    r?.roomType?.name ??
    r?.room_type?.name ??
    r.typeName ??
    r.name ??
    "(Unknown)"
  );
}
function pickRoomTypeCode(r) {
  return (
    r.roomTypeCode ??
    r.room_type_code ??
    r?.roomType?.code ??
    r?.room_type?.code ??
    r.code ??
    ""
  );
}
function pickBasePrice(r) {
  return r.basePrice ?? r.base_price ?? r.price;
}
function pickTotalRooms(r) {
  return r.totalRooms ?? r.total_rooms ?? r.capacity ?? 0;
}

/** --------------------------------- App --------------------------------- */
export default function App() {
  const [status, setStatus] = useState("Checking...");
  const [zip, setZip] = useState("");
  const [hotels, setHotels] = useState([]);
  const [selectedHotel, setSelectedHotel] = useState(null);
  const [rooms, setRooms] = useState([]);

  // health
  useEffect(() => {
    fetch(`${API_BASE}/health`)
      .then((r) => setStatus(r.ok ? "Backend reachable ✅" : "Backend error ❌"))
      .catch(() => setStatus("Backend error ❌"));
  }, []);

  // search
  async function searchHotels() {
    setSelectedHotel(null);
    setRooms([]);
    const url = new URL(`${API_BASE}/hotels/search`);
    url.searchParams.set("zipcode", zip.trim());
    const res = await fetch(url.toString());
    if (!res.ok) {
      alert("Search failed");
      return;
    }
    setHotels(await res.json());
  }

  // select a hotel -> load its room offerings
  async function selectHotel(h) {
    setSelectedHotel(h);
    setRooms([]);
    const res = await fetch(`${API_BASE}/hotels/${h.id}/rooms`);
    if (!res.ok) {
      alert("Load rooms failed");
      return;
    }
    const data = await res.json();
    setRooms(Array.isArray(data) ? data : []);
  }

  return (
    <div style={{ fontFamily: "system-ui", padding: 24, maxWidth: 980, margin: "0 auto" }}>
      <h1>Hotel Reservation</h1>

      <div style={{ background: "#f6f6f6", padding: 12, borderRadius: 8, marginBottom: 16 }}>
        <div>API base: <code>{API_BASE}</code></div>
        <div>Status: {status}</div>
      </div>

      <AuthPanel />

      <hr style={{ margin: "24px 0" }} />

      <h2>Find a hotel by ZIP</h2>
      <div style={{ display: "flex", gap: 8, marginBottom: 12 }}>
        <input
          value={zip}
          onChange={(e) => setZip(e.target.value)}
          placeholder="e.g. 20147"
          style={{ padding: 8, flex: 1 }}
          inputMode="numeric"
        />
        <button onClick={searchHotels} disabled={!zip.trim()}>Search</button>
      </div>

      {hotels.length > 0 && (
        <div>
          <h3>Hotels</h3>
          <ul>
            {hotels.map((h) => (
              <li key={h.id} style={{ marginBottom: 6 }}>
                <button onClick={() => selectHotel(h)}>{h.name}</button>{" "}
                — {h.city}, {h.state} {h.zipcode}
              </li>
            ))}
          </ul>
        </div>
      )}

      {selectedHotel && (
        <RoomsTable
          hotel={selectedHotel}
          rooms={rooms}
          onReserve={async (roomId, payload) => {
            const ok = await reserve(roomId, payload);
            if (ok) alert("Reserved ✅");
          }}
        />
      )}

      <hr style={{ margin: "24px 0" }} />
      <MyReservations />
    </div>
  );
}

/** ------------------------------- AuthPanel ------------------------------ */
function AuthPanel() {
  const [email, setEmail] = useState("demo@me.com");
  const [password, setPassword] = useState("Secret123!");
  const [msg, setMsg] = useState("");
  const token = localStorage.getItem("token");

  async function doRegister() {
    const res = await fetch(`${API_BASE}/auth/register`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ email, password, fullName: "Demo User" }),
    });
    setMsg(res.ok ? "Registered ✅" : "Register failed ❌");
  }
  async function doLogin() {
    const res = await fetch(`${API_BASE}/auth/login`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ email, password }),
    });
    if (!res.ok) {
      setMsg("Login failed ❌");
      return;
    }
    const data = await res.json();
    localStorage.setItem("token", data.token);
    setMsg("Logged in ✅");
  }
  function doLogout() {
    localStorage.removeItem("token");
    setMsg("Logged out ✅");
  }

  return (
    <div style={{ background: "#f6f6f6", padding: 12, borderRadius: 8 }}>
      <h3>Login / Register</h3>
      <div style={{ display: "flex", gap: 8, flexWrap: "wrap" }}>
        <input
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          placeholder="email"
          style={{ padding: 8, minWidth: 220 }}
        />
        <input
          type="password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          placeholder="password"
          style={{ padding: 8, minWidth: 180 }}
        />
        <button onClick={doLogin}>Login</button>
        <button onClick={doRegister}>Register</button>
        <button onClick={doLogout} disabled={!token}>
          Logout
        </button>
      </div>
      <div style={{ marginTop: 6, color: "#555" }}>{msg}</div>
    </div>
  );
}

/** ------------------------------- RoomsTable ----------------------------- */
function RoomsTable({ hotel, rooms, onReserve }) {
  // a tiny inline reserve form per row
  const [drafts, setDrafts] = useState({}); // roomId -> {checkIn, checkOut, noOfGuests}

  function updateDraft(id, patch) {
    setDrafts((d) => ({ ...d, [id]: { ...d[id], ...patch } }));
  }

  return (
    <div style={{ marginTop: 16 }}>
      <h3>Rooms at {hotel.name}</h3>
      <table cellPadding="8" style={{ borderCollapse: "collapse", width: "100%" }}>
        <thead>
          <tr>
            <th align="left">Room Type</th>
            <th align="right">Price</th>
            <th align="right">Total Rooms</th>
            <th align="left">Dates</th>
            <th align="right">Guests</th>
            <th align="right">Reserve</th>
          </tr>
        </thead>
        <tbody>
          {rooms.map((r) => {
            const id = r.id ?? r.hotelRoomId ?? r.hotel_room_id;
            const typeLabel = pickRoomTypeCode(r)
              ? `${pickRoomTypeName(r)} (${pickRoomTypeCode(r)})`
              : pickRoomTypeName(r);

            const draft = drafts[id] ?? {
              checkIn: "",
              checkOut: "",
              noOfGuests: 1,
            };

            return (
              <tr key={id} style={{ borderTop: "1px solid #eee" }}>
                <td>{typeLabel}</td>
                <td align="right">{asMoney(pickBasePrice(r))}</td>
                <td align="right">{pickTotalRooms(r)}</td>
                <td>
                  <div style={{ display: "flex", gap: 6 }}>
                    <input
                      type="date"
                      value={draft.checkIn}
                      onChange={(e) => updateDraft(id, { checkIn: e.target.value })}
                    />
                    <span>→</span>
                    <input
                      type="date"
                      value={draft.checkOut}
                      onChange={(e) => updateDraft(id, { checkOut: e.target.value })}
                    />
                  </div>
                </td>
                <td align="right">
                  <input
                    type="number"
                    min={1}
                    value={draft.noOfGuests}
                    onChange={(e) => updateDraft(id, { noOfGuests: Number(e.target.value || 1) })}
                    style={{ width: 70 }}
                  />
                </td>
                <td align="right">
                  <button
                    onClick={() => onReserve(id, draft)}
                    disabled={!draft.checkIn || !draft.checkOut}
                  >
                    Reserve
                  </button>
                </td>
              </tr>
            );
          })}
          {rooms.length === 0 && (
            <tr>
              <td colSpan={6} style={{ color: "#777", padding: 16 }}>
                No room offerings available for this hotel.
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  );
}

/** ---------------------------- Reservations tab -------------------------- */
function MyReservations() {
  const [tab, setTab] = useState("ACTIVE");
  const [rows, setRows] = useState([]);

  const token = useMemo(() => localStorage.getItem("token"), [localStorage.getItem("token")]);

  async function load() {
    const t = localStorage.getItem("token");
    if (!t) {
      setRows([]);
      return;
    }
    const res = await fetch(`${API_BASE}/me/reservations?status=${tab}`, {
      headers: { Authorization: `Bearer ${t}` },
    });
    setRows(res.ok ? await res.json() : []);
  }
  useEffect(() => {
    load();
  }, [tab]);

  async function cancel(id) {
    const t = localStorage.getItem("token");
    const res = await fetch(`${API_BASE}/me/reservations/${id}/cancel`, {
      method: "POST",
      headers: { Authorization: `Bearer ${t}` },
    });
    if (res.ok) load();
    else alert("Cancel failed");
  }

  return (
    <div>
      <h2>My Reservations</h2>
      <div style={{ display: "flex", gap: 8, marginBottom: 8 }}>
        <button onClick={() => setTab("ACTIVE")} disabled={tab === "ACTIVE"}>
          Active
        </button>
        <button onClick={() => setTab("INACTIVE")} disabled={tab === "INACTIVE"}>
          Inactive
        </button>
        <button onClick={load}>Refresh</button>
      </div>
      {rows.length === 0 ? (
        <p>No reservations.</p>
      ) : (
        <table cellPadding="8" style={{ borderCollapse: "collapse", width: "100%" }}>
          <thead>
            <tr>
              <th align="left">Hotel</th>
              <th align="left">Room</th>
              <th align="left">Status</th>
              <th align="left">Dates</th>
              <th align="right">Guests</th>
              <th align="right">Actions</th>
            </tr>
          </thead>
          <tbody>
            {rows.map((r) => (
              <tr key={r.id} style={{ borderTop: "1px solid #eee" }}>
                <td>{r.hotelName ?? r.hotel_name}</td>
                <td>{r.roomTypeName ?? r.room_type_name}</td>
                <td>{r.status}</td>
                <td>
                  {(r.checkIn ?? r.check_in) || ""} → {(r.checkOut ?? r.check_out) || ""}
                </td>
                <td align="right">{r.noOfGuests ?? r.no_of_guests}</td>
                <td align="right">
                  {tab === "ACTIVE" && <button onClick={() => cancel(r.id)}>Cancel</button>}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}

/** ------------------------------- API call ------------------------------- */
async function reserve(roomId, { checkIn, checkOut, noOfGuests }) {
  const token = localStorage.getItem("token");
  if (!token) {
    alert("Login first");
    return false;
  }
  const res = await fetch(`${API_BASE}/me/reservations`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      Authorization: `Bearer ${token}`,
    },
    body: JSON.stringify({
      hotelRoomId: roomId, // backend expects Long id
      checkIn,
      checkOut,
      noOfGuests,
    }),
  });
  if (!res.ok) {
    const text = await res.text().catch(() => "");
    console.error("Reserve failed:", res.status, text);
  }
  return res.ok;
}
