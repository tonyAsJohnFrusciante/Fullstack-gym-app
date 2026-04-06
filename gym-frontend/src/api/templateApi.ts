import api from "./axios";

export interface TemplateSlot {
    id: number;
    dayOfWeek: string; // "MONDAY", "TUESDAY", etc.
    startHour: number;
    endHour: number;
}

// Get all template slots
export const getTemplateSlots = async () => {
    const res = await api.get<TemplateSlot[]>("/templates");
    return res.data;
};

// Add new slot to template
export const addTemplateSlot = async (data: {
    dayOfWeek: string;
    startHour: number;
    endHour: number;
}) => {
    await api.post("/templates", data);
};

// Remove slot from template
export const removeTemplateSlot = async (id: number) => {
    await api.delete(`/templates/${id}`);
};