import { useState } from "react";
import { useAuth } from "../../../auth/AuthContext";
import { useNavigate } from "react-router-dom";
import SessionsManagement from "../SessionsManagement/SessionsManagement";
import AllBookings from "../AllBookings/AllBookings";
import TemplateManager from "../TemplateManager/TemplateManager";
import AdminNewsManagement from "../AdminNewsManagement/AdminNewsManagement";
import "./AdminDashboard.css";

type ActiveView = "sessions" | "bookings" | "template" | "news";

const AdminDashboard = () => {
    const { user, logout } = useAuth();
    const navigate = useNavigate();
    const [activeView, setActiveView] = useState<ActiveView>("sessions");

    const handleLogout = () => {
        logout();
        navigate("/login");
    };

    const renderContent = () => {
        switch (activeView) {
            case "sessions":
                return <SessionsManagement />;
            case "bookings":
                return <AllBookings />;
            case "template":
                return <TemplateManager />;
            case "news":
                return <AdminNewsManagement />
            default:
                return <SessionsManagement />;
        }
    };

    return (
        <div className="admin-dashboard">
            {/* Sidebar */}
            <aside className="admin-sidebar">
                <div className="admin-sidebar-header">
                    <h2>Admin Panel</h2>
                    <p className="admin-email">{user?.email}</p>
                </div>

                <nav className="admin-sidebar-nav">
                    <button
                        className={activeView === "sessions" ? "active" : ""}
                        onClick={() => setActiveView("sessions")}
                    >
                        Sessions
                    </button>
                    <button
                        className={activeView === "bookings" ? "active" : ""}
                        onClick={() => setActiveView("bookings")}
                    >
                        All Bookings
                    </button>
                    <button
                        className={activeView === "template" ? "active" : ""}
                        onClick={() => setActiveView("template")}
                    >
                        Schedule Template
                    </button>
                    <button 
                        className={activeView === "news" ? "active" : ""}
                        onClick={() => setActiveView("news")}
                    >
                        News
                    </button>
                </nav>

                <div className="admin-sidebar-footer">
                    <button className="admin-logout-btn" onClick={handleLogout}>
                        Logout
                    </button>
                </div>
            </aside>

            {/* Main Content */}
            <main className="admin-main-content">
                {renderContent()}
            </main>
        </div>
    );
};

export default AdminDashboard;