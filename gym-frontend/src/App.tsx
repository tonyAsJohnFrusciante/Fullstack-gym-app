import ProtectedRoute from "./auth/ProtectedRoute";
import LoginPage from "./pages/LoginPage/LoginPage";
import AdminDashboard from "./components/admin/AdminDashboard/AdminDashboard";
import { Route, Routes, Navigate } from "react-router-dom";
import RegisterPage from "./pages/RegisterPage/RegisterPage";
import MemberDashboard from "./components/member/MemberDashboard/MemberDashboard";

const App = () => {
  return (
    <Routes>
      <Route path="/" element={<Navigate to="/login" replace />}/>
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage/>}/>

      {/* Member Route */}
      <Route 
        path="/member"
          element={
            <ProtectedRoute role="MEMBER">
              <MemberDashboard />
            </ProtectedRoute>
          }
      />

      {/* Admin Route */}
      <Route 
        path="/admin"
          element={
            <ProtectedRoute role="ADMIN">
              <AdminDashboard />
            </ProtectedRoute>
          }
      />
    </Routes>
  );
};

export default App;
