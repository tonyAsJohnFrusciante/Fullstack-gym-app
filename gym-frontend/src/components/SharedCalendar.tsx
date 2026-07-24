import React from "react";

type Props = {
    currentDate: Date;
    selectedDay: Date | null;
    onPrevMonth: () => void;
    onNextMonth: () => void;
    onDayClick: (day: number) => void;
    renderDayContent?: (day: number) => React.ReactNode;
    getDayClass?: (day: number) => string;
};

const SharedCalendar = ({
    currentDate,
    selectedDay,
    onPrevMonth,
    onNextMonth,
    onDayClick,
    renderDayContent,
    getDayClass
}: Props) => {

    const year = currentDate.getFullYear();
    const month = currentDate.getMonth();

    const firstDay = new Date(year, month, 1);
    const lastDay = new Date(year, month + 1, 0);
    const startingDayOfWeek = firstDay.getDay();
    const daysInMonth = lastDay.getDate();

    const monthNames = [
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    ];

    const calendarDays: (number | null)[] = [];
    
    // Adjust Sunday to be the last/6th day of the week
    const adjustedStartDay = startingDayOfWeek === 0 ? 6 : startingDayOfWeek - 1;

    for (let i = 0; i < adjustedStartDay; i++) {
        calendarDays.push(null);
    }
    for (let day = 1; day <= daysInMonth; day++) {
        calendarDays.push(day);
    }

    return (
        <>
            <div className="calendar-header">
                <button onClick={onPrevMonth} className="calendar-nav-btn">⤌</button>
                <h2>{monthNames[month]} {year}</h2>
                <button onClick={onNextMonth} className="calendar-nav-btn">⤍</button>
            </div>

            <div className="calendar-grid">
                <div className="calendar-weekdays">
                    {['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'].map(day => (
                        <div key={day} className="weekday-label">{day}</div>
                    ))}
                </div>

                <div className="calendar-days">
                    {calendarDays.map((day, index) => {
                        if (day === null) {
                            return <div key={`empty-${index}`} className="calendar-day empty" />;
                        }

                        const isSelected =
                            selectedDay &&
                            selectedDay.getDate() === day &&
                            selectedDay.getMonth() === month &&
                            selectedDay.getFullYear() === year;

                        return (
                            <div
                                key={day}
                                className={`calendar-day 
                                    ${getDayClass ? getDayClass(day) : ''}
                                    ${isSelected ? 'selected' : ''}
                                `}
                                onClick={() => onDayClick(day)}
                            >
                                <div className="date-number">{day}</div>
                                {renderDayContent && renderDayContent(day)}
                            </div>
                        );
                    })}
                </div>
            </div>
        </>
    );
};

export default SharedCalendar;