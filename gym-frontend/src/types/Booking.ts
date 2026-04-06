export interface Booking {
    bookingId: number;
    sessionId: number;
    startTime: string;
    endTime: string;
    userEmail?: string
    userName?: string;
    userLastName?: string;
}