export interface GymSession {
    id: number;
    startTime: string;
    endTime: string;
    capacity: number;
    bookedCount: number;
    availableSpots: number;
    status: "OPEN" | "CLOSED" | "COMPLETED";
}