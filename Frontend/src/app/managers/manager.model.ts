export interface ManagerListItem {
    id: number;
    firstName: string;
    lastName: string;
    email: string;
    status: 'ACTIVE' | 'BLOCKED';
    profileImage: string;
}
