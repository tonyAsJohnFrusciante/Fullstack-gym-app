export const parseDate = (dateStr: string): Date => {
    return new Date(dateStr);
};

export const formatDate = (input: string | Date): string => {
    const date = input instanceof Date ? input : new Date(input);

    const day = date.getDate().toString().padStart(2, '0');
    const month = (date.getMonth() + 1).toString().padStart(2, '0');
    const year = date.getFullYear();

    return `${day}/${month}/${year}`;
};

export const formatTime = (input: string | Date): string => {
    const date = input instanceof Date ? input : new Date(input);

    return date.toLocaleTimeString('en-GB', {
        hour: '2-digit',
        minute: '2-digit'
    });
};

export const getLocalDateString = (date: Date): string => {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
};

export const getDayName = (input: string | Date): string => {
    const date = input instanceof Date ? input : new Date(input);

    return date.toLocaleDateString('en-US', { weekday: 'long' });
};