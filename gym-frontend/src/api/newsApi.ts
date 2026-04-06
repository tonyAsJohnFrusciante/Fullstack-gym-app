import api from "./axios";

export interface NewsPost {
    id: number;
    title: string;
    content: string;
    createdAt: string;
    authorName: string;
}

export const getAllNews = async () => {
    const res = await api.get<NewsPost[]>("/news");
    return res.data;
};

export const getNewsById = async (id: number) => {
    const res = await api.get<NewsPost>(`/news/${id}`);
    return res.data;
};

export const createNews = async (data: {title: string; content: string}) => {
    const res = await api.post<NewsPost>("/news", data);
    return res.data;
};

export const updateNews = async (id: number, data: {title: string; content: string}) => {
    const res = await api.put<NewsPost>(`/news/${id}`, data);
    return res.data;
};

export const deleteNews = async (id: number) => {
    await api.delete(`/news/${id}`);
};