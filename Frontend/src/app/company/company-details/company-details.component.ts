import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CompanyService } from '../company.service';
import { Location } from '@angular/common'; 
import { AuthService } from '../../auth/auth.service'; 
import * as L from 'leaflet';

@Component({
  selector: 'app-company-details',
  standalone: false,
  templateUrl: './company-details.component.html',
  styleUrls: ['./company-details.component.css']
})
export class CompanyDetailsComponent implements OnInit {

  company: any = null;
  map: any;
  
  isRejecting: boolean = false;
  rejectionReason: string = '';

  imageUrls: string[] = [];
  docUrls: string[] = [];

  isManager: boolean = false; 

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private companyService: CompanyService,
    private location: Location,
    private authService: AuthService 
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.loadCompany(Number(id));
    }

    const role = this.authService.getRole(); 
    this.isManager = (role === 'ROLE_MANAGER');
  }

  loadCompany(id: number) {
    this.companyService.getCompanyById(id).subscribe(data => {
      this.company = data;

      if (this.company.pictures && Array.isArray(this.company.pictures)) {
        this.imageUrls = this.company.pictures;
      } else {
        this.imageUrls = [];
      }

      if (this.company.documentPaths && Array.isArray(this.company.documentPaths)) {
        this.docUrls = this.company.documentPaths;
      } else {
        this.docUrls = [];
      }

      setTimeout(() => {
        this.initMap();
      }, 100);
    });
  }

  initMap() {
    const locations = this.company.operatingLocations || this.company.locations;

    if (!locations || locations.length === 0) return;

    const firstLoc = locations[0];

    this.map = L.map('detailMap').setView([firstLoc.latitude, firstLoc.longitude], 10);

    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      attribution: '© OpenStreetMap contributors'
    }).addTo(this.map);

    locations.forEach((loc: any) => {
      L.circleMarker([loc.latitude, loc.longitude], {
        radius: 10,
        fillColor: "#00B0F0",
        color: "#fff",
        weight: 2,
        opacity: 1,
        fillOpacity: 0.8
      })
      .bindTooltip(`<b>${loc.city}</b>, ${loc.country}`)
      .addTo(this.map);
    });
  }

  approve() {
    if(confirm('Are you sure you want to APPROVE this company?')) {
      this.companyService.approveCompany(this.company.id).subscribe(() => {
        alert('Company Approved!');
        this.router.navigate(['/manager/requests']);
      });
    }
  }

  toggleReject() {
    this.isRejecting = !this.isRejecting;
  }

  confirmReject() {
    if (!this.rejectionReason.trim()) {
      alert('Please provide a reason for rejection.');
      return;
    }

    this.companyService.declineCompany(this.company.id, this.rejectionReason).subscribe(() => {
      alert('Company Request Declined.');
        this.router.navigate(['/manager/requests']);
    });
  }

  goBack() {
    this.location.back();
  }
}