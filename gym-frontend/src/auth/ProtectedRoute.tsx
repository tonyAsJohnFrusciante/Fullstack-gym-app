import { Navigate } from "react-router-dom";
import { useAuth } from "./AuthContext";
import type { ReactNode } from "react";

interface Props {
    children: ReactNode;
    role?: "ADMIN" | "MEMBER";
}

const ProtectedRoute = ({ children, role } : Props) => {
    const { token, user, loading } = useAuth();

    if (loading) {
        return <div>Loading...</div>;
    }

    //Not logged in
    if (!token) {
        return <Navigate to="/login" replace />;
    }

    //Role protected
    if (role && user?.role !== role) {
        return <Navigate to="/" replace />;
    }

    return children;
};

export default ProtectedRoute;