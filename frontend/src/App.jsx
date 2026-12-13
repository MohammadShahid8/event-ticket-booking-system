
import { useEffect, useState } from "react";
import {
  Link,
  Navigate,
  Route,
  Routes,
  useNavigate,
} from "react-router-dom";
import api from "./services/api";

function formatDate(value) {
  if (!value) return "Date to be announced";
  return new Date(value).toLocaleString("en-IN", {
    day: "2-digit",
    month: "short",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  });
}

function getEventDate(value) {
  if (!value) return { day: "--", month: "TBA" };
  const date = new Date(value);
  return {
    day: date.toLocaleDateString("en-IN", { day: "2-digit" }),
    month: date.toLocaleDateString("en-IN", { month: "short" }),
  };
}

function AuthPage({ onLogin }) {
  const [isRegister, setIsRegister] = useState(false);
  const [form, setForm] = useState({
    name: "",
    email: "",
    password: "",
  });
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setLoading(true);

    try {
      const endpoint = isRegister ? "/auth/register" : "/auth/login";
      const response = await api.post(endpoint, form);
      onLogin(response.data);
      navigate("/");
    } catch (err) {
      setError(
        typeof err.response?.data === "string"
          ? err.response.data
          : err.response?.data?.message || "Authentication failed. Please try again."
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <main className="auth-page">
      <section className="auth-visual">
        <Link to="/" className="auth-brand">
          <span className="brand-mark">E</span>
          <span>evently</span>
        </Link>

        <div className="auth-visual-content">
          <span className="eyebrow light-eyebrow">EXPERIENCES THAT MATTER</span>
          <h1>Make room for moments worth remembering.</h1>
          <p>
            Discover inspiring events, connect with people and make every
            experience count.
          </p>
          <div className="auth-visual-bottom">
            <span className="visual-dot" />
            Your next great experience starts here.
          </div>
        </div>

        <div className="auth-decoration auth-decoration-one" />
        <div className="auth-decoration auth-decoration-two" />
      </section>

      <section className="auth-form-side">
        <div className="auth-form-wrap">
          <div className="mobile-auth-brand">
            <span className="brand-mark">E</span>
            <span>evently</span>
          </div>

          <span className="eyebrow">
            {isRegister ? "GET STARTED" : "WELCOME BACK"}
          </span>
          <h2>{isRegister ? "Create your account" : "Sign in to Evently"}</h2>
          <p className="auth-subtitle">
            {isRegister
              ? "Join us and discover experiences made for you."
              : "Good to see you again. Enter your details below."}
          </p>

          <form className="auth-form" onSubmit={handleSubmit}>
            {isRegister && (
              <label className="field-label">
                Full name
                <input
                  type="text"
                  placeholder="Enter your full name"
                  value={form.name}
                  onChange={(e) => setForm({ ...form, name: e.target.value })}
                  required
                />
              </label>
            )}

            <label className="field-label">
              Email address
              <input
                type="email"
                placeholder="you@example.com"
                value={form.email}
                onChange={(e) => setForm({ ...form, email: e.target.value })}
                required
              />
            </label>

            <label className="field-label">
              Password
              <input
                type="password"
                placeholder="Minimum 8 characters"
                value={form.password}
                onChange={(e) => setForm({ ...form, password: e.target.value })}
                minLength={8}
                required
              />
            </label>

            {error && <p className="alert alert-error">{error}</p>}

            <button className="primary-button auth-submit" type="submit" disabled={loading}>
              {loading
                ? "Please wait..."
                : isRegister
                  ? "Create account"
                  : "Sign in"}
              <span aria-hidden="true">→</span>
            </button>
          </form>

          <p className="auth-switch">
            {isRegister ? "Already have an account?" : "New to Evently?"}
            <button
              type="button"
              className="inline-link"
              onClick={() => {
                setIsRegister(!isRegister);
                setError("");
              }}
            >
              {isRegister ? "Sign in" : "Create an account"}
            </button>
          </p>
          <p className="auth-footnote">A better way to discover what’s happening.</p>
        </div>
      </section>
    </main>
  );
}

function EventsPage({ auth }) {
  const [events, setEvents] = useState([]);
  const [search, setSearch] = useState("");
  const [quantities, setQuantities] = useState({});
  const [message, setMessage] = useState("");
  const [messageType, setMessageType] = useState("success");
  const [loading, setLoading] = useState(true);

  const loadEvents = async () => {
    setLoading(true);
    try {
      const response = await api.get("/events/upcoming");
      setEvents(response.data);
    } catch {
      setMessageType("error");
      setMessage("Unable to load events. Please try again.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadEvents();
  }, []);

  const searchEvents = async (e) => {
    e.preventDefault();
    setMessage("");
    setLoading(true);

    try {
      if (!search.trim()) {
        await loadEvents();
        return;
      }

      const response = await api.get("/events/search", {
        params: { name: search },
      });
      setEvents(response.data);
    } catch {
      setMessageType("error");
      setMessage("Event search failed. Please try again.");
    } finally {
      setLoading(false);
    }
  };

  const clearSearch = () => {
    setSearch("");
    setMessage("");
    loadEvents();
  };

  const bookTickets = async (eventId) => {
    setMessage("");

    try {
      const ticketCount = Number(quantities[eventId] || 1);

      await api.post("/bookings", {
        eventId,
        ticketCount,
      });

      setMessageType("success");
      setMessage("Your tickets have been booked successfully!");
      loadEvents();
    } catch (err) {
      setMessageType("error");
      setMessage(
        err.response?.data?.message || "Unable to book tickets. Please try again."
      );
    }
  };

  return (
    <main className="site-main">
      <section className="events-hero">
        <div className="hero-content">
          <span className="eyebrow light-eyebrow">
            DISCOVER · CONNECT · EXPERIENCE
          </span>
          <h1>Find your next <span>great experience.</span></h1>
          <p>
            From inspiring meetups to unforgettable gatherings, discover
            events that bring people together.
          </p>
          <a href="#explore-events" className="hero-link">
            Explore upcoming events <span>↓</span>
          </a>
        </div>
        <div className="hero-art" aria-hidden="true">
          <div className="hero-orbit orbit-one" />
          <div className="hero-orbit orbit-two" />
          <div className="hero-glow" />
          <div className="hero-floating-card floating-card-top">
            <span className="floating-icon">✦</span>
            <span>Discover something new</span>
          </div>
          <div className="hero-floating-card floating-card-bottom">
            <span className="floating-check">✓</span>
            <span>Make memories together</span>
          </div>
        </div>
        <div className="hero-bottom-line">
          <span>YOUR CITY. YOUR PEOPLE. YOUR MOMENT.</span>
          <span>SCROLL TO EXPLORE ↓</span>
        </div>
      </section>

      <section className="events-section" id="explore-events">
        <div className="section-heading">
          <div>
            <span className="eyebrow">CURATED FOR YOU</span>
            <h2>Explore events</h2>
            <p>Find something exciting happening around you.</p>
          </div>
          <div className="event-count">
            <strong>{events.length.toString().padStart(2, "0")}</strong>
            <span>EVENTS</span>
          </div>
        </div>

        <form className="event-search" onSubmit={searchEvents}>
          <span className="search-icon" aria-hidden="true">⌕</span>
          <input
            type="text"
            placeholder="Search by event name..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
          {search && (
            <button type="button" className="clear-search" onClick={clearSearch}>
              Clear
            </button>
          )}
          <button type="submit" className="primary-button search-button">
            Search <span>→</span>
          </button>
        </form>

        {message && (
          <p className={`alert ${messageType === "error" ? "alert-error" : "alert-success"}`}>
            {message}
          </p>
        )}

        {loading ? (
          <div className="empty-state">
            <div className="loader" />
            <p>Finding great events for you...</p>
          </div>
        ) : events.length > 0 ? (
          <div className="event-grid">
            {events.map((event, index) => {
              const date = getEventDate(event.eventDateTime);
              return (
                <article className="event-card" key={event.id}>
                  <div className={`event-cover event-cover-${index % 4}`}>
                    <span className="cover-kicker">FEATURED EXPERIENCE</span>
                    <span className="cover-symbol" aria-hidden="true">
                      {["✦", "◈", "✳", "◇"][index % 4]}
                    </span>
                    <div className="cover-bottom">
                      <span>{event.venue || "Event venue"}</span>
                      <span className="cover-date">
                        <strong>{date.day}</strong>
                        {date.month}
                      </span>
                    </div>
                  </div>

                  <div className="event-card-body">
                    <div className="event-card-topline">
                      <span className="event-status">{event.status || "UPCOMING"}</span>
                      <span className="event-code">{event.eventCode}</span>
                    </div>

                    <h3>{event.name}</h3>
                    <p className="event-description">
                      {event.description || "Join us for an engaging experience and connect with the community."}
                    </p>

                    <div className="event-meta">
                      <div>
                        <span className="meta-label">DATE & TIME</span>
                        <strong>{formatDate(event.eventDateTime)}</strong>
                      </div>
                      <div>
                        <span className="meta-label">AVAILABLE SEATS</span>
                        <strong>{event.availableSeats}</strong>
                      </div>
                    </div>

                    <div className="event-card-footer">
                      <div className="event-price">
                        <span>Ticket price</span>
                        <strong>₹{Number(event.ticketPrice).toLocaleString("en-IN")}</strong>
                      </div>

                      {auth ? (
                        <div className="event-booking">
                          <input
                            aria-label={`Ticket quantity for ${event.name}`}
                            type="number"
                            min="1"
                            max={event.availableSeats}
                            value={quantities[event.id] || 1}
                            onChange={(e) =>
                              setQuantities({
                                ...quantities,
                                [event.id]: e.target.value,
                              })
                            }
                          />
                          <button
                            className="primary-button book-button"
                            type="button"
                            onClick={() => bookTickets(event.id)}
                            disabled={event.availableSeats < 1}
                          >
                            {event.availableSeats < 1 ? "Sold out" : "Book now"}
                            {event.availableSeats > 0 && <span>→</span>}
                          </button>
                        </div>
                      ) : (
                        <Link to="/login" className="primary-button book-button">
                          Sign in to book <span>→</span>
                        </Link>
                      )}
                    </div>
                  </div>
                </article>
              );
            })}
          </div>
        ) : (
          <div className="empty-state">
            <span className="empty-icon">✦</span>
            <h3>No events found</h3>
            <p>Try another search or check back later for upcoming events.</p>
            {search && (
              <button className="secondary-button" type="button" onClick={clearSearch}>
                View all events
              </button>
            )}
          </div>
        )}
      </section>

      <section className="closing-banner">
        <div>
          <span className="eyebrow light-eyebrow">DON’T MISS OUT</span>
          <h2>Your next memorable moment is waiting.</h2>
        </div>
        <a href="#explore-events" className="closing-link">
          Explore events <span>↗</span>
        </a>
      </section>
    </main>
  );
}

function BookingsPage() {
  const [bookings, setBookings] = useState([]);
  const [message, setMessage] = useState("");
  const [messageType, setMessageType] = useState("success");
  const [loading, setLoading] = useState(true);

  const loadBookings = async () => {
    setLoading(true);
    try {
      const response = await api.get("/bookings/my-bookings");
      setBookings(response.data);
    } catch {
      setMessageType("error");
      setMessage("Unable to load your bookings.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadBookings();
  }, []);

  const cancelBooking = async (bookingId) => {
    try {
      await api.put(`/bookings/${bookingId}/cancel`);
      setMessageType("success");
      setMessage("Booking cancelled successfully.");
      loadBookings();
    } catch (err) {
      setMessageType("error");
      setMessage(
        err.response?.data?.message || "Unable to cancel booking."
      );
    }
  };

  return (
    <main className="dashboard-page">
      <div className="dashboard-heading">
        <div>
          <span className="eyebrow">YOUR EVENT JOURNEY</span>
          <h1>My bookings</h1>
          <p>All your event reservations, together in one place.</p>
        </div>
        <Link to="/" className="outline-button">Discover events <span>→</span></Link>
      </div>

      {message && (
        <p className={`alert ${messageType === "error" ? "alert-error" : "alert-success"}`}>
          {message}
        </p>
      )}

      {loading ? (
        <div className="empty-state">
          <div className="loader" />
          <p>Loading your bookings...</p>
        </div>
      ) : bookings.length > 0 ? (
        <div className="booking-list">
          {bookings.map((booking, index) => (
            <article className="booking-card" key={booking.id}>
              <div className={`booking-art booking-art-${index % 4}`}>
                <span className="booking-art-symbol">✦</span>
                <span className="booking-art-caption">EVENTLY</span>
              </div>
              <div className="booking-info">
                <div className="booking-title-row">
                  <div>
                    <span className="eyebrow">BOOKING #{booking.id}</span>
                    <h3>{booking.eventName}</h3>
                  </div>
                  <span className={`status-badge ${booking.status === "CONFIRMED" ? "status-confirmed" : "status-cancelled"}`}>
                    <span className="status-dot" />
                    {booking.status}
                  </span>
                </div>

                <div className="booking-details">
                  <div>
                    <span>Tickets</span>
                    <strong>{booking.ticketCount}</strong>
                  </div>
                  <div>
                    <span>Total paid</span>
                    <strong>₹{Number(booking.totalPrice).toLocaleString("en-IN")}</strong>
                  </div>
                  <div>
                    <span>Booked on</span>
                    <strong>{formatDate(booking.bookingDateTime)}</strong>
                  </div>
                </div>

                {booking.status === "CONFIRMED" && (
                  <div className="booking-actions">
                    <button
                      className="text-danger-button"
                      type="button"
                      onClick={() => cancelBooking(booking.id)}
                    >
                      Cancel booking
                    </button>
                  </div>
                )}
              </div>
            </article>
          ))}
        </div>
      ) : (
        <div className="empty-state booking-empty">
          <span className="empty-icon">◇</span>
          <h3>No bookings yet</h3>
          <p>Your next great experience is just around the corner.</p>
          <Link to="/" className="primary-button">Explore events <span>→</span></Link>
        </div>
      )}
    </main>
  );
}

function AdminPage() {
  const [events, setEvents] = useState([]);
  const [editingId, setEditingId] = useState(null);
  const [message, setMessage] = useState("");
  const [messageType, setMessageType] = useState("success");
  const [seatValues, setSeatValues] = useState({});
  const [loading, setLoading] = useState(true);

  const emptyForm = {
    name: "",
    eventCode: "",
    description: "",
    venue: "",
    eventDateTime: "",
    ticketPrice: "",
    totalSeats: "",
  };

  const [form, setForm] = useState(emptyForm);

  const loadEvents = async () => {
    setLoading(true);
    try {
      const response = await api.get("/events/upcoming");
      setEvents(response.data);
    } catch {
      setMessageType("error");
      setMessage("Unable to load events.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadEvents();
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setMessage("");

    const payload = {
      ...form,
      ticketPrice: Number(form.ticketPrice),
      totalSeats: Number(form.totalSeats),
      eventDateTime: form.eventDateTime,
    };

    try {
      if (editingId) {
        await api.put(`/events/${editingId}`, payload);
        setMessage("Event updated successfully.");
      } else {
        await api.post("/events", payload);
        setMessage("Event created successfully.");
      }

      setMessageType("success");
      setForm(emptyForm);
      setEditingId(null);
      loadEvents();
    } catch (err) {
      setMessageType("error");
      setMessage(
        err.response?.data?.message || "Unable to save event."
      );
    }
  };

  const editEvent = (event) => {
    setEditingId(event.id);
    setForm({
      name: event.name,
      eventCode: event.eventCode,
      description: event.description || "",
      venue: event.venue,
      eventDateTime: event.eventDateTime.slice(0, 16),
      ticketPrice: event.ticketPrice,
      totalSeats: event.totalSeats,
    });
    window.scrollTo({ top: 0, behavior: "smooth" });
  };

  const deleteEvent = async (eventId) => {
    if (!window.confirm("Are you sure you want to delete this event?")) {
      return;
    }

    try {
      await api.delete(`/events/${eventId}`);
      setMessageType("success");
      setMessage("Event deleted successfully.");
      loadEvents();
    } catch (err) {
      setMessageType("error");
      setMessage(
        err.response?.data?.message || "Unable to delete event."
      );
    }
  };

  const addSeats = async (eventId) => {
    try {
      await api.post(`/events/${eventId}/seats`, {
        seats: Number(seatValues[eventId]),
      });

      setMessageType("success");
      setMessage("Seats added successfully.");
      setSeatValues({ ...seatValues, [eventId]: "" });
      loadEvents();
    } catch (err) {
      setMessageType("error");
      setMessage(
        err.response?.data?.message || "Unable to add seats."
      );
    }
  };

  const cancelEdit = () => {
    setEditingId(null);
    setForm(emptyForm);
  };

  return (
    <main className="dashboard-page admin-page">
      <div className="dashboard-heading">
        <div>
          <span className="eyebrow">CONTROL CENTER</span>
          <h1>Admin dashboard</h1>
          <p>Create, update and manage your upcoming events.</p>
        </div>
        <div className="admin-heading-mark">✦ <span>EVENT MANAGEMENT</span></div>
      </div>

      {message && (
        <p className={`alert ${messageType === "error" ? "alert-error" : "alert-success"}`}>
          {message}
        </p>
      )}

      <div className="admin-layout">
        <section className="admin-form-panel">
          <div className="panel-heading">
            <div className="panel-icon">✚</div>
            <div>
              <span className="eyebrow">{editingId ? "EDIT EVENT" : "NEW EXPERIENCE"}</span>
              <h2>{editingId ? "Update event" : "Create an event"}</h2>
            </div>
          </div>

          <form className="admin-form" onSubmit={handleSubmit}>
            <label className="field-label">
              Event name
              <input
                placeholder="e.g. Event Name"
                value={form.name}
                onChange={(e) => setForm({ ...form, name: e.target.value })}
                required
              />
            </label>

            <label className="field-label">
              Event code
              <input
                placeholder="e.g. Event-001"
                value={form.eventCode}
                onChange={(e) => setForm({ ...form, eventCode: e.target.value })}
                required
              />
            </label>

            <label className="field-label">
              Description
              <textarea
                placeholder="Tell people what makes this event special..."
                value={form.description}
                onChange={(e) => setForm({ ...form, description: e.target.value })}
              />
            </label>

            <label className="field-label">
              Venue
              <input
                placeholder="Event location"
                value={form.venue}
                onChange={(e) => setForm({ ...form, venue: e.target.value })}
                required
              />
            </label>

            <label className="field-label">
              Event date and time
              <input
                type="datetime-local"
                value={form.eventDateTime}
                onChange={(e) => setForm({ ...form, eventDateTime: e.target.value })}
                required
              />
            </label>

            <div className="form-two-columns">
              <label className="field-label">
                Ticket price (₹)
                <input
                  type="number"
                  placeholder="500"
                  min="0.01"
                  step="0.01"
                  value={form.ticketPrice}
                  onChange={(e) => setForm({ ...form, ticketPrice: e.target.value })}
                  required
                />
              </label>

              <label className="field-label">
                Total seats
                <input
                  type="number"
                  placeholder="100"
                  min="1"
                  value={form.totalSeats}
                  onChange={(e) => setForm({ ...form, totalSeats: e.target.value })}
                  required
                />
              </label>
            </div>

            <button className="primary-button admin-submit" type="submit">
              {editingId ? "Save changes" : "Create event"} <span>→</span>
            </button>

            {editingId && (
              <button
                type="button"
                className="secondary-button cancel-edit"
                onClick={cancelEdit}
              >
                Cancel edit
              </button>
            )}
          </form>
        </section>

        <section className="admin-events-panel">
          <div className="panel-heading admin-list-heading">
            <div>
              <span className="eyebrow">YOUR SCHEDULE</span>
              <h2>Manage events</h2>
            </div>
            <span className="admin-total">{events.length} EVENTS</span>
          </div>

          {loading ? (
            <div className="empty-state compact-empty">
              <div className="loader" />
              <p>Loading events...</p>
            </div>
          ) : events.length > 0 ? (
            <div className="admin-event-list">
              {events.map((event, index) => (
                <article className="admin-event-card" key={event.id}>
                  <div className={`admin-event-symbol admin-symbol-${index % 4}`}>
                    {["✦", "◈", "✳", "◇"][index % 4]}
                  </div>

                  <div className="admin-event-content">
                    <div className="admin-event-title">
                      <div>
                        <h3>{event.name}</h3>
                        <span>{event.eventCode}</span>
                      </div>
                      <span className="event-status">{event.status}</span>
                    </div>

                    <div className="admin-event-stats">
                      <span><strong>{event.availableSeats}</strong> seats available</span>
                      <span><strong>₹{Number(event.ticketPrice).toLocaleString("en-IN")}</strong> per ticket</span>
                    </div>

                    <div className="admin-card-actions">
                      <button
                        type="button"
                        className="outline-button small-button"
                        onClick={() => editEvent(event)}
                      >
                        Edit
                      </button>
                      <button
                        type="button"
                        className="text-danger-button"
                        onClick={() => deleteEvent(event.id)}
                      >
                        Delete
                      </button>
                    </div>

                    <div className="add-seats-row">
                      <input
                        type="number"
                        min="1"
                        placeholder="Number of seats"
                        aria-label={`Seats to add for ${event.name}`}
                        value={seatValues[event.id] || ""}
                        onChange={(e) =>
                          setSeatValues({
                            ...seatValues,
                            [event.id]: e.target.value,
                          })
                        }
                      />
                      <button
                        type="button"
                        className="secondary-button"
                        onClick={() => addSeats(event.id)}
                        disabled={!seatValues[event.id] || Number(seatValues[event.id]) < 1}
                      >
                        + Add seats
                      </button>
                    </div>
                  </div>
                </article>
              ))}
            </div>
          ) : (
            <div className="empty-state compact-empty">
              <span className="empty-icon">◇</span>
              <h3>No upcoming events</h3>
              <p>Create your first event using the form.</p>
            </div>
          )}
        </section>
      </div>
    </main>
  );
}

function ProtectedRoute({ auth, children }) {
  return auth ? children : <Navigate to="/login" replace />;
}

function AdminRoute({ auth, children }) {
  return auth?.role === "ADMIN" ? children : <Navigate to="/" replace />;
}

export default function App() {
  const [auth, setAuth] = useState(() =>
    JSON.parse(localStorage.getItem("auth") || "null")
  );

  const navigate = useNavigate();

  const handleLogin = (data) => {
    localStorage.setItem("auth", JSON.stringify(data));
    setAuth(data);
  };

  const handleLogout = () => {
    localStorage.removeItem("auth");
    setAuth(null);
    navigate("/login");
  };

  return (
    <div className="app-shell">
      <nav className="navbar">
        <Link to="/" className="brand">
          <span className="brand-mark">E</span>
          <span>evently</span>
        </Link>

        <div className="nav-links">
          <Link to="/" className="nav-link">Discover</Link>

          {auth && (
            <Link to="/my-bookings" className="nav-link">
              My bookings
            </Link>
          )}

          {auth?.role === "ADMIN" && (
            <Link to="/admin" className="nav-link">Admin</Link>
          )}

          {auth ? (
            <button className="nav-logout" type="button" onClick={handleLogout}>
              Logout <span>↗</span>
            </button>
          ) : (
            <Link to="/login" className="nav-login">
              Sign in <span>→</span>
            </Link>
          )}
        </div>
      </nav>

      <Routes>
        <Route path="/" element={<EventsPage auth={auth} />} />

        <Route
          path="/login"
          element={
            auth
              ? <Navigate to="/" replace />
              : <AuthPage onLogin={handleLogin} />
          }
        />

        <Route
          path="/my-bookings"
          element={
            <ProtectedRoute auth={auth}>
              <BookingsPage />
            </ProtectedRoute>
          }
        />

        <Route
          path="/admin"
          element={
            <AdminRoute auth={auth}>
              <AdminPage />
            </AdminRoute>
          }
        />

        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>

      <footer className="site-footer">
        <Link to="/" className="footer-brand">
          <span className="brand-mark">E</span> evently
        </Link>
        <span>Discover. Connect. Experience.</span>
        <span>© {new Date().getFullYear()} Evently</span>
      </footer>
    </div>
  );
}
