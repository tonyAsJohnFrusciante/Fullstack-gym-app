import api from "./axios";

export interface LoginRequest {
    email: string;
    password: string;
}

export interface LoginResponse {
    token: string;
}

export const login = async (data: LoginRequest) : Promise<LoginResponse> => {
    const res = await api.post("/auth/login", data);
    return res.data;
};