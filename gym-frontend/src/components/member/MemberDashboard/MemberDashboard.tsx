import { useState } from "react";
import { useAuth } from "../../../auth/AuthContext";
import { useNavigate } from "react-router-dom";
import BookingCalendar from "../BookingCalendar/BookingCalendar";
import BookingHistory from "../BookingHistory/BookingHistory";
import NewsFeed from "../NewsFeed/NewsFeed";
import "./MemberDashboard.css";

type ActiveView = "calendar" | "history" | "news";

const MemberDashboard = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [activeView, setActiveView] = useState<ActiveView>("history");

  const handleLogout = () => {
    logout();
    navigate("/login");
  };

  const renderContent = () => {
    switch (activeView) {
      case "calendar":
        return <BookingCalendar />;
      case "history":
        return <BookingHistory />;
      case "news":
        return <NewsFeed />;
      default:
        return <BookingCalendar />;
    }
  };

  return (
    <div className="member-dashboard">
      {/* Sidebar Menu */}
      <aside className="sidebar">
        <div className="sidebar-header">
          <h2>Gym Portal</h2>
          <p className="user-email">{user?.email}</p>
        </div>

        <nav className="sidebar-nav">

          <button
            className={activeView === "history" ? "active" : ""}
            onClick={() => setActiveView("history")}
          >
            Booking History
          </button>
          
          <button
            className={activeView === "calendar" ? "active" : ""}
            onClick={() => setActiveView("calendar")}
          >
            Book a Spot
          </button>

          <button
            className={activeView === "news" ? "active" : ""}
            onClick={() => setActiveView("news")}
          >
            News
          </button>
        </nav>

        <div className="sidebar-footer">
          <button className="logout-btn" onClick={handleLogout}>
            Logout
          </button>
        </div>
      </aside>

      {/* Main Content Area */}
      <main className="main-content">
        {renderContent()}
      </main>
    </div>
  );
};

export default MemberDashboard;