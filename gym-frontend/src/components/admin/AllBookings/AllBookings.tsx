import { useState, useEffect } from "react";
import { getAllBookings } from "../../../api/bookingApi";
import type { Booking } from "../../../types/Booking";
import SharedCalendar  from "../../SharedCalendar";
import { parseDate, formatDate, formatTime, getDayName } from "../../../utils/dateUtils"
import "./AllBookings.css";
import "../../SharedCalendar.css";

const AllBookings = () => {
    const [bookings, setBookings] = useState<Booking[]>([]);
    const [loading, setLoading] = useState(true);
    const [currentDate, setCurrentDate] = useState(new Date());
    const [selectedDay, setSelectedDay] = useState<Date | null>(new Date());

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

    const handleDayClick = (day: number) => {
        if (isSunday(day)) return;

        const clickedDate = new Date(year, month, day);
        setSelectedDay(clickedDate);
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

    const loadBookings = async () => {
        try {
            setLoading(true);
            const res = await getAllBookings(0, 1000);
            setBookings(res.content);
        } catch (err) {
            console.error("Failed to load bookings", err);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadBookings();
    }, []);

    // Group bookings by date
    const groupBookingsByDate = () => {
        const grouped: Record<string, Booking[]> = {};

        bookings.forEach(booking => {
            const dateKey = formatDate(booking.startTime);
            if (!grouped[dateKey]) {
                grouped[dateKey] = [];
            }
            grouped[dateKey].push(booking);
        });

        // Sort each group by start time (ascending)
        Object.keys(grouped).forEach(dateKey => {
            grouped[dateKey].sort((a, b) => 
                parseDate(a.startTime).getTime() - parseDate(b.startTime).getTime()
            );
        });

        // Sort dates (ascending)
        const sortedDates = Object.keys(grouped).sort((a, b) => {
            const [dayA, monthA, yearA] = a.split('/').map(Number);
            const [dayB, monthB, yearB] = b.split('/').map(Number);
            const dateA = new Date(yearA, monthA - 1, dayA);
            const dateB = new Date(yearB, monthB - 1, dayB);
            return dateA.getTime() - dateB.getTime();
        });

        return sortedDates.map(dateKey => ({
            date: dateKey,
            dayName: getDayName(grouped[dateKey][0].startTime),
            bookings: grouped[dateKey]
        }));
    };

    const groupedBookings = groupBookingsByDate();

    const displayedGroups = selectedDay 
        ? groupedBookings.filter(group => group.date === formatDate(selectedDay.toString()))
        : [];

    if (loading) return <div className="view-loading">Loading bookings...</div>;

    if (bookings.length === 0) {
        return (
            <div className="admin-view">
                <h1>All Bookings</h1>
                <p className="view-subtitle">View all member bookings</p>
                <div className="empty-state">No bookings found</div>
            </div>
        );
    }

    return (
        <div className="booking-calendar">
            <h1 className="title">Bookings</h1>

            <SharedCalendar
                currentDate={currentDate}
                selectedDay={selectedDay}
                onPrevMonth={prevMonth}
                onNextMonth={nextMonth}
                onDayClick={handleDayClick}
                getDayClass={(day) => {
                    const isTodayDay = isToday(day);
                    const isSundayDay = isSunday(day);

                    return `
                        ${isTodayDay ? 'today' : ''}
                        ${isSundayDay ? 'sunday' : ''}
                        ${isSundayDay ? '' : 'clickable'}
                    `;
                }}
                renderDayContent={(day) => {
                    const dayDate = new Date(year, month, day);

                    const hasBookings = groupedBookings.some(g =>
                        formatDate(dayDate.toString()) === g.date
                    );

                    return hasBookings ? <div className="has-sessions-dot">•</div> : null;
                }}
            />

            {/* SHOW BOOKINGS FOR SELECTED DAY */}
            {loading ? (
                <div className="loading">Loading bookings...</div>
            ) : displayedGroups.length === 0 ? (
                <div className="empty-state">
                    {selectedDay 
                        ? `No bookings for ${selectedDay.toLocaleDateString('en-GB')}`
                        : 'Select a day to view bookings'
                    }
                </div>
            ) : (
                <div className="bookings-by-date">
                    {displayedGroups.map(group => (
                        <div key={group.date} className="date-group">
                            <div className="date-group-header">
                                <h3>{group.dayName}</h3>
                                <span className="date-label">{group.date}</span>
                                <span className="booking-count">
                                    {group.bookings.length} booking{group.bookings.length !== 1 ? 's' : ''}
                                </span>
                            </div>

                            <div className="date-group-bookings">
                                {group.bookings.map(booking => (
                                    <div key={booking.bookingId} className="booking-card">
                                        <div className="booking-time">
                                            {formatTime(booking.startTime)} - {formatTime(booking.endTime)}
                                        </div>
                                        <div className="booking-user">
                                            <span className="user-icon">👤</span>
                                            {booking.userName} {booking.userLastName}
                                        </div>
                                    </div>
                                ))}
                            </div>
                        </div>
                    ))}
                </div>
            )}
        </div>
    );
};

export default AllBookings;