import api from "./axios";
import type { Page } from "../types/Page";
import type { GymSession } from "../types/GymSession";


// MEMBER + ADMIN

export const getSessions = async (page = 0, size = 10) => {
    const res = await api.get<Page<GymSession>>(
        `/sessions?page=${page}&size=${size}`
    );
    return res.data;
};

// ADMIN

export const createSession = async (data:{
    startTime: string;
    endTime: string;
    capacity: number;
}) => {
    await api.post("/sessions", data);
};

export const closeSession = async (id: number) => {
    await api.patch(`/sessions/${id}/close`);
};

export const openSession = async (id: number) => {
    await api.patch(`/sessions/${id}/open`);
};

export const closeDay = async (date: string) => {
    await api.patch(`/sessions/close-day/${date}`);
};

export const reopenDay = async (date: string) => {
    await api.patch(`/sessions/reopen-day/${date}`);
};

export const generateWeek = async () => {
    await api.post("/sessions/generate-week");
};