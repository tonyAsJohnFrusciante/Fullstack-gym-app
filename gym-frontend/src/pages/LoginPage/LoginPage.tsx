import { useState } from "react";
import { login as authLogin } from "../../api/authApi";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../../auth/AuthContext";
import "./LoginPage.css";
import { jwtDecode } from "jwt-decode";

const LoginPage = () => {
    const { login } = useAuth();
    const navigate = useNavigate();

    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        setError("");
        setLoading(true);

        try {
            const response = await authLogin({ email, password });
            login(response.token);
            
            const decoded: any = jwtDecode(response.token);
            const role = decoded.role.replace("ROLE_", "");
        
            // Redirect based on role
            if (role === "ADMIN") {
                navigate("/admin");
            } else {
                navigate("/member");
            }
        } catch (err) {
            setError("Invalid email or password");
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="login-page">
            <div className="login-container">

                {/* Login Form */}
                <div className="login-right">
                    <div className="login-form-container">
                        <h2>Welcome Back</h2>
                        <p className="login-subtitle">Enter your credentials to access your account</p>

                        <form onSubmit={handleSubmit} className="login-form">
                            <div className="form-group">
                                <label htmlFor="email">Email Address</label>
                                <input
                                    id="email"
                                    type="email"
                                    placeholder="you@example.com"
                                    value={email}
                                    onChange={(e) => setEmail(e.target.value)}
                                    required
                                    autoFocus
                                />
                            </div>

                            <div className="form-group">
                                <label htmlFor="password">Password</label>
                                <input
                                    id="password"
                                    type="password"
                                    placeholder="Enter your password"
                                    value={password}
                                    onChange={(e) => setPassword(e.target.value)}
                                    required
                                />
                            </div>

                            {error && (
                                <div className="error-message">
                                    <span className="error-icon">⚠️</span>
                                    {error}
                                </div>
                            )}

                            <button 
                                type="submit" 
                                className="login-button"
                                disabled={loading}
                            >
                                {loading ? "Signing in..." : "Sign In"}
                            </button>
                        </form>

                        <div className="login-footer">
                            <p>Don't have an account? <a href="/register">Register here</a></p>
                            <p className="demo-credentials">
                                <small>
                                    Demo: admin@gym.com / admin123
                                    <br></br>
                                    Demo: member@gym.com / member123
                                </small>
                            </p>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default LoginPage;