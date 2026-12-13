
import React, { useEffect, useState } from 'react';
import {
  Ticket,
  Search,
  LogOut,
  CalendarDays,
  MapPin,
  IndianRupee,
  UserRound,
  Plus,
  XCircle
} from 'lucide-react';
import { api } from './api';

const emptyEvent = {
  eventCode: '',
  name: '',
  venue: '',
  category: 'CONCERT',
  eventDateTime: '',
  ticketPrice: '',
  seatsAvailable: 100
};

export default function App() {
  const [token, setToken] = useState(localStorage.getItem('token'));

  const [profile, setProfile] = useState(
    JSON.parse(localStorage.getItem('profile') || 'null')
  );

  const [events, setEvents] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [query, setQuery] = useState('');
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');

  const [mode, setMode] = useState('login');
  const [auth, setAuth] = useState({
    name: '',
    email: '',
    password: ''
  });

  const [counts, setCounts] = useState({});
  const [admin, setAdmin] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [newEvent, setNewEvent] = useState({ ...emptyEvent });

  // Load events
  async function loadEvents(q = '') {
    try {
      const data = await api(
        q
          ? `/events/search?q=${encodeURIComponent(q)}`
          : '/events'
      );

      setEvents(data);
      setError('');
    } catch (e) {
      setError(e.message);
    }
  }

  // Load current user's bookings
  async function loadBookings() {
    try {
      const data = await api('/bookings/me');
      setBookings(data);
    } catch (e) {
      setError(e.message);
    }
  }

  useEffect(() => {
    if (token) {
      loadEvents();
      loadBookings();
    }
  }, [token]);

  // Login / registration
  async function authSubmit(e) {
    e.preventDefault();

    try {
      const d = await api(`/auth/${mode}`, {
        method: 'POST',
        body: JSON.stringify(auth)
      });

      const p = {
        name: d.name,
        email: d.email,
        role: d.role,
        userId: d.userId
      };

      localStorage.setItem('token', d.token);
      localStorage.setItem('profile', JSON.stringify(p));

      setToken(d.token);
      setProfile(p);
      setError('');
      setMessage('');
    } catch (e) {
      setError(e.message);
    }
  }

  // Logout
  function logout() {
    localStorage.clear();
    setToken(null);
    setProfile(null);
    setEvents([]);
    setBookings([]);
    setAdmin(false);
    setEditingId(null);
  }

  // Book tickets
  async function book(ev) {
    try {
      await api(`/events/${ev.id}/book`, {
        method: 'POST',
        body: JSON.stringify({
          tickets: Number(counts[ev.id] || 1)
        })
      });

      setMessage('Booking confirmed.');
      setError('');

      await loadEvents(query);
      await loadBookings();
    } catch (e) {
      setError(e.message);
    }
  }

  // Cancel booking
  async function cancel(id) {
    try {
      await api(`/bookings/${id}/cancel`, {
        method: 'POST'
      });

      setMessage('Booking cancelled; seats restored.');
      setError('');

      await loadEvents(query);
      await loadBookings();
    } catch (e) {
      setError(e.message);
    }
  }

  // Open an empty form for creating an event
  function openCreateForm() {
    setEditingId(null);
    setNewEvent({ ...emptyEvent });
    setAdmin(true);
    setError('');
    setMessage('');

    window.scrollTo({
      top: 0,
      behavior: 'smooth'
    });
  }

  // Open an existing event in edit mode
  function editEvent(ev) {
    const localDateTime = new Date(ev.eventDateTime);

    const formattedDateTime = new Date(
      localDateTime.getTime() -
      localDateTime.getTimezoneOffset() * 60000
    ).toISOString().slice(0, 16);

    setEditingId(ev.id);

    setNewEvent({
      eventCode: ev.eventCode,
      name: ev.name,
      venue: ev.venue,
      category: ev.category,
      eventDateTime: formattedDateTime,
      ticketPrice: ev.ticketPrice,
      seatsAvailable: ev.seatsAvailable
    });

    setAdmin(true);
    setError('');
    setMessage('');

    window.scrollTo({
      top: 0,
      behavior: 'smooth'
    });
  }

  // Create or update an event
  async function saveEvent(e) {
    e.preventDefault();

    try {
      const payload = {
        ...newEvent,
        ticketPrice: Number(newEvent.ticketPrice),
        seatsAvailable: Number(newEvent.seatsAvailable),
        eventDateTime: new Date(
          newEvent.eventDateTime
        ).toISOString()
      };

      if (editingId !== null) {
        await api(`/events/${editingId}`, {
          method: 'PUT',
          body: JSON.stringify(payload)
        });

        setMessage('Event updated successfully.');
      } else {
        await api('/events', {
          method: 'POST',
          body: JSON.stringify(payload)
        });

        setMessage('Event created successfully.');
      }

      setError('');
      setAdmin(false);
      setEditingId(null);
      setNewEvent({ ...emptyEvent });

      await loadEvents(query);
    } catch (e) {
      setError(e.message);
    }
  }

  // Close and reset the event form
  function closeEventForm() {
    setAdmin(false);
    setEditingId(null);
    setNewEvent({ ...emptyEvent });
    setError('');
  }

  // Authentication screen
  if (!token) {
    return (
      <main className="auth">
        <section className="auth-card">
          <div className="brand">
            <span className="brand-icon">
              <Ticket />
            </span>
            evently
          </div>

          <p className="eyebrow">
            YOUR NEXT EXPERIENCE STARTS HERE
          </p>

          <h1>
            {mode === 'login'
              ? 'Welcome back.'
              : 'Create your account.'}
          </h1>

          <p className="muted">
            Discover events. Book your seat. Make memories.
          </p>

          <form onSubmit={authSubmit} className="stack">
            {mode === 'register' && (
              <label>
                Full name
                <input
                  required
                  value={auth.name}
                  onChange={e =>
                    setAuth({
                      ...auth,
                      name: e.target.value
                    })
                  }
                />
              </label>
            )}

            <label>
              Email
              <input
                type="email"
                required
                value={auth.email}
                onChange={e =>
                  setAuth({
                    ...auth,
                    email: e.target.value
                  })
                }
              />
            </label>

            <label>
              Password
              <input
                type="password"
                minLength="8"
                required
                value={auth.password}
                onChange={e =>
                  setAuth({
                    ...auth,
                    password: e.target.value
                  })
                }
              />
            </label>

            <button className="primary">
              {mode === 'login'
                ? 'Sign in'
                : 'Create account'}
            </button>
          </form>

          <p className="switch">
            {mode === 'login'
              ? 'New to Evently?'
              : 'Already registered?'}

            {' '}

            <button
              className="link"
              onClick={() =>
                setMode(
                  mode === 'login' ? 'register' : 'login'
                )
              }
            >
              {mode === 'login'
                ? 'Create account'
                : 'Sign in'}
            </button>
          </p>

          {error && (
            <p className="alert error">{error}</p>
          )}
        </section>
      </main>
    );
  }

  // Main application
  return (
    <div>
      <header className="topbar">
        <div className="brand">
          <span className="brand-icon">
            <Ticket />
          </span>
          evently
        </div>

        <nav>
          <a href="#discover">Discover</a>
          <a href="#bookings">My bookings</a>
        </nav>

        <div className="user">
          <span>
            <UserRound size={15} />
            {' '}
            {profile?.name}
          </span>

          {profile?.role === 'ADMIN' && (
            <b>ADMIN</b>
          )}

          <button className="icon" onClick={logout}>
            <LogOut />
          </button>
        </div>
      </header>

      <section className="hero">
        <div>
          <p className="eyebrow">
            MAKE EVERY MOMENT COUNT
          </p>

          <h1>
            Find your next
            <br />
            <i>great experience.</i>
          </h1>

          <p>
            Discover events happening around you.
          </p>

          <div className="search">
            <Search />

            <input
              value={query}
              onChange={e => setQuery(e.target.value)}
              onKeyDown={e =>
                e.key === 'Enter' && loadEvents(query)
              }
              placeholder="Search events, venues or categories"
            />

            <button onClick={() => loadEvents(query)}>
              Search
            </button>
          </div>
        </div>

        <div className="hero-art">
          <small>LIVE EXPERIENCES</small>

          <strong>
            Be there
            <br />
            when it
            <br />
            <i>happens.</i>
          </strong>

          <Ticket size={42} />
        </div>
      </section>

      <main className="content" id="discover">
        <div className="heading">
          <div>
            <p className="eyebrow">
              CURATED FOR YOU
            </p>

            <h2>Upcoming events</h2>
          </div>

          {profile?.role === 'ADMIN' && (
            <button
              className="secondary"
              onClick={openCreateForm}
            >
              <Plus size={16} />
              Add event
            </button>
          )}
        </div>

        {error && (
          <p className="alert error">{error}</p>
        )}

        {message && (
          <p className="alert success">{message}</p>
        )}

        {/* Create / Edit event form */}
        {admin && profile?.role === 'ADMIN' && (
          <form
            className="admin-form"
            onSubmit={saveEvent}
          >
            <h3>
              {editingId !== null
                ? 'Edit event'
                : 'Create event'}
            </h3>

            <div className="fields">
              {Object.keys(newEvent).map(k => (
                <label key={k}>
                  {k}

                  <input
                    required
                    type={
                      k === 'eventDateTime'
                        ? 'datetime-local'
                        : k === 'ticketPrice' ||
                          k === 'seatsAvailable'
                        ? 'number'
                        : 'text'
                    }
                    step={
                      k === 'ticketPrice'
                        ? '0.01'
                        : undefined
                    }
                    min={
                      k === 'ticketPrice' ||
                      k === 'seatsAvailable'
                        ? '0'
                        : undefined
                    }
                    value={newEvent[k]}
                    onChange={e =>
                      setNewEvent({
                        ...newEvent,
                        [k]: e.target.value
                      })
                    }
                  />
                </label>
              ))}
            </div>

            <button className="primary" type="submit">
              {editingId !== null
                ? 'Update event'
                : 'Save event'}
            </button>

            <button
              type="button"
              className="secondary"
              onClick={closeEventForm}
            >
              Cancel
            </button>
          </form>
        )}

        {/* Event cards */}
        <div className="grid">
          {events.map((e, i) => (
            <article className="event" key={e.id}>
              <div className={`cover c${i % 4}`}>
                <span>{e.category}</span>
                <Ticket size={34} />
                <small>{e.eventCode}</small>
              </div>

              <div className="event-body">
                <h3>{e.name}</h3>

                <p>
                  <MapPin size={14} />
                  {e.venue}
                </p>

                <p>
                  <CalendarDays size={14} />
                  {new Date(
                    e.eventDateTime
                  ).toLocaleString()}
                </p>

                <div className="price">
                  <b>
                    <IndianRupee size={15} />
                    {e.ticketPrice}
                  </b>

                  <small>
                    {e.seatsAvailable} seats left
                  </small>
                </div>

                <div className="book">
                  <input
                    type="number"
                    min="1"
                    max={e.seatsAvailable}
                    value={counts[e.id] || 1}
                    onChange={x =>
                      setCounts({
                        ...counts,
                        [e.id]: x.target.value
                      })
                    }
                  />

                  <button
                    disabled={
                      !e.seatsAvailable ||
                      new Date(e.eventDateTime) <= new Date()
                    }
                    onClick={() => book(e)}
                  >
                    Book tickets
                  </button>
                </div>

                {profile?.role === 'ADMIN' && (
                  <button
                    type="button"
                    className="secondary"
                    onClick={() => editEvent(e)}
                  >
                    Edit event
                  </button>
                )}
              </div>
            </article>
          ))}
        </div>

        {!events.length && (
          <p className="empty">
            No upcoming events found.
          </p>
        )}

        {/* Booking history */}
        <section id="bookings" className="bookings">
          <p className="eyebrow">
            YOUR ACTIVITY
          </p>

          <h2>My bookings</h2>

          <div className="booking-list">
            {bookings.map(b => (
              <div className="booking" key={b.id}>
                <div>
                  <b>{b.eventName}</b>

                  <p>
                    {b.tickets} ticket(s) · ₹
                    {b.totalPrice} ·{' '}
                    {new Date(
                      b.bookedAt
                    ).toLocaleString()}
                  </p>
                </div>

                <div>
                  <span
                    className={
                      b.status === 'CONFIRMED'
                        ? 'confirmed'
                        : 'cancelled'
                    }
                  >
                    {b.status}
                  </span>

                  {b.status === 'CONFIRMED' && (
                    <button
                      className="cancel"
                      onClick={() => cancel(b.id)}
                    >
                      <XCircle size={14} />
                      Cancel
                    </button>
                  )}
                </div>
              </div>
            ))}

            {!bookings.length && (
              <p className="muted">
                Your bookings appear here.
              </p>
            )}
          </div>
        </section>
      </main>

      <footer>
        EVENTLY · FIND YOUR PEOPLE. FIND YOUR MOMENT.
      </footer>
    </div>
  );
}
