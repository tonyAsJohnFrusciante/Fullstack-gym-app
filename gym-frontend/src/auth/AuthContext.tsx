import { createContext, useContext, useEffect, useState } from "react";
import { jwtDecode } from "jwt-decode";
import React from "react";

type User = {
    email: string;
    role: "ADMIN" | "MEMBER";
};

type AuthContextType = {
    user: User | null;
    token: string | null;
    loading: boolean;
    login: (token: string) => void;
    logout: () => void;
};

const AuthContext = createContext<AuthContextType | null>(null);

export const AuthProvider = ({ children }: { children: React.ReactNode }) => {
    const [user, setUser] = useState<User | null>(null);
    const [token, setToken] = useState<string | null>(null);
    const [loading, setLoading] = useState(true);

    const login = (token: string) => {
        localStorage.setItem("token", token);
        setToken(token);

        const decoded: any = jwtDecode(token);

        const rawRole = decoded.role; // "ROLE_ADMIN"

        const cleanRole = rawRole.replace("ROLE_", ""); // "ADMIN"

        setUser({
            email: decoded.sub,
            role: cleanRole,
        });
    };

    const logout = () => {
        localStorage.removeItem("token");
        setToken(null);
        setUser(null);
    };

    useEffect(() => {
        const savedToken = localStorage.getItem("token");

        if (savedToken) {

            setToken(savedToken);

            const decoded: any = jwtDecode(savedToken);

            const rawRole = decoded.role; // "ROLE_ADMIN"

            const cleanRole = rawRole.replace("ROLE_", ""); // "ADMIN"

            setUser({
                email: decoded.sub,
                role: cleanRole,
            });
        }

        setLoading(false);
    }, []);

    return (
        <AuthContext.Provider value={{user, token, loading, login, logout}}>
            {children}
        </AuthContext.Provider>
    );
};

export const useAuth = () => {
    const ctx = useContext(AuthContext);
    if (!ctx) {
        throw new Error("useAuth must be used inside AuthProvider");
    }
    return ctx;
}