import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { CustomerOrdersService } from '../customer-order.service';
import { CommonModule, DatePipe } from '@angular/common';
@Component({
  selector: 'app-customer-orders',
  standalone: false,
  templateUrl: './customer-orders.component.html',
  styleUrl: './customer-orders.component.css'
})
export class CustomerOrdersComponent implements OnInit{
  orders:any[] = [];
  search = "";

  page = 0;
  size = 4;
  totalPages = 0;

  constructor(
    private service:CustomerOrdersService,
    private router:Router
  ) {}

  ngOnInit() {
    this.loadOrders();
  }

  loadOrders() {
    //this.page = 0; 
    
    const customerId =
      Number(localStorage.getItem("userId"));

    this.service.getOrders(
      customerId,
      this.search,
      this.page,
      this.size
    ).subscribe(res => {

      this.orders = res.content;
      this.totalPages = res.totalPages;
      console.log(customerId)
      console.log(this.orders)
    });
 }
  
  nextPage() {
    if (this.page < this.totalPages - 1) {
      this.page++;
      this.loadOrders();
    }
  }

  prevPage() {
    if (this.page > 0) {
      this.page--;
      this.loadOrders();
    }
  }

  viewDetails(id:number) {
    this.router.navigate([
      "/customer/orders",
      id
    ]);
  }
}
