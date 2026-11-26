import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ManagersOverviewComponent } from './managers-overview.component';

describe('ManagersOverviewComponent', () => {
  let component: ManagersOverviewComponent;
  let fixture: ComponentFixture<ManagersOverviewComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ManagersOverviewComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ManagersOverviewComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
