import {AppLocation} from "../location/location.service";

export interface FactoryOption {
    id: number;
    name: string;
    city: string;
}


export interface Factory {
    id: number;
    name: string;
    address: string;
    location: AppLocation;
    pictures: string[];
    isOnline: boolean;

}


export interface FactoryResponsePage {
    content: Factory[];
    totalPages: number;
    totalElements: number;
    size: number;
    number: number;
}