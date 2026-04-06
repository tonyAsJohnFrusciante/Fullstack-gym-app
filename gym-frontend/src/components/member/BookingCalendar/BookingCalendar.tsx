import { useState, useEffect } from "react";
import { getSessions } from "../../../api/sessionApi";
import { getActiveBookings, bookSession, cancelMyBooking } from "../../../api/bookingApi";
import type { GymSession } from "../../../types/GymSession";
import type { Booking } from "../../../types/Booking";
import SharedCalendar  from "../../SharedCalendar";
import { parseDate, formatTime, getLocalDateString } from "../../../utils/dateUtils"
import "./BookingCalendar.css";
import "../../SharedCalendar.css";

const BookingCalendar = () => {
    const [currentDate, setCurrentDate] = useState(new Date());
    const [sessions, setSessions] = useState<GymSession[]>([]);
    const [myBookings, setMyBookings] = useState<Booking[]>([]);
    const [selectedDay, setSelectedDay] = useState<Date | null>(null);
    const [loading, setLoading] = useState(true);
    const [successMessage, setSuccessMessage] = useState("");
    const [sessionErrors, setSessionErrors] = useState<Record<number, string>>({});

    const year = currentDate.getFullYear();
    const month = currentDate.getMonth();

    const prevMonth = () => {
        setCurrentDate(new Date(year, month - 1, 1));
        setSelectedDay(null);
    };

    const nextMonth = () => {
        setCurrentDate(new Date(year, month + 1, 1));
        setSelectedDay(null);
    };

    const loadData = async () => {
        try {
            setLoading(true);
            const [sessionsRes, bookingsRes] = await Promise.all([
                getSessions(0, 500),
                getActiveBookings()
            ]);
            setSessions(sessionsRes.content);
            setMyBookings(bookingsRes.content);
        } catch (err) {
            console.error("Failed to load data", err);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadData();
    }, []);

    const handleBook = async (sessionId: number) => {
        try {
            // Clear any existing error for this session
            setSessionErrors(prev => {
                const newErrors = { ...prev };
                delete newErrors[sessionId];
                return newErrors;
            });

            await bookSession(sessionId);
            await loadData();
            setSuccessMessage("✅ Booking successful!");
            setTimeout(() => setSuccessMessage(""), 3000);
        } catch (err: any) {
            // Extract the specific error message from backend
            let errorMsg = "Booking failed";

            if (err.response?.data?.message) {
                errorMsg = err.response.data.message;
            } else if (err.response?.data) {
                errorMsg = err.response.data;
            } else if (err.message) {
                errorMsg = err.message;
            }

            setSessionErrors(prev => ({
                ...prev,
                [sessionId]: errorMsg
            }));
            // Clear error after 5 seconds
            setTimeout(() => {
                setSessionErrors(prev => {
                    const newErrors = { ...prev };
                    delete newErrors[sessionId];
                    return newErrors;
                });
            }, 5000);
        }
    };

    const handleCancel = async (bookingId: number) => {
        if (!window.confirm("Cancel this booking?")) return;
        try {
            await cancelMyBooking(bookingId);
            await loadData();
            setSuccessMessage("✅ Booking cancelled");
            setTimeout(() => setSuccessMessage(""), 3000);
        } catch (err: any) {
            setSuccessMessage("❌ " + (err.response?.data?.message || "Cancellation failed"));
            setTimeout(() => setSuccessMessage(""), 5000);
        }
    };

    // CRITICAL FIX: Group sessions by LOCAL DATE STRING
    const sessionsByDate: Record<string, GymSession[]> = {};
    sessions.forEach(session => {
        const sessionDate = parseDate(session.startTime);
        const dateKey = getLocalDateString(sessionDate);
        if (!sessionsByDate[dateKey]) {
            sessionsByDate[dateKey] = [];
        }
        sessionsByDate[dateKey].push(session);
    });

    // Get sessions for a specific calendar day
    const getSessionsForDay = (day: number): GymSession[] => {
        const date = new Date(year, month, day);
        const dateKey = getLocalDateString(date);
        const sessions = sessionsByDate[dateKey] || [];
        return sessions.sort((a, b) => new Date(a.startTime).getTime() - new Date(b.startTime).getTime());
    };

    const isDayInPast = (day: number): boolean => {
        const date = new Date(year, month, day);
        const today = new Date();
        today.setHours(0, 0, 0, 0);
        date.setHours(0, 0, 0, 0);
        return date < today;
    };

    const isToday = (day: number): boolean => {
        const date = new Date(year, month, day);
        const today = new Date();
        return date.toDateString() === today.toDateString();
    };

    const isSunday = (day: number): boolean => {
        const date = new Date(year, month, day);
        return date.getDay() === 0;
    };

    const isFutureWeek = (day: number): boolean => {
        const dayDate = new Date(year, month, day);
        const today = new Date();
        const currentWeekEnd = new Date(today);
        currentWeekEnd.setDate(today.getDate() + (7 - today.getDay()));
        currentWeekEnd.setHours(23, 59, 59, 999);
        return dayDate > currentWeekEnd;
    };

    const handleDayClick = (day: number) => {
        const clickedDate = new Date(year, month, day);
        const today = new Date();

        if (isDayInPast(day) || isSunday(day)) return;

        const currentWeekEnd = new Date(today);
        currentWeekEnd.setDate(today.getDate() + (7 - today.getDay()));
        currentWeekEnd.setHours(23, 59, 59, 999);

        if (clickedDate > currentWeekEnd) {
            return;
        }
        setSelectedDay(clickedDate);
    };

    const isSessionBooked = (sessionId: number): boolean => {
        return myBookings.some(b => b.sessionId === sessionId);
    };

    const getBookingForSession = (sessionId: number): Booking | undefined => {
        return myBookings.find(b => b.sessionId === sessionId);
    };

    if (loading) {
        return <div className="calendar-loading">Loading calendar...</div>;
    }

    return (
        <div className="booking-calendar">

            {/* SUCCESS MESSAGE */}
            {successMessage && successMessage.includes('✅') && (
                <div className="calendar-message success">
                    {successMessage}
                </div>
            )}

            <SharedCalendar
                currentDate={currentDate}
                selectedDay={selectedDay}
                onPrevMonth={prevMonth}
                onNextMonth={nextMonth}
                onDayClick={handleDayClick}
                getDayClass={(day) => {
                    const isPast = isDayInPast(day);
                    const isTodayDay = isToday(day);
                    const isSundayDay = isSunday(day);
                    const isFutureWeekDay = isFutureWeek(day);
                    const hasSessions = getSessionsForDay(day).length > 0;
                    const isClickable = !isPast && !isSundayDay && !isFutureWeekDay && hasSessions;

                    return `
                        ${isPast || isFutureWeekDay ? 'past' : ''}
                        ${isTodayDay ? 'today' : ''}
                        ${isSundayDay ? 'sunday' : ''}
                        ${isClickable ? 'clickable' : ''}
                    `;
                }}
                renderDayContent={(day) => {
                    const isSundayDay = isSunday(day);
                    const hasSessions = getSessionsForDay(day).length > 0;

                    if (isSundayDay) return <div className="closed-label">CLOSED</div>;
                    if (hasSessions) return <div className="has-sessions-dot">•</div>;

                    return null;
                }}
            />

            {selectedDay && (
                <div className="sessions-panel">
                    <h3>
                        Sessions for {selectedDay.toLocaleDateString('en-GB', { 
                            weekday: 'long', 
                            day: 'numeric', 
                            month: 'long' 
                        })}
                    </h3>

                    <div className="sessions-list">
                        {getSessionsForDay(selectedDay.getDate()).map(session => {
                            const booked = isSessionBooked(session.id);
                            const booking = getBookingForSession(session.id);
                            const hasError = sessionErrors[session.id];

                            return (
                                <div key={session.id} className={`session-card ${booked ? 'booked' : ''}`}>
                                    <div className="session-time">
                                        {formatTime(session.startTime)} - {formatTime(session.endTime)}
                                    </div>

                                    <div className="session-info">
                                        <span className={session.availableSpots === 0 ? 'spots-full' : 'spots-ok'}>
                                            {session.availableSpots}/{session.capacity} spots
                                        </span>
                                        <span className={`status-badge status-${session.status.toLowerCase()}`}>
                                            {session.status}
                                        </span>
                                    </div>

                                    {hasError && (
                                        <div className="session-error-inline">
                                            ❌ {hasError}
                                        </div>
                                    )}

                                    {session.status === "OPEN" && (
                                        booked ? (
                                            <button 
                                                className="btn-cancel" 
                                                onClick={() => handleCancel(booking!.bookingId)}
                                            >
                                                Cancel Booking
                                            </button>
                                        ) : session.availableSpots > 0 ? (
                                            <button 
                                                className="btn-book" 
                                                onClick={() => handleBook(session.id)}
                                            >
                                                Book
                                            </button>
                                        ) : (
                                            <span className="full-label">Full</span>
                                        )
                                    )}

                                    {session.status === "CLOSED" && (
                                        <span className="closed-label">Closed</span>
                                    )}
                                </div>
                            );
                        })}
                    </div>
                </div>
            )}
        </div>
    );
};

export default BookingCalendar;