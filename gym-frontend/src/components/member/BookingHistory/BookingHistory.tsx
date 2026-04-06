import { useState, useEffect } from "react";
import { getActiveBookings, getBookingHistory, cancelMyBooking } from "../../../api/bookingApi";
import type { Booking } from "../../../types/Booking";
import "./BookingHistory.css";

const BookingHistory = () => {
  const [activeBookings, setActiveBookings] = useState<Booking[]>([]);
  const [pastBookings, setPastBookings] = useState<Booking[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const loadBookings = async () => {
    try {
      setLoading(true);
      const [activeRes, pastRes] = await Promise.all([
        getActiveBookings(0, 100),
        getBookingHistory(0, 100)
      ]);

      const sortedUpcoming = activeRes.content.sort((a: Booking, b: Booking) => 
            new Date(a.startTime).getTime() - new Date(b.startTime).getTime()
        );
      
      setActiveBookings(sortedUpcoming);
      setPastBookings(pastRes.content);
    } catch (err) {
      console.error("Failed to load bookings", err);
      setError("Failed to load booking history");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadBookings();
  }, []);

  const handleCancel = async (bookingId: number) => {
    if (!window.confirm("Are you sure you want to cancel this booking?")) {
      return;
    }

    try {
      setError("");
      setSuccess("");
      await cancelMyBooking(bookingId);
      await loadBookings();
      setSuccess("Booking cancelled successfully!");
      setTimeout(() => setSuccess(""), 3000);
    } catch (err: any) {
      const message = err.response?.data?.message || "Failed to cancel booking";
      setError(message);
      setTimeout(() => setError(""), 5000);
    }
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString('en-US', {
      weekday: 'long',
      year: 'numeric',
      month: 'long',
      day: 'numeric'
    });
  };

  const formatTime = (dateString: string) => {
    return new Date(dateString).toLocaleTimeString('en-US', {
      hour: '2-digit',
      minute: '2-digit'
    });
  };

  const isPastButCancellable = (startTime: string) => {
    const sessionStart = new Date(startTime);
    const now = new Date();
    const oneHourBefore = new Date(sessionStart.getTime() - 60 * 60 * 1000);
    return now < oneHourBefore;
  };

  if (loading) {
    return <div className="loading">Loading booking history...</div>;
  }

  return (
    <div className="booking-history">
      <div className="history-header">
        <h1>Booking History</h1>
        <p className="subtitle">View your upcoming and past gym sessions</p>
      </div>

      {/* Success/Error Messages */}
      {success && <div className="alert alert-success">{success}</div>}
      {error && <div className="alert alert-error">{error}</div>}

      {/* Active Bookings */}
      <section className="bookings-section">
        <div className="section-header">
          <h2>Upcoming Sessions</h2>
          <span className="count-badge">{activeBookings.length}</span>
        </div>

        {activeBookings.length === 0 ? (
          <div className="empty-state">
            <div className="empty-icon">📅</div>
            <p>No upcoming bookings</p>
            <p className="empty-hint">Book a session from the calendar to get started!</p>
          </div>
        ) : (
          <div className="bookings-grid">
            {activeBookings.map(booking => (
              <div key={booking.bookingId} className="booking-card active">
                <div className="booking-badge">Upcoming</div>
                
                <div className="booking-date">
                  <span className="date-icon">📆</span>
                  <span className="date-text">{formatDate(booking.startTime)}</span>
                </div>

                <div className="booking-time">
                  <span className="time-icon">🕐</span>
                  <span className="time-text">
                    {formatTime(booking.startTime)} - {formatTime(booking.endTime)}
                  </span>
                </div>

                <div className="booking-actions">
                  {isPastButCancellable(booking.startTime) ? (
                    <button 
                      className="btn-cancel-history"
                      onClick={() => handleCancel(booking.bookingId)}
                    >
                      Cancel Booking
                    </button>
                  ) : (
                    <p className="cancel-notice">
                      Too late to cancel (within 1 hour of start)
                    </p>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
      </section>

      {/* Past Bookings */}
      <section className="bookings-section">
        <div className="section-header">
          <h2>Past Sessions</h2>
          <span className="count-badge">{pastBookings.length}</span>
        </div>

        {pastBookings.length === 0 ? (
          <div className="empty-state">
            <div className="empty-icon">✅</div>
            <p>No completed sessions yet</p>
            <p className="empty-hint">Your workout history will appear here</p>
          </div>
        ) : (
          <div className="bookings-grid">
            {pastBookings.map(booking => (
              <div key={booking.bookingId} className="booking-card past">
                <div className="booking-badge completed">Completed</div>
                
                <div className="booking-date">
                  <span className="date-icon">📆</span>
                  <span className="date-text">{formatDate(booking.startTime)}</span>
                </div>

                <div className="booking-time">
                  <span className="time-icon">🕐</span>
                  <span className="time-text">
                    {formatTime(booking.startTime)} - {formatTime(booking.endTime)}
                  </span>
                </div>

                <div className="booking-stats">
                  <span className="stat-item">✓ Attended</span>
                </div>
              </div>
            ))}
          </div>
        )}
      </section>

      {/* Summary Stats */}
      <div className="summary-stats">
        <div className="stat-card">
          <div className="stat-number">{activeBookings.length}</div>
          <div className="stat-label">Upcoming</div>
        </div>
        <div className="stat-card">
          <div className="stat-number">{pastBookings.length}</div>
          <div className="stat-label">Completed</div>
        </div>
        <div className="stat-card">
          <div className="stat-number">{activeBookings.length + pastBookings.length}</div>
          <div className="stat-label">Total</div>
        </div>
      </div>
    </div>
  );
};

export default BookingHistory;