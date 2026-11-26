export interface Location {
  id: number;
  city: string;
  country: string;
  latitude?: number;
  longitude?: number;
}

export type RegistrationStatus = 'PENDING' | 'APPROVED' | 'DECLINED';

export interface Company {
  id: number;
  ownerId: number;
  name: string;
  address: string;
  city: string;
  country: string;
  pictures: string[];       
  documentPaths: string[];  
  status: RegistrationStatus;
  rejectionReason?: string;
  createdAt: string;        
  operatingLocations: Location[];
  
  thumbnail?: string; 
}