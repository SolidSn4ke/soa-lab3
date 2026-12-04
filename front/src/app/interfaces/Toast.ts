export interface Toast {
    id: number;
    type: 'success' | 'error';
    status?: number;
    message: string;
    details: string | string[];
}