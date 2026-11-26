import { Component, OnInit } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { WarehouseService } from '../../warehouse/warehouse.service';
import { Router } from '@angular/router';
import { CompanyService } from '../../company/company.service';
import { ProductService } from '../../product/product.service';
import { AuthService } from '../../auth/auth.service';
import { Company } from '../../company/company.model';
@Component({
  selector: 'app-create-order',
  standalone: false,
  templateUrl: './create-order.component.html',
  styleUrl: './create-order.component.css'
})
export class CreateOrderComponent implements OnInit {
  products: any[] = [];
  filteredProducts: any[] = [];
  myCompanies: any[] = [];

  companies: Company[] = [];
  // Cart and form state
  cart: any[] = [];
  searchQuery: string = '';
  selectedCompanyId: number | null = null;
  customerId: number = 2; 

  currentPage: number = 0;
  pageSize: number = 5; // Možeš staviti 5 ili 10
  totalElements: number = 0;
  Math = Math; // Omogućava korišćenje Math u HTML-u

  constructor(
    private productService: ProductService,
    private warehouseService: WarehouseService,
    private companyService: CompanyService,
    private router: Router,
    private authService: AuthService
  ) {}

   ngOnInit(): void {
    this.loadInitialData();
    this.authService.currentUser$.subscribe(user => {

      if (user && user.id) {
        this.customerId = user.id;
        this.loadCompanies();
        console.log(this.customerId)
      } else {
        console.warn("User je null ili nema ID!");
      }
    });
  }
  
  // loadCompanies() {
  //   this.companyService.getMyCompanies(this.customerId).subscribe(data => {
  //     this.companies = data;

  //     this.companies.forEach(c => {
  //       if (c.pictures && c.pictures.length > 0) {
  //          const firstPic = c.pictures[0]; 
  //          c.thumbnail = firstPic; 
  //       }
  //     });
  //   });
  // }

loadCompanies() {
  this.companyService.getMyCompanies(this.customerId).subscribe(data => {
    // Ovde je bila greška: data je Page objekat, treba nam data.content
    this.companies = data.content; 

    if (this.companies) {
      this.companies.forEach(c => {
        if (c.pictures && c.pictures.length > 0) {
          c.thumbnail = c.pictures[0]; 
        }
      });
    }
  });
}
loadInitialData(): void {
  this.fetchAvailableProducts(); 

  this.companyService.getMyCompanies(this.customerId).subscribe({
    next: (data) => {
      // this.myCompanies = data.filter((c: any) => c.status === 'APPROVED' || c.status === 'PENDING');

      // this.myCompanies.forEach(c => {
      //   // Logika za slike koju ona koristi (ako zatreba za UI)
      //   if (c.pictures && c.pictures.length > 0) {
      //     c.thumbnail = c.pictures[0]; 
      //   }
      // });
      const companiesArray = data.content || [];

      this.myCompanies = companiesArray.filter((c: any) => 
        c.status === 'APPROVED' || c.status === 'PENDING'
      );

      this.myCompanies.forEach((c: any) => {
        if (c.pictures && c.pictures.length > 0) {
          c.thumbnail = c.pictures[0]; 
        }
      });

      console.log('Processed Companies:', this.myCompanies);
    },
    error: (err) => {
      console.error('Error loading companies:', err);
    }
  });
}

  fetchAvailableProducts(): void {
  this.productService.getAvailableProducts(this.currentPage, this.pageSize, this.searchQuery)
    .subscribe(response => {
      this.products = response.content; 
      this.filteredProducts = response.content;
      this.totalElements = response.totalElements;
    });
}

// 4. Izmeni onSearch da resetuje na prvu stranu
onSearch(): void {
  this.currentPage = 0;
  this.fetchAvailableProducts();
}

// 5. Dodaj metodu za promenu stranice
changePage(newPage: number): void {
  this.currentPage = newPage;
  this.fetchAvailableProducts();
}

  // Efficient search mechanism (Requirement 5.6) [cite: 85]
  /*
  onSearch(): void {
    const query = this.searchQuery.toLowerCase().trim();
    if (!query) {
      this.filteredProducts = this.products;
      return;
    }
    this.filteredProducts = this.products.filter(p => 
      p.name.toLowerCase().includes(query) || 
      p.category.toLowerCase().includes(query)
    );
  }*/

  addToCart(product: any, quantity: number): void {
    if (quantity <= 0) return;

    // Validation: Selected quantity must not exceed the sum of stock in all warehouses 
    if (quantity > product.totalStock) {
      alert(`Insufficient stock! Maximum available: ${product.totalStock} units.`);
      return;
    }

    const existingItem = this.cart.find(item => item.id === product.id);
    if (existingItem) {
      const newQty = existingItem.quantity + quantity;
      if (newQty > product.totalStock) {
        alert('The total quantity in your cart exceeds the available warehouse stock.');
        return;
      }
      existingItem.quantity = newQty;
    } else {
      this.cart.push({
        id: product.id,
        name: product.name,
        price: product.price,
        quantity: quantity,
        maxStock: product.totalStock
      });
    }
  }

  removeFromCart(item: any): void {
    this.cart = this.cart.filter(i => i.id !== item.id);
  }

  get totalPrice(): number {
    return this.cart.reduce((sum, item) => sum + (item.price * item.quantity), 0);
  }

  // Finalize order (Requirement 5.6) 
  placeOrder(): void {
    if (!this.selectedCompanyId || this.cart.length === 0) {
      alert('Please select a company and add items to your cart.');
      return;
    }

    const orderData = {
      customerId: this.customerId,
      companyId: this.selectedCompanyId,
      items: this.cart.map(i => ({ productId: i.id, quantity: i.quantity })),
      totalAmount: this.totalPrice
    };

    // Send to backend for stock reduction and invoice generation 
    this.productService.createOrder(orderData).subscribe({
      next: (response) => {
        alert('Order successfully created! An invoice has been sent to your email.');
        this.cart = [];
      },
      error: (err) => {
        alert('An error occurred while creating the order. Please verify stock availability.');
      }
    });
  }
}