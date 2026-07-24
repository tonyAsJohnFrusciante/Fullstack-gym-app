import { useState, useEffect } from "react";
import { getSessions, closeSession, openSession } from "../../../api/sessionApi";
import type { GymSession } from "../../../types/GymSession";
import SharedCalendar from "../../SharedCalendar";
import "./SessionsManagement.css";
import "../../SharedCalendar.css";

const SessionsManagement = () => {
    const [sessions, setSessions] = useState<GymSession[]>([]);
    const [loading, setLoading] = useState(true);
    const [filter, setFilter] = useState<"OPEN" | "COMPLETED" | "CLOSED">("OPEN");
    const [success, setSuccess] = useState("");
    const [error, setError] = useState("");

    // Calendar state — only meaningful when filter === "COMPLETED"
    const [currentDate, setCurrentDate] = useState(new Date());
    const [selectedDay, setSelectedDay] = useState<Date | null>(null);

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
        setSelectedDay(new Date(year, month, day));
    };

    const isToday = (day: number): boolean => {
        const date = new Date(year, month, day);
        const today = new Date();
        return date.toDateString() === today.toDateString();
    };
    // End calendar logic


    const showSuccess = (msg: string) => {
        setSuccess(msg);
        setTimeout(() => setSuccess(""), 3000);
    };

    const showError = (msg: string) => {
        setError(msg);
        setTimeout(() => setError(""), 5000);
    };

    const loadSessions = async () => {
        try {
            setLoading(true);
            const res = await getSessions(0, 500);
            setSessions(res.content);
        } catch (err) {
            showError("Failed to load sessions");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadSessions();
    }, []);

    const handleClose = async (id: number) => {
        if (!window.confirm("Are you sure you want to close this session?")) {
            return;
        }

        try {
            await closeSession(id);
            await loadSessions();
            showSuccess("Session closed successfully!");
        } catch (err: any) {
            showError(err.response?.data?.message || "Failed to close session");
        }
    };

    const handleOpen = async (id: number) => {
        if (!window.confirm("Are you sure you want to open this session?")) {
            return;
        }

        try {
            await openSession(id);
            await loadSessions();
            showSuccess("Session opened successfully!");
        } catch (err: any) {
            showError(err.response?.data?.message || "Failed to open session");
        }
    };

    // Parse date correctly
    const parseDate = (dateStr: string): Date => {
        return new Date(dateStr);
    };

    // Format date as DD/MM/YYYY
    const formatDate = (dateStr: string) => {
        const date = new Date(dateStr);
        const day = date.getDate().toString().padStart(2, '0');
        const month = (date.getMonth() + 1).toString().padStart(2, '0');
        const year = date.getFullYear();
        return `${day}/${month}/${year}`;
    };

    // Format time as HH:MM
    const formatTime = (dateStr: string) => {
        const date = new Date(dateStr);
        const hours = date.getHours().toString().padStart(2, '0');
        const minutes = date.getMinutes().toString().padStart(2, '0');
        return `${hours}:${minutes}`;
    };

    // Get day name
    const getDayName = (dateStr: string) => {
        const date = parseDate(dateStr);
        return date.toLocaleDateString('en-US', { weekday: 'long' });
    };

    // Group sessions by date
    const groupSessionsByDate = () => {
        let filtered = sessions.filter(s => s.status === filter);

        // When browsing Completed, only show the selected day's sessions
        if (filter === "COMPLETED") {
            filtered = selectedDay
                ? filtered.filter(s => formatDate(s.startTime) === formatDate(selectedDay.toISOString()))
                : [];
        }
 
        const grouped: Record<string, GymSession[]> = {};
 
        filtered.forEach(session => {
            const dateKey = formatDate(session.startTime);
            if (!grouped[dateKey]) {
                grouped[dateKey] = [];
            }
            grouped[dateKey].push(session);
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
            sessions: grouped[dateKey]
        }));
    };
 
    const groupedSessions = groupSessionsByDate();

    if (loading) return <div className="view-loading">Loading sessions...</div>;

    return (
        <div className="admin-view">
            <h1 className="title">Sessions Management</h1>
            <br></br>
 
            {/* Success/Error Messages */}
            {success && <div className="alert alert-success">✅ {success}</div>}
            {error && <div className="alert alert-error">❌ {error}</div>}
 
            {/* Filter Tabs - Order: OPEN, COMPLETED, CLOSED */}
            <div className="filter-tabs">
                <button
                    className={`filter-tab ${filter === "OPEN" ? 'active' : ''}`}
                    onClick={() => setFilter("OPEN")}
                >
                    OPEN ({sessions.filter(s => s.status === "OPEN").length})
                </button>
                <button
                    className={`filter-tab ${filter === "COMPLETED" ? 'active' : ''}`}
                    onClick={() => setFilter("COMPLETED")}
                >
                    COMPLETED ({sessions.filter(s => s.status === "COMPLETED").length})
                </button>
                <button
                    className={`filter-tab ${filter === "CLOSED" ? 'active' : ''}`}
                    onClick={() => setFilter("CLOSED")}
                >
                    CLOSED ({sessions.filter(s => s.status === "CLOSED").length})
                </button>
            </div>

            {filter === "COMPLETED" && (
                <div className="booking-calendar">
                    <SharedCalendar
                    currentDate={currentDate}
                    selectedDay={selectedDay}
                    onPrevMonth={prevMonth}
                    onNextMonth={nextMonth}
                    onDayClick={handleDayClick}
                    getDayClass={(day) => {
                        const isTodayDay = isToday(day);
                        const dayDate = new Date(year, month, day);
                        const hasCompleted = sessions.some(s =>
                            s.status === "COMPLETED" && formatDate(s.startTime) === formatDate(dayDate.toISOString())
                        );
                        return `
                            ${isTodayDay ? 'today' : ''}
                            ${hasCompleted ? 'clickable' : ''}
                        `;
                    }}
                    renderDayContent={(day) => {
                        const dayDate = new Date(year, month, day);
                        const hasCompleted = sessions.some(s =>
                            s.status === "COMPLETED" && formatDate(s.startTime) === formatDate(dayDate.toISOString())
                        );
                        return hasCompleted ? <div className="has-sessions-dot">•</div> : null;
                    }}
                    />
                </div>
            )}
 
            {/* Sessions Grouped by Date */}
            {groupedSessions.length === 0 ? (
                <div className="empty-state">
                    {filter === "COMPLETED" && !selectedDay
                        ? "Select a day to view completed sessions"
                        : `No ${filter.toLowerCase()} sessions found`}
                </div>
            ) : (
                <div className="sessions-by-date">
                    {groupedSessions.map(group => (
                        <div key={group.date} className="date-group">
                            <div className="date-group-header">
                                <h3>{group.dayName}</h3>
                                <span className="date-label">{group.date}</span>
                                <span className="session-count">
                                    {group.sessions.length} session{group.sessions.length !== 1 ? 's' : ''}
                                </span>
                            </div>
 
                            <div className="date-group-sessions">
                                {group.sessions.map(session => (
                                    <div key={session.id} className="session-card">
                                        <div className="session-time-block">
                                            <div className="session-time">
                                                {formatTime(session.startTime)} - {formatTime(session.endTime)}
                                            </div>
                                            <div className="session-capacity">
                                                <span className={session.availableSpots === 0 ? 'capacity-full' : 'capacity-ok'}>
                                                    {session.availableSpots}/{session.capacity} spots
                                                </span>
                                            </div>
                                        </div>
 
                                        <div className="session-actions">
                                            <span className={`status-badge status-${session.status.toLowerCase()}`}>
                                                {session.status}
                                            </span>
                                            {session.status === "OPEN" ? (
                                                <button
                                                    className="btn-sm btn-danger"
                                                    onClick={() => handleClose(session.id)}
                                                >
                                                    Close
                                                </button>
                                            ) : session.status === "CLOSED" ? (
                                                <button
                                                    className="btn-sm btn-success"
                                                    onClick={() => handleOpen(session.id)}
                                                >
                                                    Open
                                                </button>
                                            ) : (
                                                <span className="completed-label"></span>
                                            )}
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

export default SessionsManagement;