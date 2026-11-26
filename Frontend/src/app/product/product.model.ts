import {ProductCategory} from "../enum/product-category";
import {FactoryOption} from "../factory/factory.model";

export interface Product {
    id: number;
    name: string;
    description: string;
    imageUrl: string;
    price: number;
    weight: number;
    category: ProductCategory;
    forSale: boolean;
    factories: FactoryOption[];
    totalProduced: number;
}


export interface ProductResponsePage {
    content: Product[];
    totalPages: number;
    totalElements: number;
    size: number;
    number: number;
}