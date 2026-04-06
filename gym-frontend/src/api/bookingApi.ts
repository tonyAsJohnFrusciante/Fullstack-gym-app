import api from "./axios";
import type { Page } from "../types/Page";
import type { Booking } from "../types/Booking";


//MEMBER

export const getActiveBookings = async (page= 0, size = 10) => {
    const res = await api.get<Page<Booking>>(
        `/bookings/active?page=${page}&size=${size}`
    )
    return res.data;
}

export const bookSession = async (sessionId: number) => {
    await api.post(`/bookings/${sessionId}`);
};

export const getMyBookings = async(page = 0, size = 10) => {
    const res = await api.get<Page<Booking>>(
        `/bookings?page=${page}&size=${size}`
    );
    return res.data;
};

export const getBookingHistory = async (page = 0, size = 10) => {
    const res = await api.get<Page<Booking>>(
        `/bookings/history?page=${page}&size=${size}`
    );
    return res.data;
}

export const cancelMyBooking = async (bookingId: number) => {
    await api.delete(`/bookings/${bookingId}`);
};

// ADMIN

export const getAllBookings = async (page = 0, size = 10) => {
    const res = await api.get<Page<Booking>>(
        `/bookings/admin?page=${page}&size=${size}`
    );
    return res.data;
}

export const cancelAnyBooking = async (id: number) => {
    await api.delete(`/bookings/admin/${id}`);
};