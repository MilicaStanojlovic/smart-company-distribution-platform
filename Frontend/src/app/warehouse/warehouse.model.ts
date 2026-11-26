// src/app/warehouse/models/warehouse.model.ts
export interface WarehouseSector {
  id?: number;
  name: string;
  description?: string;
  toDelete?: boolean;
  lastTemperature?: number; // DODAJ OVO [cite: 101, 121]
  products?: SectorProduct[]; // DODAJ OVO 
}

export interface SectorProduct {
  name: string;
  quantity: number;
}

export interface Warehouse {
  id: number;
  name: string;
  address: string;
  country: string;
  city: string;
  latitude?: number;
  longitude?: number;
  pictureUrls?: string[];
  sectors: WarehouseSector[];
  thumbnail?: string;
  isOnline: boolean;

}

export interface WarehousePage {
  content: Warehouse[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export interface TemperatureHistoryResponse {
  labels: string[];
  values: number[];
}