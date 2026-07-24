import { useState, useEffect } from "react";
import { getTemplateSlots, addTemplateSlot, removeTemplateSlot } from "../../../api/templateApi";
import type { TemplateSlot} from "../../../api/templateApi"
import "./TemplateManager.css";

const TemplateManager = () => {
    const [slots, setSlots] = useState<TemplateSlot[]>([]);
    const [loading, setLoading] = useState(true);
    const [success, setSuccess] = useState("");
    const [error, setError] = useState("");

    // Add slot form
    const [selectedDay, setSelectedDay] = useState("MONDAY");
    const [startHour, setStartHour] = useState(8);
    const [endHour, setEndHour] = useState(9);

    const days = ["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY"];

    const showSuccess = (msg: string) => {
        setSuccess(msg);
        setTimeout(() => setSuccess(""), 3000);
    };

    const showError = (msg: string) => {
        setError(msg);
        setTimeout(() => setError(""), 5000);
    };

    const loadSlots = async () => {
        try {
            setLoading(true);
            const data = await getTemplateSlots();
            setSlots(data);
        } catch (err) {
            showError("Failed to load template");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadSlots();
    }, []);

    const handleAdd = async () => {
        if (startHour >= endHour) {
            showError("Start hour must be before end hour");
            return;
        }

        try {
            await addTemplateSlot({
                dayOfWeek: selectedDay,
                startHour,
                endHour
            });
            await loadSlots();
            showSuccess("Slot added! Next week will be regenerated automatically.");
        } catch (err: any) {
            showError(err.response?.data || "Failed to add slot");
        }
    };

    const handleRemove = async (id: number) => {
        if (!window.confirm("Remove this slot? This will delete next week's session and cancel bookings!")) {
            return;
        }

        try {
            await removeTemplateSlot(id);
            await loadSlots();
            showSuccess("Slot removed! Next week regenerated.");
        } catch (err: any) {
            showError(err.response?.data || "Failed to remove slot");
        }
    };

    // Group slots by day
    const slotsByDay = days.reduce((acc, day) => {
        acc[day] = slots
            .filter(s => s.dayOfWeek === day)
            .sort((a, b) => a.startHour - b.startHour);
        return acc;
    }, {} as Record<string, TemplateSlot[]>);

    const formatTime = (hour: number) => {
        return `${hour.toString().padStart(2, '0')}:00`;
    };

    if (loading) {
        return <div className="template-loading">Loading template...</div>;
    }

    return (
        <div className="template-manager">
            <div className="template-header">
                <h1 className="title">Weekly Schedule Template</h1>
            </div>

            {/* Alerts */}
            {success && <div className="alert alert-success">✅ {success}</div>}
            {error && <div className="alert alert-error">❌ {error}</div>}

            {/* Add Slot Card */}
            <div className="template-card">
                <h2>Add New Time Slot</h2>
                <div className="add-slot-form">
                    <div className="form-group">
                        <label>Day</label>
                        <select value={selectedDay} onChange={(e) => setSelectedDay(e.target.value)}>
                            {days.map(d => (
                                <option key={d} value={d}>{d}</option>
                            ))}
                        </select>
                    </div>

                    <div className="form-group">
                        <label>Start Hour</label>
                        <input
                            type="number"
                            min={0}
                            max={23}
                            value={startHour}
                            onChange={(e) => setStartHour(e.target.valueAsNumber)}
                        />
                    </div>

                    <div className="form-group">
                        <label>End Hour</label>
                        <input
                            type="number"
                            min={0}
                            max={23}
                            value={endHour}
                            onChange={(e) => setEndHour(e.target.valueAsNumber)}
                        />
                    </div>

                    <button className="btn-add" onClick={handleAdd}>
                        Add Slot
                    </button>
                </div>
            </div>

            {/* Weekly Grid */}
            <div className="template-card">
                <h2>Current Weekly Schedule</h2>
                <div className="weekly-grid">
                    {days.map(day => (
                        <div key={day} className="day-column">
                            <div className="day-header">{day}</div>
                            <div className="day-slots">
                                {slotsByDay[day].length === 0 ? (
                                    <div className="no-slots">No sessions</div>
                                ) : (
                                    slotsByDay[day].map(slot => (
                                        <div key={slot.id} className="slot-card">
                                            <div className="slot-time">
                                                {formatTime(slot.startHour)} - {formatTime(slot.endHour)}
                                            </div>
                                            <button
                                                className="btn-remove"
                                                onClick={() => handleRemove(slot.id)}
                                            >
                                                ✕
                                            </button>
                                        </div>
                                    ))
                                )}
                            </div>
                        </div>
                    ))}
                </div>

                <div className="sunday-notice">
                    <strong>ℹ️ Sunday:</strong> Gym is closed on Sundays (no sessions generated)
                </div>
            </div>
        </div>
    );
};

export default TemplateManager;